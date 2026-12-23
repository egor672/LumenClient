package lumen;

import java.util.*;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.*;
import net.minecraft.sound.*;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class KillEffects {
    private static final int FLIGHT = 40; // тики полёта фантома, меньше = быстрее
    private static final Map<LivingEntity, Integer> hit = new HashMap<>();
    private static final List<Drone> drones = new ArrayList<>();
    private static final Random R = new Random();
    private static ClientWorld last;
    private static int nextId = -1000;

    private static final class Drone {
        Vec3d from, to; Entity ghost; int age;
    }

    static void attacked(Entity e) {
        if (e instanceof LivingEntity living && living.isAlive()) hit.put(living, 100);
    }

    static void tick(MinecraftClient mc) {
        ClientWorld world = mc.world;
        if (world != last) { hit.clear(); drones.clear(); last = world; }
        if (world == null || mc.isPaused()) return;

        var it = hit.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            LivingEntity e = entry.getKey();
            if (e.isDead()) {
                if (Config.on("kill") && allowed(e)) play(world, e);
                it.remove();
            } else if (e.isRemoved() || entry.setValue(entry.getValue() - 1) <= 0) {
                it.remove();
            }
        }

        var flying = drones.iterator();
        while (flying.hasNext()) {
            Drone d = flying.next();
            if (++d.age >= FLIGHT) {
                if (d.ghost != null) world.removeEntity(d.ghost.getId(), Entity.RemovalReason.DISCARDED);
                explode(world, d.to);
                flying.remove();
                continue;
            }
            if (d.age % 2 == 0) sound(world, d.from.lerp(d.to, (double) d.age / FLIGHT),
                    SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(), 3f, 0.55f + 0.25f * d.age / FLIGHT);
            if (d.age % 2 == 0) burst(world, ParticleTypes.SMOKE, d.from.lerp(d.to, (double) d.age / FLIGHT), 1, 0);
        }

        if (Config.on("leaves") && mc.player != null && R.nextInt(8) == 0) {
            world.addParticleClient(ParticleTypes.CHERRY_LEAVES,
                    mc.player.getX() + R.nextDouble() * 16 - 8, mc.player.getY() + 3 + R.nextDouble() * 3,
                    mc.player.getZ() + R.nextDouble() * 16 - 8, 0, 0, 0);
        }
    }

    private static boolean allowed(LivingEntity e) {
        if (e instanceof PlayerEntity) return Config.on("players");
        if (e instanceof AnimalEntity) return Config.on("animals");
        return Config.on("mobs");
    }

    private static void play(ClientWorld world, LivingEntity e) {
        Vec3d pos = new Vec3d(e.getX(), e.getY() + e.getHeight() / 2, e.getZ());
        switch (Config.mode()) {
            case 0 -> {
                burst(world, new DustParticleEffect(0xAA0000, 1.5f), pos, 25, 0.3);
                burst(world, new BlockStateParticleEffect(ParticleTypes.BLOCK,
                        Blocks.REDSTONE_BLOCK.getDefaultState()), pos, 15, 0.3);
            }
            case 1 -> launch(world, pos, e);
            case 2 -> {
                LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
                bolt.setCosmetic(true);
                bolt.setPosition(e.getX(), e.getY(), e.getZ());
                bolt.setId(nextId--);
                world.addEntity(bolt);
            }
            default -> {
                burst(world, ParticleTypes.SOUL, pos, 12, 0.08);
                burst(world, ParticleTypes.SOUL_FIRE_FLAME, pos, 15, 0.12);
                sound(world, pos, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), 2f);
            }
        }
    }

    private static void launch(ClientWorld world, Vec3d target, LivingEntity victim) {
        Drone d = new Drone();
        double angle = R.nextDouble() * Math.PI * 2;
        d.to = target;
        d.from = target.add(Math.cos(angle) * 22, 16, Math.sin(angle) * 22);
        // копия моба стоит на месте, пока не прилетит дрон
        if (!(victim instanceof PlayerEntity)
                && victim.getType().create(world, SpawnReason.LOAD) instanceof LivingEntity copy) {
            copy.refreshPositionAndAngles(victim.getX(), victim.getY(), victim.getZ(), victim.getYaw(), 0);
            copy.setBodyYaw(victim.bodyYaw);
            copy.setHeadYaw(victim.headYaw);
            copy.setId(nextId--);
            copy.setSilent(true);
            copy.setNoGravity(true);
            world.removeEntity(victim.getId(), Entity.RemovalReason.DISCARDED);
            world.addEntity(copy);
            d.ghost = copy;
        }
        drones.add(d);
    }

    static void render(WorldRenderContext ctx) {
        if (drones.isEmpty() || ctx.consumers() == null) return;
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickProgress(false);
        VertexConsumer buffer = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        for (Drone d : drones) {
            Vec3d p = d.from.lerp(d.to, Math.min(1, (d.age + delta) / FLIGHT));
            Vec3d f = d.to.subtract(d.from).normalize();
            Vec3d side = f.crossProduct(new Vec3d(0, 1, 0)).normalize();
            Vec3d up = side.crossProduct(f);
            Vec3d base = p.subtract(cam);
            // крыло: верх светлее, низ темнее
            Vec3d front = base.add(f.multiply(0.8)), back = base.subtract(f.multiply(1.0));
            Vec3d left = back.add(side.multiply(1.5)), right = back.subtract(side.multiply(1.5));
            Vec3d thick = up.multiply(0.05);
            quad(ctx, buffer, front.add(thick), left, back.add(thick), right, 0xFF9A9D94);
            quad(ctx, buffer, front.subtract(thick), left, back.subtract(thick), right, 0xFF6C6F68);
            // корпус и острый нос
            box(ctx, buffer, back, front, side.multiply(0.16), up.multiply(0.16), 0xFF83867E);
            Vec3d nose = base.add(f.multiply(1.5));
            for (Vec3d[] e : new Vec3d[][]{{side, up}, {up, side.negate()}, {side.negate(), up.negate()}, {up.negate(), side}}) {
                Vec3d c = front.add(e[0].multiply(0.16));
                quad(ctx, buffer, c.add(e[1].multiply(0.16)), nose, nose, c.subtract(e[1].multiply(0.16)), 0xFF3E403A);
            }
            // кили на концах крыла
            for (Vec3d tip : new Vec3d[]{left, right}) {
                quad(ctx, buffer, tip.add(up.multiply(0.4)), tip.add(f.multiply(0.5)),
                        tip.subtract(up.multiply(0.3)), tip.subtract(f.multiply(0.1)), 0xFF4A4C44);
            }
            // вращающийся винт
            double turn = (d.age + delta) * 2.3;
            Vec3d blade = side.multiply(Math.cos(turn) * 0.55).add(up.multiply(Math.sin(turn) * 0.55));
            Vec3d hub = back.subtract(f.multiply(0.12));
            Vec3d width = f.crossProduct(blade).normalize().multiply(0.06);
            quad(ctx, buffer, hub.add(blade).add(width), hub.add(blade).subtract(width),
                    hub.subtract(blade).subtract(width), hub.subtract(blade).add(width), 0xFF222222);
        }
    }

    private static void box(WorldRenderContext ctx, VertexConsumer buffer, Vec3d a, Vec3d b, Vec3d s, Vec3d u, int color) {
        Vec3d[] o = {s.add(u), u.subtract(s), s.negate().subtract(u), s.subtract(u)};
        for (int i = 0; i < 4; i++) {
            Vec3d p = o[i], q = o[(i + 1) % 4];
            quad(ctx, buffer, a.add(p), b.add(p), b.add(q), a.add(q), i % 2 == 0 ? color : color - 0x00141414);
        }
        quad(ctx, buffer, a.add(o[0]), a.add(o[1]), a.add(o[2]), a.add(o[3]), color - 0x00202020);
    }

    private static void quad(WorldRenderContext ctx, VertexConsumer buffer, Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        var matrix = ctx.matrixStack().peek().getPositionMatrix();
        for (Vec3d v : new Vec3d[]{a, b, c, d}) {
            buffer.vertex(matrix, (float) v.x, (float) v.y, (float) v.z).color(color);
        }
    }

    private static void explode(ClientWorld world, Vec3d p) {
        burst(world, ParticleTypes.EXPLOSION_EMITTER, p, 1, 0);
        burst(world, ParticleTypes.FLAME, p, 20, 0.3);
        burst(world, ParticleTypes.LARGE_SMOKE, p, 12, 0.12);
        sound(world, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 4f, 0.6f);
        sound(world, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 3f, 1f);
        sound(world, p, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 4f, 0.5f);
    }

    private static void burst(ClientWorld world, ParticleEffect type, Vec3d p, int count, double speed) {
        for (int i = 0; i < count; i++) {
            world.addParticleClient(type, p.x, p.y, p.z,
                    R.nextGaussian() * speed, R.nextGaussian() * speed, R.nextGaussian() * speed);
        }
    }

    private static void sound(ClientWorld world, Vec3d p, SoundEvent s, float volume) {
        sound(world, p, s, volume, 1f);
    }

    private static void sound(ClientWorld world, Vec3d p, SoundEvent s, float volume, float pitch) {
        if (Config.on("sounds"))
            world.playSoundClient(p.x, p.y, p.z, s, SoundCategory.PLAYERS, volume, pitch, false);
    }
}

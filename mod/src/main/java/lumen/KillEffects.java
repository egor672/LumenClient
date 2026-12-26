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
import net.minecraft.util.Identifier;

final class KillEffects {
    private static final int FLIGHT = 44; // тики полёта фантома, меньше = быстрее
    private static final Map<LivingEntity, Integer> hit = new HashMap<>();
    private static final List<Drone> drones = new ArrayList<>();
    private static final Random R = new Random();
    private static ClientWorld last;
    private static int nextId = -1000;

    private static final class Drone {
        Vec3d from, to; Entity ghost; DroneSound sound; double ground; int age;
    }

    static void attacked(Entity e) {
        if (e instanceof LivingEntity living && living.isAlive()) {
            hit.put(living, 100);
            Fx.target(living);
            Screen2.hit(living);
            Extra.hit(living);
            if (Config.on("hitsound") && MinecraftClient.getInstance().world != null)
                sound(MinecraftClient.getInstance().world, new Vec3d(living.getX(), living.getY() + 1, living.getZ()),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.6f);
            if (Config.on("hits")) {
                Vec3d at = new Vec3d(living.getX(), living.getY() + living.getHeight() * 0.6, living.getZ());
                Fx.add(Fx.HIT, at, living.getY());
            }
        }
    }

    static void tick(MinecraftClient mc) {
        ClientWorld world = mc.world;
        if (world != last) { hit.clear(); drones.clear(); Fx.clear(); last = world; }
        if (world == null || mc.isPaused()) return;

        Fx.tick();
        var it = hit.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            LivingEntity e = entry.getKey();
            if (e.isDead()) {
                Extra.kill();
                if (Config.on("firework")) {
                    Vec3d top = new Vec3d(e.getX(), e.getY() + 3, e.getZ());
                    burst(world, ParticleTypes.FIREWORK, top, 60, 0.2);
                    sound(world, top, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST, 3f);
                }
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
                if (d.sound != null) d.sound.stop();
                if (d.ghost != null) world.removeEntity(d.ghost.getId(), Entity.RemovalReason.DISCARDED);
                explode(world, d.to);
                Fx.add(Fx.SCORCH, d.to, d.ground);
                flying.remove();
                continue;
            }
            if (d.sound != null) d.sound.move(d.from.lerp(d.to, (double) d.age / FLIGHT));
            if (d.age % 2 == 0) burst(world, ParticleTypes.SMOKE, d.from.lerp(d.to, (double) d.age / FLIGHT), 1, 0);
        }

        if (Config.on("leaves") && mc.player != null && R.nextInt(22) < Config.num("leafCount", 2, 1, 10)) {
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
                Fx.add(Fx.BLOOD, pos, e.getY());
                sound(world, pos, SoundEvents.ENTITY_SLIME_SQUISH, 2f, 0.6f);
            }
            case 1 -> launch(world, pos, e);
            case 2 -> {
                Fx.add(Fx.LIGHTNING, pos, e.getY());
                sound(world, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 4f);
                sound(world, pos, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 3f);
            }
            default -> {
                Fx.add(Fx.SOULS, pos, e.getY());
                sound(world, pos, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), 3f);
            }
        }
    }

    private static void launch(ClientWorld world, Vec3d target, LivingEntity victim) {
        Drone d = new Drone();
        double angle = R.nextDouble() * Math.PI * 2;
        d.to = target;
        d.ground = victim.getY();
        d.from = target.add(Math.cos(angle) * 40, 24, Math.sin(angle) * 40);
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
        if (Config.on("sounds")) {
            d.sound = new DroneSound(SoundEvent.of(Identifier.of("lumen", "drone")), d.from);
            MinecraftClient.getInstance().getSoundManager().play(d.sound);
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
            // крыло с передней кромкой
            Vec3d front = base.add(f.multiply(0.7)), back = base.subtract(f.multiply(1.1));
            Vec3d left = back.add(side.multiply(1.7)), right = back.subtract(side.multiply(1.7));
            Vec3d thick = up.multiply(0.06);
            for (Vec3d tip : new Vec3d[]{left, right}) {
                Vec3d rear = tip.subtract(f.multiply(0.15));
                quad(ctx, buffer, front.add(thick), tip, rear, back.add(thick), 0xFF3B3E38);
                quad(ctx, buffer, front.subtract(thick), tip, rear, back.subtract(thick), 0xFF232521);
                quad(ctx, buffer, front.add(thick), tip, tip, front.subtract(thick), 0xFF50534B);
                // киль
                quad(ctx, buffer, tip.add(up.multiply(0.45)).subtract(f.multiply(0.1)), tip.add(f.multiply(0.5)),
                        tip.subtract(up.multiply(0.35)), rear.subtract(f.multiply(0.1)), 0xFF2A2C27);
            }
            // круглый корпус: кольца от хвоста к носу {положение, радиус, цвет}
            double[][] rings = {{-1.2, 0.10}, {-1.05, 0.19}, {0.2, 0.2}, {0.95, 0.19},
                    {1.3, 0.16}, {1.52, 0.11}, {1.64, 0.06}, {1.7, 0.0}};
            int[] colors = {0xFF1C1D1B, 0xFF373A34, 0xFF41443D, 0xFF2F312C, 0xFF262823, 0xFF1E1F1C, 0xFF171815};
            for (int i = 0; i < colors.length; i++) {
                tube(ctx, buffer, base.add(f.multiply(rings[i][0])), rings[i][1],
                        base.add(f.multiply(rings[i + 1][0])), rings[i + 1][1], side, up, colors[i]);
            }
            // мотор, кок и винт
            tube(ctx, buffer, base.subtract(f.multiply(1.35)), 0.08, base.subtract(f.multiply(1.2)), 0.1, side, up, 0xFF555555);
            Vec3d hub = base.subtract(f.multiply(1.38));
            tube(ctx, buffer, hub.subtract(f.multiply(0.08)), 0, hub, 0.07, side, up, 0xFF777777);
            double turn = (d.age + delta) * 2.3;
            Vec3d blade = side.multiply(Math.cos(turn) * 0.6).add(up.multiply(Math.sin(turn) * 0.6));
            Vec3d width = f.crossProduct(blade).normalize().multiply(0.07);
            quad(ctx, buffer, hub.add(blade), hub.add(width), hub.subtract(blade), hub.subtract(width), 0xFF101010);
        }
    }

    private static void tube(WorldRenderContext ctx, VertexConsumer buffer, Vec3d a, double ra, Vec3d b, double rb,
                             Vec3d side, Vec3d up, int color) {
        for (int i = 0; i < 12; i++) {
            double one = i * Math.PI / 6, two = (i + 1) * Math.PI / 6;
            Vec3d p = side.multiply(Math.cos(one)).add(up.multiply(Math.sin(one)));
            Vec3d q = side.multiply(Math.cos(two)).add(up.multiply(Math.sin(two)));
            // свет сверху, чтобы корпус выглядел объёмным
            double light = 0.75 + 0.35 * Math.max(0, p.y);
            int r = (int) (((color >> 16) & 255) * light), g = (int) (((color >> 8) & 255) * light),
                    bl = (int) ((color & 255) * light);
            quad(ctx, buffer, a.add(p.multiply(ra)), b.add(p.multiply(rb)), b.add(q.multiply(rb)),
                    a.add(q.multiply(ra)), 0xFF000000 | r << 16 | g << 8 | bl);
        }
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
        sound(world, p, SoundEvent.of(Identifier.of("lumen", "boom")), 6f);
        burst(world, ParticleTypes.FLASH, p, 1, 0);
        burst(world, ParticleTypes.CAMPFIRE_COSY_SMOKE, p, 8, 0.04);
        burst(world, ParticleTypes.LAVA, p, 10, 0);
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            world.addParticleClient(ParticleTypes.CLOUD, p.x, p.y - 0.5, p.z, Math.cos(a) * 0.6, 0.02, Math.sin(a) * 0.6);
        }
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
            world.playSoundClient(p.x, p.y, p.z, s, SoundCategory.PLAYERS, (float) (volume * Config.scale("volume")), pitch, false);
    }
}

package lumen;

import java.util.*;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.*;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.*;
import net.minecraft.sound.*;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

final class KillEffects {
    private static final int FLIGHT = 24; // тики полёта фантома, меньше = быстрее
    private static final Map<LivingEntity, Integer> hit = new HashMap<>();
    private static final List<Drone> drones = new ArrayList<>();
    private static final Random R = new Random();
    private static ClientWorld last;
    private static int nextId = -1000;

    private static final class Drone {
        PhantomEntity body; Vec3d from, to; int age;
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
                world.removeEntity(d.body.getId(), Entity.RemovalReason.DISCARDED);
                explode(world, d.to);
                flying.remove();
                continue;
            }
            Vec3d p = d.from.lerp(d.to, (double) d.age / FLIGHT);
            d.body.setPosition(p.x, p.y, p.z);
            burst(world, ParticleTypes.SMOKE, p, 2, 0.01);
        }

        if (Config.on("leaves") && mc.player != null && R.nextInt(3) == 0) {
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
                burst(world, new DustParticleEffect(0xAA0000, 1.5f), pos, 80, 0.3);
                burst(world, new BlockStateParticleEffect(ParticleTypes.BLOCK,
                        Blocks.REDSTONE_BLOCK.getDefaultState()), pos, 60, 0.3);
            }
            case 1 -> launch(world, pos);
            case 2 -> {
                LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
                bolt.setCosmetic(true);
                bolt.setPosition(e.getX(), e.getY(), e.getZ());
                bolt.setId(nextId--);
                world.addEntity(bolt);
            }
            default -> {
                burst(world, ParticleTypes.SOUL, pos, 30, 0.08);
                burst(world, ParticleTypes.SOUL_FIRE_FLAME, pos, 40, 0.12);
                sound(world, pos, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), 2f);
            }
        }
    }

    private static void launch(ClientWorld world, Vec3d target) {
        Drone d = new Drone();
        double angle = R.nextDouble() * Math.PI * 2;
        d.to = target;
        d.from = target.add(Math.cos(angle) * 18, 14, Math.sin(angle) * 18);
        d.body = new PhantomEntity(EntityType.PHANTOM, world);
        d.body.setId(nextId--);
        d.body.setSilent(true);
        d.body.setNoGravity(true);
        Vec3d dir = d.to.subtract(d.from);
        float yaw = (float) (MathHelper.atan2(dir.z, dir.x) * 180 / Math.PI) - 90;
        float pitch = (float) (-MathHelper.atan2(dir.y, Math.hypot(dir.x, dir.z)) * 180 / Math.PI);
        d.body.refreshPositionAndAngles(d.from.x, d.from.y, d.from.z, yaw, pitch);
        d.body.setBodyYaw(yaw);
        d.body.setHeadYaw(yaw);
        world.addEntity(d.body);
        drones.add(d);
        sound(world, d.from, SoundEvents.ENTITY_PHANTOM_SWOOP, 3f);
    }

    private static void explode(ClientWorld world, Vec3d p) {
        burst(world, ParticleTypes.EXPLOSION_EMITTER, p, 1, 0);
        burst(world, ParticleTypes.FLAME, p, 80, 0.35);
        burst(world, ParticleTypes.LARGE_SMOKE, p, 60, 0.15);
        sound(world, p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 2f);
    }

    private static void burst(ClientWorld world, ParticleEffect type, Vec3d p, int count, double speed) {
        for (int i = 0; i < count; i++) {
            world.addParticleClient(type, p.x, p.y, p.z,
                    R.nextGaussian() * speed, R.nextGaussian() * speed, R.nextGaussian() * speed);
        }
    }

    private static void sound(ClientWorld world, Vec3d p, SoundEvent s, float volume) {
        if (Config.on("sounds"))
            world.playSoundClient(p.x, p.y, p.z, s, SoundCategory.PLAYERS, volume, 1f, false);
    }
}

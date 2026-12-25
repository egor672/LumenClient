package lumen;

import java.util.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** Новогодний режим: снег на земле, снегопад и гирлянды. Видишь только ты. */
final class Winter {
    private record Tile(double x, double y, double z, boolean light, int seed) {}
    private static final List<Tile> tiles = new ArrayList<>();
    private static final Random R = new Random();
    private static final int[] LIGHTS = {0xFF3B3B, 0xFFD23B, 0x3BFF6A, 0x3BC8FF, 0xFF5BE0};

    static void tick(ClientWorld world, Vec3d feet, int ticks) {
        if (!Config.on("castom")) { tiles.clear(); return; }
        world.getLevelProperties().setTimeOfDay(13000);
        for (int i = 0; i < 3 * Config.num("snowFall", 3, 1, 10); i++) {
            world.addParticleClient(ParticleTypes.SNOWFLAKE, feet.x + R.nextDouble() * 24 - 12,
                    feet.y + 2 + R.nextDouble() * 9, feet.z + R.nextDouble() * 24 - 12, 0.01, -0.09, 0.01);
        }
        if (ticks % 10 != 0) return;
        tiles.clear();
        int rad = Config.num("snowRadius", 16, 8, 28);
        var pos = new BlockPos.Mutable();
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                int x = (int) Math.floor(feet.x) + dx, z = (int) Math.floor(feet.z) + dz;
                pos.set(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z) - 1, z);
                if (Math.abs(pos.getY() - feet.y) > 24) continue;
                var state = world.getBlockState(pos);
                var shape = state.getOutlineShape(world, pos);
                if (shape.isEmpty() || !state.getFluidState().isEmpty()) continue;
                int seed = Math.floorMod(x * 73428767 ^ z * 912931, 1000);
                tiles.add(new Tile(x, pos.getY() + shape.getBoundingBox().maxY + 0.015, z,
                        state.isIn(BlockTags.LEAVES) && seed % 4 == 0, seed));
            }
        }
    }

    static void render(double time) {
        var player = net.minecraft.client.MinecraftClient.getInstance().player;
        if (Config.on("castom") && player != null) {
            // хлопья вокруг игрока: падают и качаются, считаются по времени
            for (int i = 0; i < 90 * Config.num("snowFall", 3, 1, 10); i++) {
                double x = (i * 0.754877) % 1 * 28 - 14, z = (i * 0.569840) % 1 * 28 - 14;
                double fall = ((i * 0.381966) % 1 * 14 - time * (0.035 + i % 7 * 0.004)) % 14;
                Vec3d p = new Vec3d(player.getX() + x + Math.sin(time * 0.03 + i) * 0.4,
                        player.getY() - 2 + (fall + 14) % 14, player.getZ() + z);
                if (p.squaredDistanceTo(player.getX(), player.getY() + 1.6, player.getZ()) < 4) continue;
                Fx.glow(p, i % 11 == 0 ? 0.11 : 0.055, 0xF0FFFFFF);
            }
        }
        for (Tile t : tiles) {
            int shade = 232 + t.seed % 22;
            Fx.quad(0xEC000000 | shade << 16 | shade << 8 | 255, new Vec3d(t.x, t.y, t.z), new Vec3d(t.x, t.y, t.z + 1),
                    new Vec3d(t.x + 1, t.y, t.z + 1), new Vec3d(t.x + 1, t.y, t.z));
            if (t.light) {
                double blink = 0.55 + 0.45 * Math.sin(time * 0.2 + t.seed);
                Vec3d p = new Vec3d(t.x + 0.5, t.y + 0.08, t.z + 0.5);
                Fx.glow(p, 0.32, Fx.color(LIGHTS[t.seed % LIGHTS.length], blink));
                Fx.glow(p, 0.08, Fx.color(0xFFFFFF, blink));
            }
        }
    }
}

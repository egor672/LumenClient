package lumen;

import java.util.*;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** Новогодний режим: снег на земле, снегопад и гирлянды. Видишь только ты. */
final class Winter {
    private record Tile(int x, double y, int z, int color) {}
    private static List<Tile> tiles = new ArrayList<>(), building = new ArrayList<>();
    private static final Random R = new Random();
    private static final int[] LIGHTS = {0xFF3B3B, 0xFFD23B, 0x3BFF6A, 0x3BC8FF, 0xFF5BE0};
    private static int next, rad, cx, cz;

    static void tick(ClientWorld world, Vec3d feet, int ticks) {
        if (!Config.on("castom")) { tiles.clear(); building.clear(); next = 0; return; }
        world.getLevelProperties().setTimeOfDay(13000);
        if (next == 0) {
            rad = Config.num("snowRadius", 48, 16, 96);
            cx = (int) Math.floor(feet.x);
            cz = (int) Math.floor(feet.z);
        }
        // большой радиус считаем по частям, чтобы игра не подвисала
        int side = rad * 2 + 1;
        var pos = new BlockPos.Mutable();
        for (int n = 0; n < 2500 && next < side * side; n++, next++) {
            add(world, pos, cx - rad + next % side, cz - rad + next / side, feet.y);
        }
        if (next >= side * side) {
            tiles = building;
            building = new ArrayList<>();
            next = 0;
        }
    }

    private static void add(ClientWorld world, BlockPos.Mutable pos, int x, int z, double feetY) {
        int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z) - 1;
        if (Math.abs(y - feetY) > 56) return;
        boolean canopy = false;
        int below = 0;
        // идём вниз: снег на кроне, а потом и на земле под деревом
        for (int i = 0; i < 40; i++, y--) {
            pos.set(x, y, z);
            var state = world.getBlockState(pos);
            if (!state.getFluidState().isEmpty()) return;
            var shape = state.getOutlineShape(world, pos);
            boolean tree = state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.LOGS);
            if (shape.isEmpty() || !state.isOpaque() && !tree && shape.getBoundingBox().maxY < 0.4) continue;
            if (tree && canopy) continue;
            if (canopy) {
                if (++below > 14) return; // глубже не ищем, чтобы не тратить FPS
                // под кроной или навесом: нужен пустой блок сверху и свет с неба (не дом и не пещера)
                if (!world.getBlockState(pos.up()).getOutlineShape(world, pos.up()).isEmpty()
                        && world.getBlockState(pos.up()).isOpaque()) continue;
                if (world.getLightLevel(net.minecraft.world.LightType.SKY, pos.up()) < 9) return;
            }
            int shade = 236 + Math.floorMod(x * 73428767 ^ z * 912931, 12);
            building.add(new Tile(x, y + shape.getBoundingBox().maxY + 0.015, z, 0xF2000000 | shade << 16 | shade << 8 | 252));
            if (canopy && !tree) return;
            canopy = true;
        }
    }

    private static Vec3d tree;

    /** Ёлка с огоньками и подарками: ставится там, где включили режим. */
    private static void tree(double time) {
        for (int tier = 0; tier < 3; tier++) {
            double y = tree.y + 0.4 + tier * 0.75, rad = 1.3 - tier * 0.32;
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8, b = a + Math.PI / 8;
                Vec3d top = tree.add(0, y - tree.y + 1.2, 0);
                Vec3d p = new Vec3d(tree.x + Math.cos(a) * rad, y, tree.z + Math.sin(a) * rad);
                Vec3d q = new Vec3d(tree.x + Math.cos(b) * rad, y, tree.z + Math.sin(b) * rad);
                Fx.quad(i % 2 == 0 ? 0xFF1E6B35 : 0xFF17562A, top, p, q, top);
                if (i % 2 == 0) Fx.glow(p, 0.16, Fx.color(LIGHTS[(i / 2 + tier) % LIGHTS.length], 0.6 + 0.4 * Math.sin(time * 0.2 + i)));
            }
        }
        Fx.glow(tree.add(0, 3.25, 0), 0.45, 0xFFFFD83D);
        for (int g = 0; g < 4; g++) {
            Vec3d c = tree.add(Math.cos(g * 1.6) * 1.5, 0.22, Math.sin(g * 1.6) * 1.5);
            int color = 0xFF000000 | LIGHTS[g];
            for (int side = 0; side < 4; side++) {
                double a = side * Math.PI / 2 + Math.PI / 4, b = a + Math.PI / 2;
                Vec3d p = c.add(Math.cos(a) * 0.3, -0.22, Math.sin(a) * 0.3), q = c.add(Math.cos(b) * 0.3, -0.22, Math.sin(b) * 0.3);
                Fx.quad(color, p, q, q.add(0, 0.42, 0), p.add(0, 0.42, 0));
                Fx.quad(0xFFF2F2F2, c.add(0, 0.2, 0), p.add(0, 0.42, 0), q.add(0, 0.42, 0), c.add(0, 0.2, 0));
            }
        }
    }

    private static double wrap(double v, double span) {
        return ((v % span) + span) % span - span / 2;
    }

    static void render(double time) {
        var self = net.minecraft.client.MinecraftClient.getInstance().player;
        if (!Config.on("castom") || !Config.on("tree")) tree = null;
        else if (self != null) {
            if (tree == null && self.isOnGround()) tree = new Vec3d(self.getX() + 3, self.getY(), self.getZ() + 3);
            if (tree != null) tree(time);
        }
        if (!Config.on("castom") || self == null) return;
        var camera = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d eye = camera.getPos(), look = Vec3d.fromPolar(camera.getPitch(), camera.getYaw());
        for (Tile t : tiles) {
            // то, что за спиной, не рисуем
            double dx = t.x - eye.x, dz = t.z - eye.z;
            if (dx * dx + dz * dz > 100 && dx * look.x + dz * look.z < 0) continue;
            Fx.quad(t.color, new Vec3d(t.x, t.y, t.z), new Vec3d(t.x, t.y, t.z + 1),
                    new Vec3d(t.x + 1, t.y, t.z + 1), new Vec3d(t.x + 1, t.y, t.z));
        }
        // снегопад: мелкие мягкие хлопья вдали и редкие снежинки вблизи, с ветром
        int count = 260 * Config.num("snowFall", 4, 1, 10);
        for (int i = 0; i < count; i++) {
            double span = i % 3 == 0 ? 80 : 36, speed = 0.03 + (i % 9) * 0.004;
            double x = wrap((i * 0.754877) % 1 * span + time * 0.012 + Math.sin(time * 0.025 + i) * 0.6 - eye.x, span);
            double z = wrap((i * 0.569840) % 1 * span + Math.cos(time * 0.02 + i * 1.7) * 0.6 - eye.z, span);
            double y = wrap((i * 0.381966) % 1 * 24 - time * speed - eye.y, 24);
            if (x * x + y * y + z * z < 3) continue;
            Fx.flake(eye.add(x, y, z), 0.035 + (i % 7) * 0.008, i % 23 == 0);
        }
    }
}

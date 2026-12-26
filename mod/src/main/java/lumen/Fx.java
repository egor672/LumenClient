package lumen;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import org.joml.Matrix4f;

final class Fx {
    static final int BLOOD = 0, LIGHTNING = 1, SOULS = 2, SCORCH = 3, HIT = 4, TOTEM = 5;
    private static boolean hadTotem, brightOn;
    private static final Random rnd = new Random();
    private static final LinkedList<Vec3d> trail = new LinkedList<>();
    private static final List<Vec3d> jumps = new ArrayList<>();
    private static final List<Integer> jumpStart = new ArrayList<>();
    private static boolean wasOnGround = true;
    static final String[] ESP = {"Ромб", "Призраки", "Кольцо"};
    private static final class Effect {
        final int type, life; final Vec3d pos; final double ground; final long seed; int age;
        Effect(int type, Vec3d pos, double ground) {
            this.type = type; this.pos = pos; this.ground = ground; this.seed = System.nanoTime();
            this.life = type == LIGHTNING ? 24 : type == SOULS ? 75 : type == LIGHTNING ? 24 : type == HIT ? 14 : 80;
        }
    }
    private static final List<Effect> list = new ArrayList<>();
    private static LivingEntity target;
    private static int targetTime, ticks;
    private static VertexConsumer buf;
    private static Matrix4f matrix;
    private static Vec3d cam;

    static void add(int type, Vec3d pos, double ground) {
        // ищем настоящий верх блока под целью: при смерти моб часто в воздухе
        var mc = MinecraftClient.getInstance();
        var hit = mc.world.raycast(new RaycastContext(pos, pos.add(0, -12, 0),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, mc.player));
        if (hit.getType() != HitResult.Type.MISS) ground = hit.getPos().y;
        list.add(new Effect(type, pos, ground));
    }
    static void target(LivingEntity e) {
        String kind = "espMobs";
        if (e instanceof PlayerEntity) {
            var net = MinecraftClient.getInstance().getNetworkHandler();
            // бот: «игрок», которого нет в списке игроков
            kind = net != null && net.getPlayerListEntry(e.getUuid()) == null ? "espBots" : "espPlayers";
        }
        if (Config.on(kind)) { target = e; targetTime = 100; }
    }
    static void clear() { list.clear(); trail.clear(); jumps.clear(); jumpStart.clear(); target = null; }

    static void tick() {
        ticks++;
        var player = MinecraftClient.getInstance().player;
        if (player != null) {
            var night = player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (Config.on("bright")) {
                if (night == null || night.getDuration() < 300)
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 420, 0, true, false, false));
                brightOn = true;
            } else if (brightOn) {
                player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                brightOn = false;
            }
            Vec3d feet = new Vec3d(player.getX(), player.getY(), player.getZ());
            // след: запоминаем, где игрок был недавно
            if (Config.on("trails") && (trail.isEmpty() || trail.getFirst().squaredDistanceTo(feet) > 0.01)) trail.addFirst(feet);
            else if (!trail.isEmpty()) trail.removeLast();
            while (trail.size() > Config.num("trailLen", 20, 5, 60)) trail.removeLast();
            if (Config.on("jumps") && wasOnGround && !player.isOnGround() && player.getVelocity().y > 0) {
                jumps.add(feet);
                jumpStart.add(ticks);
            }
            wasOnGround = player.isOnGround();
            boolean totem = player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING) || player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
            if (hadTotem && !totem && player.hasStatusEffect(StatusEffects.REGENERATION) && Config.on("totem"))
                add(TOTEM, feet.add(0, 1, 0), feet.y);
            hadTotem = totem;
            var world = MinecraftClient.getInstance().world;
            Winter.tick(world, feet, ticks);
            if (Config.on("world")) {
                long[] times = {6000, 12500, 18000, 23200};
                world.getLevelProperties().setTimeOfDay(times[Config.num("worldTime", 1, 0, 3)]);
            }
        }
        while (!jumpStart.isEmpty() && ticks - jumpStart.get(0) > Config.num("jumpTime", 18, 8, 60)) {
            jumpStart.remove(0);
            jumps.remove(0);
        }
        list.removeIf(e -> ++e.age >= e.life);
        if (target != null && (--targetTime <= 0 || !target.isAlive() || target.isRemoved())) target = null;
    }

    static void render(WorldRenderContext ctx) {
        if (ctx.consumers() == null || MinecraftClient.getInstance().player == null) return;
        buf = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        matrix = ctx.matrixStack().peek().getPositionMatrix();
        cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickProgress(false);
        for (Effect e : list) draw(e, e.age + delta);
        Winter.render(ticks + delta);
        atmosphere(ticks + delta);
        extras(delta);
        trajectory(delta);
        if (target != null && Config.on("esp")) esp(target.getLerpedPos(delta), ticks + delta);
    }

    private static void draw(Effect e, double t) {
        Random r = new Random(e.seed);
        double fade = Math.min(1, (e.life - t) / 15);
        Vec3d floor = new Vec3d(e.pos.x, e.ground + 0.02, e.pos.z);
        if (e.type == TOTEM) {
            int c = Config.colorOf("totemColor");
            double f = 1 - t / e.life;
            ring(floor.add(0, 0.1, 0), t * 0.12, 0.5, color(c, f));
            for (int i = 0; i < 60; i++) {
                double a = i * 0.7 + t * 0.12, rad = 0.4 + r.nextDouble() * 1.2;
                glow(floor.add(Math.cos(a) * rad, (r.nextDouble() + t * 0.04) % 2.6, Math.sin(a) * rad), 0.12, color(i % 2 == 0 ? c : 0xFFFFFF, f));
            }
        } else if (e.type == HIT) {
            int count = Config.num("hitCount", 12, 4, 48), shape = Config.num("hitShape", 0, 0, 3);
            int c = Config.colorOf("hitColor");
            double size = 0.13 * Config.scale("hitSize"), f = 1 - t / e.life;
            for (int i = 0; i < count; i++) {
                double a = r.nextDouble() * 6.28, v = 0.04 + r.nextDouble() * 0.07;
                Vec3d p = e.pos.add(Math.cos(a) * v * t, (r.nextDouble() - 0.3) * 0.1 * t, Math.sin(a) * v * t);
                particle(p, shape, size, c, f);
            }
        } else if (e.type == BLOOD) {
            double dry = 1 - 0.3 * t / e.life;
            double spread = 1 - Math.pow(1 - Math.min(1, t / 55), 3);
            for (int i = 0; i < 9; i++) {
                double a = r.nextDouble() * 6.28, d = i == 0 ? 0 : r.nextDouble() * 0.75 * spread;
                pool(floor.add(Math.cos(a) * d, i * 0.0007, Math.sin(a) * d),
                        (i == 0 ? 1.0 : 0.25 + r.nextDouble() * 0.3) * (0.2 + 0.8 * spread), r.nextDouble() * 6,
                        color(shade(i % 2 == 0 ? 0x5C0206 : 0x74040A, dry), 0.94 * fade));
            }
            glowFlat(floor.add(0.2, 0.014, -0.15), 0.3 * spread, color(0xD0606A, 0.35 * fade));
            // капли летят, падают и оставляют брызги
            for (int i = 0; i < 70; i++) {
                double a = r.nextDouble() * 6.28, v = 0.03 + r.nextDouble() * 0.15, up = r.nextDouble() * 0.28;
                double size = 0.015 + r.nextDouble() * 0.045, h = e.pos.y - floor.y;
                double land = (up + Math.sqrt(up * up + 0.176 * h)) / 0.088;
                Vec3d dir = new Vec3d(Math.cos(a) * v, 0, Math.sin(a) * v);
                if (t < land) {
                    Vec3d p = e.pos.add(dir.x * t, up * t - 0.022 * t * t, dir.z * t);
                    Vec3d back = p.subtract(dir.x, up - 0.044 * t, dir.z);
                    line(back, p, size * 1.6, color(0x8A0509, fade));
                    cube(p, size * 0.8, color(0x9C070C, fade));
                } else {
                    Vec3d p = floor.add(dir.multiply(land)).add(0, 0.008 + i * 0.0001, 0);
                    disc(p, size * 1.8, color(shade(0x70040A, dry), 0.9 * fade));
                    line(p, p.add(dir.multiply(1.2 + size * 30)), size, color(shade(0x70040A, dry), 0.8 * fade));
                }
            }
        } else if (e.type == LIGHTNING) {
            double flash = (int) t % 5 == 4 ? 0.45 : 1, a1 = fade * flash;
            int main = Config.colorOf("killColor");
            double big = Config.scale("killSize");
            for (int bolt = 0; bolt < 3; bolt++) {
                Random shape = new Random(e.seed + bolt * 31L + (int) (t / 3));
                double thick = bolt == 0 ? 1 : 0.4;
                Vec3d last = floor.add(shape.nextGaussian() * bolt, 24, shape.nextGaussian() * bolt);
                for (int i = 1; i <= 16; i++) {
                    double k = 1 - i / 16.0, wide = i == 16 ? 0 : 1.1;
                    Vec3d next = floor.add(shape.nextGaussian() * wide * (0.3 + k), 24 * k, shape.nextGaussian() * wide * (0.3 + k));
                    glowLine(last, next, 1.8 * thick * big, color(main, 0.55 * a1));
                    glowLine(last, next, 0.55 * thick * big, color(main, a1));
                    glowLine(last, next, 0.22 * thick * big, color(0xFFFFFF, a1));
                    if (bolt == 0 && i % 3 == 0) {
                        Vec3d branch = next.add(shape.nextGaussian() * 1.6, -1.5, shape.nextGaussian() * 1.6);
                        glowLine(next, branch, 0.5, color(main, a1));
                        glowLine(next, branch, 0.12, color(0xFFFFFF, a1));
                    }
                    last = next;
                }
            }
            glow(floor.add(0, 0.8, 0), 3.5 * big * Math.max(0.2, 1 - t / 20), color(main, 0.85 * a1));
            glow(floor.add(0, 0.8, 0), 1.4 * Math.max(0.2, 1 - t / 20), color(0xFFFFFF, a1));
            glowFlat(floor.add(0, 0.02, 0), 3, color(main, 0.7 * fade));
            ring(floor.add(0, 0.08, 0), t * 0.28 * big, 0.5, color(main, fade));
            for (int i = 0; i < 30; i++) {
                double a = r.nextDouble() * 6.28, v = 0.1 + r.nextDouble() * 0.18, up = 0.15 + r.nextDouble() * 0.35;
                Vec3d p = floor.add(Math.cos(a) * v * t, Math.max(0, up * t - 0.018 * t * t), Math.sin(a) * v * t);
                glowLine(p, p.add(Math.cos(a) * 0.3, 0.1, Math.sin(a) * 0.3), 0.14, color(0xFFFFFF, fade));
            }
        } else if (e.type == SOULS) {
            double rise = t * 0.055, a = Math.min(1, t / 10) * fade;
            Vec3d c = floor.add(Math.sin(t * 0.12) * 0.2, 0.5 + rise, 0), side = side(c);
            // шлейф от тела до груди, плавно сужается и колышется
            Vec3d last = c.add(0, 1.0, 0);
            for (int i = 1; i <= 24; i++) {
                double k = i / 24.0;
                Vec3d next = c.add(side.multiply(Math.sin(t * 0.25 - k * 6) * 0.3 * k)).add(0, 1.0 - k * 1.7, 0);
                glowLine(last, next, 0.95 * (1 - k) + 0.05, color(0x3FA9FF, 0.55 * a * (1 - k)));
                glowLine(last, next, 0.4 * (1 - k), color(0xDDFBFF, 0.85 * a * (1 - k)));
                last = next;
            }
            // руки-крылья
            for (int s = -1; s <= 1; s += 2) {
                Vec3d from = c.add(0, 1.0, 0);
                for (int i = 1; i <= 12; i++) {
                    double k = i / 12.0;
                    Vec3d to = c.add(side.multiply(s * k * 1.1)).add(0, 1.0 + Math.sin(k * 2.6 + t * 0.2) * 0.45 * k, 0);
                    glowLine(from, to, 0.4 * (1 - k) + 0.04, color(0x8FE9FF, 0.8 * a * (1 - k * 0.8)));
                    from = to;
                }
            }
            Vec3d head = c.add(0, 1.38, 0), front = cam.subtract(head).normalize();
            glow(head, 0.85, color(0x3FA9FF, 0.6 * a));
            glow(head, 0.33, color(0xFFFFFF, a));
            for (int s = -1; s <= 1; s += 2)
                glow(head.add(side.multiply(0.1 * s)).add(front.multiply(0.3)), 0.075, color(0x02121C, a));
            // две спирали света и искры
            for (int g = 0; g < 2; g++) {
                Vec3d prev = null;
                for (int k = 0; k < 30; k++) {
                    double s = t - k * 0.7, ang = s * 0.22 + g * Math.PI;
                    Vec3d p = floor.add(Math.cos(ang) * 0.75, Math.max(0, s) * 0.055 + 0.3, Math.sin(ang) * 0.75);
                    if (prev != null) glowLine(prev, p, 0.2 * (1 - k / 30.0), color(0x7FF6FF, a * (1 - k / 30.0)));
                    prev = p;
                }
            }
            for (int i = 0; i < 18; i++) {
                double ang = r.nextDouble() * 6.28, d = r.nextDouble() * 0.9, h = (r.nextDouble() * 2 + t * 0.04) % 3;
                glow(floor.add(Math.cos(ang) * d, h + rise * 0.5, Math.sin(ang) * d), 0.09, color(0xBFFAFF, a));
            }
            ring(floor.add(0, 0.05, 0), 0.4 + t * 0.03, 0.3, color(0x5FD8FF, a * Math.max(0, 1 - t / 45)));
        } else {
            // след Шахеда: гарь, огоньки, обломки и столб дыма
            disc(floor, 2.4, color(0x0C0A08, 0.75 * fade));
            for (int i = 0; i < 40; i++) {
                double a = r.nextDouble() * 6.28, d = r.nextDouble() * 1.7;
                Vec3d p = floor.add(Math.cos(a) * d, 0, Math.sin(a) * d), side = side(p).multiply(0.09);
                double h = 0.18 + 0.14 * Math.abs(Math.sin(t * 0.7 + i));
                quad(color(0xFF6A00, fade), p.subtract(side), p.add(side), p.add(0, h, 0), p.add(0, h, 0));
                quad(color(0xFFE23A, fade), p.subtract(side.multiply(0.5)), p.add(side.multiply(0.5)),
                        p.add(0, h * 0.6, 0), p.add(0, h * 0.6, 0));
            }
            for (int i = 0; i < 60; i++) {
                double a = r.nextDouble() * 6.28, v = 0.05 + r.nextDouble() * 0.16, up = 0.2 + r.nextDouble() * 0.45;
                double land = Math.min(t, up / 0.02);
                cube(floor.add(Math.cos(a) * v * land, Math.max(0.05, up * t - 0.022 * t * t), Math.sin(a) * v * land),
                        0.04 + r.nextDouble() * 0.09, color(0x17130F, fade));
            }
            for (int i = 0; i < 26; i++) {
                double h = Math.min(1, t / 25) * i * 0.17, wide = i > 18 ? 1.1 : 0.55;
                Vec3d p = floor.add((r.nextDouble() - 0.5) * wide, h + 0.4 + t * 0.008, (r.nextDouble() - 0.5) * wide);
                int shade = i < 6 ? 0x55504A : i > 18 ? 0x151210 : 0x302B27;
                puff(p, (i > 18 ? 0.75 : 0.5) + t * 0.004, color(t < 8 && i > 14 ? 0xB8430E : shade, 0.6 * fade));
            }
        }
    }

    private static int shade(int rgb, double k) {
        return (int) (((rgb >> 16) & 255) * k) << 16 | (int) (((rgb >> 8) & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    private static Vec3d side(Vec3d at) {
        return cam.subtract(at).crossProduct(new Vec3d(0, 1, 0)).normalize();
    }

    private static void puff(Vec3d c, double rad, int color) {
        Vec3d side = side(c), up = side.crossProduct(cam.subtract(c).normalize());
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5, b = a + Math.PI / 5;
            quad(color, c, c.add(side.multiply(Math.cos(a) * rad)).add(up.multiply(Math.sin(a) * rad)),
                    c.add(side.multiply(Math.cos(b) * rad)).add(up.multiply(Math.sin(b) * rad)), c);
        }
    }

    private static void block(BlockHitResult hit) {
        var mc = MinecraftClient.getInstance();
        var pos = hit.getBlockPos();
        var shape = mc.world.getBlockState(pos).getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return;
        var box = shape.getBoundingBox().offset(pos).expand(0.004);
        int c = Config.colorOf("blockColor");
        Vec3d[] v = new Vec3d[8];
        for (int i = 0; i < 8; i++) v[i] = new Vec3d((i & 1) == 0 ? box.minX : box.maxX,
                (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ);
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        double fill = Config.num("blockFill", 20, 0, 80) / 100.0, width = 0.012 * Config.num("blockWidth", 3, 1, 10);
        for (int[] f : faces) {
            quad(color(c, fill), v[f[0]], v[f[1]], v[f[2]], v[f[3]]);
            for (int i = 0; i < 4; i++) glowLine(v[f[i]], v[f[(i + 1) % 4]], width, color(c, 1));
        }
    }

    private static void cosmetics(Vec3d unused, Vec3d feet, float delta) {
        var player = MinecraftClient.getInstance().player;
        int c = Config.colorOf("cosmColor");
        double size = Config.scale("cosmSize"), time = ticks + delta;
        double yaw = Math.toRadians(player.getYaw(delta)), height = player.getHeight();
        Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw)), right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        if (Config.on("c_halo")) {
            ring(feet.add(0, height + 0.45, 0), 0.32 * size, 0.14, color(c, 0.9));
            ring(feet.add(0, height + 0.45, 0), 0.32 * size, 0.04, color(0xFFFFFF, 1));
        }
        for (int s = -1; s <= 1; s += 2) {
            Vec3d head = feet.add(0, height - 0.02, 0).add(right.multiply(s * 0.17));
            if (Config.on("c_horns")) {
                Vec3d mid = head.add(right.multiply(s * 0.14 * size)).add(0, 0.14 * size, 0);
                glowLine(head, mid, 0.14, color(c, 1));
                glowLine(mid, mid.add(0, 0.2 * size, 0), 0.09, color(c, 1));
            }
            if (Config.on("c_ears")) {
                Vec3d tip = head.add(right.multiply(s * 0.06)).add(0, 0.26 * size, 0);
                Vec3d in = head.subtract(right.multiply(s * 0.12)), out = head.add(right.multiply(s * 0.1));
                quad(color(c, 1), in, tip, out, out);
                quad(color(0xFFB7D0, 1), in.lerp(tip, 0.3).add(back.multiply(-0.01)), tip.add(0, -0.07, 0),
                        out.lerp(tip, 0.3).add(back.multiply(-0.01)), head);
            }
            if (Config.on("c_wings")) {
                double flap = 0.35 + 0.25 * Math.sin(time * 0.18);
                Vec3d root = feet.add(0, 1.3, 0).add(back.multiply(0.2));
                Vec3d out = right.multiply(s * Math.cos(flap)).add(back.multiply(Math.sin(flap)));
                Vec3d tip = root.add(out.multiply(1.1 * size)).add(0, 0.55 * size, 0);
                Vec3d low = root.add(out.multiply(0.75 * size)).add(0, -0.5 * size, 0);
                quad(color(c, 0.45), root, tip, low, root.add(0, -0.25, 0));
                glowLine(root, tip, 0.12, color(c, 1));
                glowLine(tip, low, 0.09, color(c, 1));
                glowLine(low, root.add(0, -0.25, 0), 0.07, color(c, 1));
            }
        }
        if (Config.on("c_tail")) {
            Vec3d last = feet.add(0, 0.8, 0).add(back.multiply(0.15));
            for (int i = 1; i <= 12; i++) {
                double k = i / 12.0;
                Vec3d next = feet.add(0, 0.8 - Math.sin(k * 2.6) * 0.3 * size, 0).add(back.multiply(0.15 + k * 0.75 * size))
                        .add(right.multiply(Math.sin(time * 0.15 - k * 4) * 0.22 * k));
                glowLine(last, next, 0.18 - k * 0.1, color(c, 1));
                last = next;
            }
        }
        if (Config.on("c_aura")) {
            for (int i = 0; i < 26; i++) {
                double a = i * 2.4 + time * 0.06, h = (i * 0.37 + time * 0.025) % 2.2;
                glow(feet.add(Math.cos(a) * 0.75, h, Math.sin(a) * 0.75), 0.09 * size, color(c, 1 - h / 2.3));
            }
        }
    }

    private static void particle(Vec3d p, int shape, double size, int c, double f) {
        Vec3d x = side(p), y = new Vec3d(0, 1, 0);
        glow(p, shape == 3 ? size * 1.3 : size, color(c, (shape == 3 ? 1 : 0.5) * f));
        if (shape == 0 || shape == 1) {
            int rays = shape == 0 ? 4 : 6;
            for (int i = 0; i < rays; i++) {
                double a = i * Math.PI * 2 / rays;
                Vec3d d = x.multiply(Math.cos(a)).add(y.multiply(Math.sin(a)));
                Vec3d end = p.add(d.multiply(size * (shape == 0 ? 1.5 : 1.2)));
                glowLine(p, end, size * 0.35, color(shape == 0 ? c : 0xFFFFFF, f));
                if (shape == 1) {
                    Vec3d mid = p.add(d.multiply(size * 0.7));
                    Vec3d n = x.multiply(-Math.sin(a)).add(y.multiply(Math.cos(a))).multiply(size * 0.35);
                    glowLine(mid, mid.add(d.multiply(size * 0.35)).add(n), size * 0.2, color(c, f));
                    glowLine(mid, mid.add(d.multiply(size * 0.35)).subtract(n), size * 0.2, color(c, f));
                }
            }
        } else if (shape == 2) {
            Vec3d[] h = new Vec3d[24];
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI / 12, s = Math.sin(a);
                double hx = s * s * s, hy = (13 * Math.cos(a) - 5 * Math.cos(2 * a) - 2 * Math.cos(3 * a) - Math.cos(4 * a)) / 16;
                h[i] = p.add(x.multiply(hx * size)).add(y.multiply(hy * size));
            }
            path(h, size * 0.4, color(c, f));
        }
    }

    /** Секунды полёта для подписи на экране, меньше нуля = нечего показывать. */
    static double flight = -1;

    private static void trajectory(float delta) {
        var mc = MinecraftClient.getInstance();
        flight = -1;
        // только в одиночном мире: на серверах это преимущество над другими
        if (!Config.on("traj") || !mc.isInSingleplayer()) return;
        var player = mc.player;
        ItemStack stack = player.getMainHandStack();
        double speed, gravity = 0.03, lift = 0;
        if (stack.isOf(Items.ENDER_PEARL) || stack.isOf(Items.SNOWBALL) || stack.isOf(Items.EGG)) speed = 1.5;
        else if (stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION)) { speed = 0.5; gravity = 0.05; lift = 20; }
        else if (stack.isOf(Items.EXPERIENCE_BOTTLE)) { speed = 0.7; gravity = 0.07; lift = 20; }
        else if (stack.isOf(Items.BOW) && player.isUsingItem()) {
            double charge = Math.min(1, player.getItemUseTime() / 20.0);
            speed = 3 * (charge * charge + 2 * charge) / 3;
            gravity = 0.05;
        } else if (stack.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(stack)) { speed = 3.15; gravity = 0.05; }
        else if (stack.isOf(Items.TRIDENT) && player.isUsingItem()) { speed = 2.5; gravity = 0.05; }
        else return;

        double yaw = Math.toRadians(player.getYaw(delta)), pitch = Math.toRadians(player.getPitch(delta));
        double up = Math.toRadians(player.getPitch(delta) - lift);
        Vec3d v = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(up), Math.cos(yaw) * Math.cos(pitch))
                .normalize().multiply(speed);
        Vec3d pos = player.getCameraPosVec(delta).add(0, -0.1, 0);
        double width = 0.012 * Config.num("trajWidth", 3, 1, 10);
        int c = Config.colorOf("trajColor");
        for (int tick = 1; tick <= 100; tick++) {
            Vec3d next = pos.add(v);
            var hit = mc.world.raycast(new RaycastContext(pos, next,
                    RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
            boolean landed = hit.getType() != HitResult.Type.MISS;
            if (landed) next = hit.getPos();
            if (tick > 1) glowLine(pos, next, width * 2, color(c, 1));
            if (landed) {
                glow(next, 0.35, color(c, 0.9));
                glow(next, 0.12, color(0xFFFFFF, 1));
                flight = tick / 20.0;
                return;
            }
            pos = next;
            v = v.multiply(0.99).add(0, -gravity, 0);
        }
    }

    private static void atmosphere(double time) {
        if (!Config.on("atmo")) return;
        int shape = Config.num("atmoShape", 1, 0, 3), count = Config.num("atmoNum", 60, 10, 250);
        double span = 2.0 * Config.num("atmoRadius", 20, 5, 250), size = 0.1 * Config.scale("atmoSize");
        int c = Config.colorOf("atmoColor");
        for (int i = 0; i < count; i++) {
            double x = around((i * 0.754877) % 1 * span + Math.sin(time * 0.02 + i) - cam.x, span);
            double z = around((i * 0.569840) % 1 * span + Math.cos(time * 0.017 + i) - cam.z, span);
            double y = around((i * 0.381966) % 1 * 20 - time * 0.03 - cam.y, 20);
            if (x * x + y * y + z * z < 4) continue;
            particle(cam.add(x, y, z), shape, size, c, 0.9);
        }
    }

    private static double around(double v, double span) { return ((v % span) + span) % span - span / 2; }

    private static void extras(float delta) {
        var mc = MinecraftClient.getInstance();
        Vec3d feet = mc.player.getLerpedPos(delta);
        int c = Config.colorOf("trailColor");
        double tall = Config.scale("trailTall");
        if (Config.on("trails") && trail.size() > 1) {
            Vec3d last = feet;
            for (int i = 1; i < trail.size(); i++) {
                Vec3d next = trail.get(i);
                double f = 1 - (double) i / trail.size();
                vertex(last.add(0, 0.05, 0), color(c, 0.55 * f));
                vertex(next.add(0, 0.05, 0), color(c, 0.55 * f));
                vertex(next.add(0, tall, 0), color(c, 0));
                vertex(last.add(0, tall, 0), color(c, 0));
                glowLine(last.add(0, 0.07, 0), next.add(0, 0.07, 0), 0.12, color(c, f));
                last = next;
            }
        }
        for (int i = 0; i < jumps.size(); i++) {
            double t = ticks - jumpStart.get(i) + delta, f = Math.max(0, 1 - t / 18);
            Vec3d at = jumps.get(i).add(0, 0.04, 0);
            f = Math.max(0, 1 - t / Config.num("jumpTime", 18, 8, 60));
            double rad = (0.3 + t * 0.09) * Config.scale("jumpSize");
            ring(at, rad, 0.35, color(Config.colorOf("jumpColor"), 0.9 * f));
            ring(at, rad, 0.07, color(0xFFFFFF, f));
        }
        if (Config.on("block") && mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
            block(hit);
        if (Config.on("cosm") && !mc.options.getPerspective().isFirstPerson()) cosmetics(feet, mc.player.getLerpedPos(delta), delta);
        if (Config.on("hat") && !mc.options.getPerspective().isFirstPerson()) santa(feet, delta);
    }

    private static double hatLight = 1;

    private static void santa(Vec3d feet, float delta) {
        var player = MinecraftClient.getInstance().player;
        double yaw = Math.toRadians(player.getHeadYaw()), size = 0.85 * Config.scale("hatSize"), tall = 0.85 * Config.scale("hatTall");
        // темнеет вместе с миром, чтобы не светился
        var head = net.minecraft.util.math.BlockPos.ofFloored(feet.add(0, player.getHeight(), 0));
        hatLight = 0.3 + 0.6 * MinecraftClient.getInstance().world.getLightLevel(head) / 15.0;
        int red = Config.colorOr("hatColor", 0xC8161F);
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d base = feet.add(0, player.getHeight() - 0.06, 0);
        // красный колпак: от головы вверх и плавно заваливается набок
        int steps = 14, sides = 32;
        Vec3d[][] ring = new Vec3d[steps + 1][sides];
        Vec3d tip = base;
        for (int i = 0; i <= steps; i++) {
            double k = (double) i / steps, rad = 0.34 * size * Math.pow(1 - k, 0.8) + 0.035;
            tip = base.add(right.multiply(k * k * 0.55 * size)).add(0, (0.62 * k - 0.34 * k * k * k) * tall * size, 0);
            for (int j = 0; j < sides; j++) {
                double a = j * Math.PI * 2 / sides;
                ring[i][j] = tip.add(Math.cos(a) * rad, 0, Math.sin(a) * rad);
            }
        }
        for (int i = 0; i < steps; i++)
            for (int j = 0; j < sides; j++)
                quad(lit(red, j, sides), ring[i][j], ring[i][(j + 1) % sides], ring[i + 1][(j + 1) % sides], ring[i + 1][j]);
        // толстая меховая кайма
        double[][] fur = {{0.34, -0.05}, {0.40, -0.02}, {0.415, 0.04}, {0.39, 0.10}, {0.31, 0.12}};
        for (int i = 0; i < fur.length - 1; i++)
            for (int j = 0; j < sides; j++) {
                double a = j * Math.PI * 2 / sides, c = (j + 1) * Math.PI * 2 / sides;
                double r0 = fur[i][0] * size, r1 = fur[i + 1][0] * size;
                quad(lit(0xFFFFFF, j, sides),
                        base.add(Math.cos(a) * r0, fur[i][1], Math.sin(a) * r0), base.add(Math.cos(c) * r0, fur[i][1], Math.sin(c) * r0),
                        base.add(Math.cos(c) * r1, fur[i + 1][1], Math.sin(c) * r1), base.add(Math.cos(a) * r1, fur[i + 1][1], Math.sin(a) * r1));
            }
        // круглый помпон
        double r = 0.11 * size;
        for (int i = 0; i < 10; i++)
            for (int j = 0; j < 16; j++) {
                double p = Math.PI * i / 10, q = Math.PI * (i + 1) / 10, a = j * Math.PI / 8, c = (j + 1) * Math.PI / 8;
                quad(lit(0xFFFFFF, j, 16), ball(tip, r, p, a), ball(tip, r, p, c), ball(tip, r, q, c), ball(tip, r, q, a));
            }
    }

    private static Vec3d ball(Vec3d center, double r, double down, double around) {
        return center.add(Math.sin(down) * Math.cos(around) * r, Math.cos(down) * r, Math.sin(down) * Math.sin(around) * r);
    }

    /** Мягкая тень по кругу, чтобы форма выглядела объёмной. */
    private static int lit(int rgb, int j, int sides) {
        return 0xFF000000 | shade(rgb, hatLight * (0.82 + 0.18 * Math.cos(j * Math.PI * 2 / sides - 0.8)));
    }

    private static void esp(Vec3d feet, double t) {
        Vec3d mid = feet.add(0, target.getHeight() * 0.55, 0);
        double w = target.getWidth();
        int c = Config.colorOf("espColor"), mode = Config.espMode();
        double k0 = Config.num("espSize", 100, 40, 200) / 100.0;
        if (mode == 0) {
            Vec3d view = cam.subtract(mid).normalize();
            Vec3d side = view.crossProduct(new Vec3d(0, 1, 0)).normalize(), up = side.crossProduct(view);
            Vec3d center = mid.add(view.multiply(w * 0.85));
            double half = Math.max(0.34, w * 0.6) * k0 * (1 + 0.07 * Math.sin(t * 0.2)), corner = half * 0.42;
            double turn = Math.PI / 4 + t * 0.05;
            // квадрат со скруглёнными углами: четыре дуги
            Vec3d[] p = new Vec3d[64];
            for (int i = 0; i < 64; i++) {
                int q = i / 16;
                double a = q * Math.PI / 2 + (i % 16) / 15.0 * Math.PI / 2;
                double x = (q == 0 || q == 3 ? 1 : -1) * (half - corner) + Math.cos(a) * corner;
                double y = (q < 2 ? 1 : -1) * (half - corner) + Math.sin(a) * corner;
                p[i] = center.add(side.multiply(x * Math.cos(turn) - y * Math.sin(turn)))
                        .add(up.multiply(x * Math.sin(turn) + y * Math.cos(turn)));
            }
            glow(center, half * 1.5, color(c, 0.22));
            path(p, 0.34 * k0, color(c, 0.6));
            path(p, 0.11 * k0, color(c, 1));
            path(p, 0.035 * k0, color(0xFFFFFF, 1));
        } else if (mode == 1) {
            for (int g = 0; g < 3; g++) {
                for (int k = 70; k >= 0; k--) {
                    double a = t * 0.2 - k * 0.028 + g * 2.094, f = 1 - k / 72.0;
                    double y = Math.sin(t * 0.09 - k * 0.012 + g * 2.1) * target.getHeight() * 0.36;
                    Vec3d p = mid.add(Math.cos(a) * (w + 0.18) * k0, y, Math.sin(a) * (w + 0.18) * k0);
                    glow(p, (0.04 + 0.17 * f) * k0, color(c, 0.6 * f * f));
                    if (k == 0) {
                        glow(p, 0.34 * k0, color(c, 0.9));
                        glow(p, 0.11 * k0, color(0xFFFFFF, 1));
                    }
                }
            }
        } else {
            double phase = t * 0.11, y = (Math.sin(phase) + 1) / 2 * target.getHeight(), rad = (w + 0.22) * k0;
            double tail = -Math.cos(phase) * 0.45;
            Vec3d[] p = new Vec3d[96];
            for (int i = 0; i < 96; i++) {
                double a = i * Math.PI / 48;
                p[i] = feet.add(Math.cos(a) * rad, y, Math.sin(a) * rad);
            }
            // мягкий шлейф за кольцом
            for (int i = 0; i < 96; i++) {
                Vec3d a = p[i], b = p[(i + 1) % 96];
                vertex(a, color(c, 0.55));
                vertex(b, color(c, 0.55));
                vertex(b.add(0, tail, 0), color(c, 0));
                vertex(a.add(0, tail, 0), color(c, 0));
            }
            path(p, 0.2 * k0, color(c, 0.8));
            path(p, 0.05 * k0, color(0xFFFFFF, 1));
        }
    }

    /** Замкнутая гладкая лента: соседние куски имеют общие края, без зубцов. */
    private static void path(Vec3d[] p, double width, int color) {
        int n = p.length, edge = color & 0xFFFFFF;
        Vec3d[] off = new Vec3d[n];
        for (int i = 0; i < n; i++) {
            Vec3d along = p[(i + 1) % n].subtract(p[(i + n - 1) % n]);
            off[i] = along.crossProduct(cam.subtract(p[i])).normalize().multiply(width / 2);
        }
        for (int i = 0; i < n; i++) {
            int k = (i + 1) % n;
            for (int s = -1; s <= 1; s += 2) {
                vertex(p[i], color);
                vertex(p[k], color);
                vertex(p[k].add(off[k].multiply(s)), edge);
                vertex(p[i].add(off[i].multiply(s)), edge);
            }
        }
    }

    private static void vertex(Vec3d p, int color) {
        Vec3d v = p.subtract(cam);
        buf.vertex(matrix, (float) v.x, (float) v.y, (float) v.z).color(color);
    }

    /** Линия с мягкими краями. */
    private static void glowLine(Vec3d a, Vec3d b, double width, int color) {
        Vec3d n = b.subtract(a).crossProduct(cam.subtract(a)).normalize().multiply(width / 2);
        int edge = color & 0xFFFFFF;
        for (int s = -1; s <= 1; s += 2) {
            vertex(a, color);
            vertex(b, color);
            vertex(b.add(n.multiply(s)), edge);
            vertex(a.add(n.multiply(s)), edge);
        }
    }

    private static void fan(Vec3d c, Vec3d x, Vec3d y, double rad, int color) {
        int edge = color & 0xFFFFFF;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16, b = a + Math.PI / 16;
            vertex(c, color);
            vertex(c.add(x.multiply(Math.cos(a) * rad)).add(y.multiply(Math.sin(a) * rad)), edge);
            vertex(c.add(x.multiply(Math.cos(b) * rad)).add(y.multiply(Math.sin(b) * rad)), edge);
            vertex(c, color);
        }
    }

    static void glow(Vec3d c, double rad, int color) {
        Vec3d x = side(c);
        fan(c, x, x.crossProduct(cam.subtract(c).normalize()), rad, color);
    }

    /** Одна снежинка: мягкая точка, а крупные с шестью лучами. */
    static void flake(Vec3d c, double r, boolean star) {
        Vec3d x = side(c), y = x.crossProduct(cam.subtract(c).normalize());
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4, b = a + Math.PI / 4;
            vertex(c, 0xFFFFFFFF);
            vertex(c.add(x.multiply(Math.cos(a) * r)).add(y.multiply(Math.sin(a) * r)), 0x30FFFFFF);
            vertex(c.add(x.multiply(Math.cos(b) * r)).add(y.multiply(Math.sin(b) * r)), 0x30FFFFFF);
            vertex(c, 0xFFFFFFFF);
        }
        if (!star) return;
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            glowLine(c, c.add(x.multiply(Math.cos(a) * r * 2.6)).add(y.multiply(Math.sin(a) * r * 2.6)), r * 0.7, 0xE0FFFFFF);
        }
    }

    private static void glowFlat(Vec3d c, double rad, int color) {
        fan(c, new Vec3d(1, 0, 0), new Vec3d(0, 0, 1), rad, color);
    }

    private static void ring(Vec3d c, double rad, double width, int color) {
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 24, b = a + Math.PI / 24;
            glowLine(c.add(Math.cos(a) * rad, 0, Math.sin(a) * rad), c.add(Math.cos(b) * rad, 0, Math.sin(b) * rad), width, color);
        }
    }

    /** Пятно с неровным, но гладким краем. */
    private static void pool(Vec3d c, double rad, double phase, int color) {
        Vec3d prev = null;
        for (int i = 0; i <= 48; i++) {
            double a = i * Math.PI / 24;
            double k = rad * (1 + 0.16 * Math.sin(3 * a + phase) + 0.09 * Math.sin(7 * a + phase * 2));
            Vec3d p = c.add(Math.cos(a) * k, 0, Math.sin(a) * k);
            if (prev != null) quad(color, c, prev, p, c);
            prev = p;
        }
    }

    static int color(int rgb, double alpha) {
        return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | (rgb & 0xFFFFFF);
    }

    static void quad(int color, Vec3d... points) {
        for (Vec3d p : points) {
            Vec3d v = p.subtract(cam);
            buf.vertex(matrix, (float) v.x, (float) v.y, (float) v.z).color(color);
        }
    }

    private static void line(Vec3d a, Vec3d b, double width, int color) {
        Vec3d side = b.subtract(a).crossProduct(cam.subtract(a)).normalize().multiply(width / 2);
        quad(color, a.add(side), b.add(side), b.subtract(side), a.subtract(side));
    }

    private static void disc(Vec3d c, double r, int color) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12, b = a + Math.PI / 12;
            quad(color, c, c.add(Math.cos(a) * r, 0, Math.sin(a) * r), c.add(Math.cos(b) * r, 0, Math.sin(b) * r), c);
        }
    }

    private static void cube(Vec3d c, double s, int color) {
        Vec3d[] v = new Vec3d[8];
        for (int i = 0; i < 8; i++) v[i] = c.add((i & 1) == 0 ? -s : s, (i & 2) == 0 ? -s : s, (i & 4) == 0 ? -s : s);
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        for (int[] f : faces) quad(color, v[f[0]], v[f[1]], v[f[2]], v[f[3]]);
    }
}

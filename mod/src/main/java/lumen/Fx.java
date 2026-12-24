package lumen;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

final class Fx {
    static final int BLOOD = 0, LIGHTNING = 1, SOULS = 2, SCORCH = 3;
    static final String[] ESP = {"Ромб", "Призраки", "Кольцо"};
    private static final class Effect {
        final int type, life; final Vec3d pos; final double ground; final long seed; int age;
        Effect(int type, Vec3d pos, double ground) {
            this.type = type; this.pos = pos; this.ground = ground; this.seed = System.nanoTime();
            this.life = type == LIGHTNING ? 24 : type == SOULS ? 60 : 80;
        }
    }
    private static final List<Effect> list = new ArrayList<>();
    private static LivingEntity target;
    private static int targetTime, ticks;
    private static VertexConsumer buf;
    private static Matrix4f matrix;
    private static Vec3d cam;

    static void add(int type, Vec3d pos, double ground) { list.add(new Effect(type, pos, ground)); }
    static void target(LivingEntity e) {
        String kind = "espMobs";
        if (e instanceof PlayerEntity) {
            var net = MinecraftClient.getInstance().getNetworkHandler();
            // бот: «игрок», которого нет в списке игроков
            kind = net != null && net.getPlayerListEntry(e.getUuid()) == null ? "espBots" : "espPlayers";
        }
        if (Config.on(kind)) { target = e; targetTime = 100; }
    }
    static void clear() { list.clear(); target = null; }

    static void tick() {
        ticks++;
        list.removeIf(e -> ++e.age >= e.life);
        if (target != null && (--targetTime <= 0 || !target.isAlive() || target.isRemoved())) target = null;
    }

    static void render(WorldRenderContext ctx) {
        if (ctx.consumers() == null || (list.isEmpty() && target == null)) return;
        buf = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        matrix = ctx.matrixStack().peek().getPositionMatrix();
        cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickProgress(false);
        for (Effect e : list) draw(e, e.age + delta);
        if (target != null && Config.on("esp")) esp(target.getLerpedPos(delta), ticks + delta);
    }

    private static void draw(Effect e, double t) {
        Random r = new Random(e.seed);
        double fade = Math.min(1, (e.life - t) / 15);
        Vec3d floor = new Vec3d(e.pos.x, e.ground + 0.02, e.pos.z);
        if (e.type == BLOOD) {
            double dry = 1 - 0.35 * t / e.life;
            // лужа неровной формы из пятен разных оттенков
            for (int i = 0; i < 16; i++) {
                double a = r.nextDouble() * 6.28, d = r.nextDouble() * 0.6, grow = Math.min(1, t / (12 + i));
                disc(floor.add(Math.cos(a) * d * grow, i * 0.0006, Math.sin(a) * d * grow),
                        (0.2 + r.nextDouble() * 0.35) * grow, color(shade(i % 3 == 0 ? 0x4A0004 : 0x6B0309, dry), 0.93 * fade));
            }
            // блики, чтобы кровь выглядела мокрой
            for (int i = 0; i < 6; i++) {
                disc(floor.add(r.nextGaussian() * 0.25, 0.012, r.nextGaussian() * 0.25),
                        0.04, color(0xC8555C, 0.45 * fade * Math.min(1, t / 20)));
            }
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
            // плоская 2D-молния, всегда повёрнута к камере
            Vec3d side = side(floor);
            double drop = Math.min(1, t / 3), flash = (int) t % 4 == 3 ? 0.4 : 1;
            double[][] zig = {{0.9, 9}, {-0.5, 6.2}, {0.45, 5.9}, {-0.6, 3}, {0.25, 2.8}, {0, 0}};
            double[] width = {0.05, 0.75, 0.6, 0.55, 0.4, 0.02};
            double[][] glow = {{2.6, 0.18}, {1.6, 0.4}, {1.0, 0.95}, {0.4, 1}};
            for (int layer = 0; layer < glow.length; layer++) {
                int c = color(layer == 3 ? 0xFFFFFF : Config.color(), glow[layer][1] * fade * flash);
                for (int k = 0; k < zig.length - 1 && k < drop * 5; k++) {
                    Vec3d a = floor.add(side.multiply(zig[k][0])).add(0, zig[k][1], 0);
                    Vec3d b = floor.add(side.multiply(zig[k + 1][0])).add(0, zig[k + 1][1], 0);
                    Vec3d wa = side.multiply(width[k] * glow[layer][0] / 2), wb = side.multiply(width[k + 1] * glow[layer][0] / 2);
                    quad(c, a.add(wa), b.add(wb), b.subtract(wb), a.subtract(wa));
                }
            }
            for (int ring = 0; ring < 2; ring++) {
                double rad = Math.max(0, t - ring * 4) * 0.16;
                for (int i = 0; i < 32; i++) {
                    double a = i * Math.PI / 16, b = a + Math.PI / 16;
                    line(floor.add(Math.cos(a) * rad, 0.05, Math.sin(a) * rad),
                            floor.add(Math.cos(b) * rad, 0.05, Math.sin(b) * rad), 0.12, color(Config.color(), fade));
                }
            }
            for (int i = 0; i < 14; i++) {
                double a = r.nextDouble() * 6.28, v = 0.08 + r.nextDouble() * 0.12;
                cube(floor.add(Math.cos(a) * v * t, Math.max(0, 0.25 * t - 0.012 * t * t), Math.sin(a) * v * t),
                        0.05, color(0xFFFFFF, fade));
            }
        } else if (e.type == SOULS) {
            // призрачная фигура поднимается из тела
            Vec3d c = floor.add(Math.sin(t * 0.15) * 0.25, 0.4 + t * 0.06, 0);
            Vec3d side = side(c);
            double a = Math.min(1, t / 8) * fade;
            int soul = color(0x9FF4FF, 0.65 * a), halo = color(0x35C3F3, 0.2 * a);
            puff(c.add(0, 1.35, 0), 0.26, soul);
            puff(c.add(0, 1.35, 0), 0.45, halo);
            quad(soul, c.add(side.multiply(-0.3)).add(0, 1.05, 0), c.add(side.multiply(0.3)).add(0, 1.05, 0),
                    c.add(side.multiply(0.2)).add(0, 0.35, 0), c.add(side.multiply(-0.2)).add(0, 0.35, 0));
            for (int s = -1; s <= 1; s += 2)
                line(c.add(side.multiply(0.28 * s)).add(0, 1.0, 0),
                        c.add(side.multiply(0.75 * s)).add(0, 1.1 + 0.2 * Math.sin(t * 0.3), 0), 0.13, soul);
            Vec3d last = c.add(0, 0.35, 0);
            for (int i = 1; i <= 6; i++) {
                Vec3d next = c.add(side.multiply(Math.sin(t * 0.3 - i) * 0.05 * i)).add(0, 0.35 - i * 0.16, 0);
                line(last, next, 0.36 * (1 - i / 7.0), color(0x9FF4FF, 0.5 * a * (1 - i / 7.0)));
                last = next;
            }
            for (int s = -1; s <= 1; s += 2)
                puff(c.add(side.multiply(0.09 * s)).add(cam.subtract(c).normalize().multiply(0.28)).add(0, 1.38, 0),
                        0.05, color(0x06232B, a));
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

    private static void esp(Vec3d feet, double t) {
        Vec3d mid = feet.add(0, target.getHeight() * 0.55, 0);
        double w = target.getWidth();
        int c = Config.color(), mode = Config.espMode();
        if (mode == 0) {
            Vec3d view = cam.subtract(mid).normalize();
            Vec3d side = view.crossProduct(new Vec3d(0, 1, 0)).normalize(), up = side.crossProduct(view);
            Vec3d center = mid.add(view.multiply(w * 0.8));
            double size = Math.max(0.45, w * 0.8) * (1 + 0.08 * Math.sin(t * 0.25));
            Vec3d[] p = new Vec3d[4];
            for (int i = 0; i < 4; i++) {
                double a = t * 0.07 + i * Math.PI / 2;
                p[i] = center.add(side.multiply(Math.cos(a) * size)).add(up.multiply(Math.sin(a) * size));
            }
            for (int i = 0; i < 4; i++) {
                for (Vec3d other : new Vec3d[]{p[(i + 1) % 4], p[(i + 3) % 4]}) {
                    Vec3d end = p[i].lerp(other, 0.38);
                    line(p[i], end, 0.17, color(c, 0.25));
                    line(p[i], end, 0.08, color(c, 1));
                    line(p[i], end, 0.025, color(0xFFFFFF, 1));
                }
            }
            quad(color(c, 0.16), p[0], p[1], p[2], p[3]);
        } else if (mode == 1) {
            for (int g = 0; g < 3; g++) {
                for (int k = 0; k < 16; k++) {
                    double a = t * 0.22 - k * 0.14 + g * 2.094;
                    double y = Math.sin(t * 0.1 - k * 0.06 + g * 2) * target.getHeight() * 0.35;
                    cube(mid.add(Math.cos(a) * (w + 0.15), y, Math.sin(a) * (w + 0.15)),
                            0.08 * (1 - k / 18.0), color(c, 1 - k / 17.0));
                }
            }
        } else {
            double y = (Math.sin(t * 0.12) + 1) / 2 * target.getHeight(), rad = w + 0.2;
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16, b = a + Math.PI / 16;
                line(feet.add(Math.cos(a) * rad, y, Math.sin(a) * rad),
                        feet.add(Math.cos(b) * rad, y, Math.sin(b) * rad), 0.04, color(c, 1));
            }
        }
    }

    private static int color(int rgb, double alpha) {
        return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | (rgb & 0xFFFFFF);
    }

    private static void quad(int color, Vec3d... points) {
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

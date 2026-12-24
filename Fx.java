package lumen;

import java.util.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

final class Fx {
    static final int BLOOD = 0, LIGHTNING = 1, SOULS = 2, SCORCH = 3;
    static final String[] ESP = {"Ромб", "Призраки", "Кольцо"};
    private static final class Effect {
        final int type, life; final Vec3d pos; final double ground; final long seed; int age;
        Effect(int type, Vec3d pos, double ground) {
            this.type = type; this.pos = pos; this.ground = ground; this.seed = System.nanoTime();
            this.life = type == LIGHTNING ? 16 : 60;
        }
    }
    private static final List<Effect> list = new ArrayList<>();
    private static LivingEntity target;
    private static int targetTime, ticks;
    private static VertexConsumer buf;
    private static Matrix4f matrix;
    private static Vec3d cam;

    static void add(int type, Vec3d pos, double ground) { list.add(new Effect(type, pos, ground)); }
    static void target(LivingEntity e) { target = e; targetTime = 60; }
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
            disc(floor, Math.min(1.3, t / 8), color(0x6E0000, 0.85 * fade));
            for (int i = 0; i < 45; i++) {
                double a = r.nextDouble() * 6.28, speed = 0.04 + r.nextDouble() * 0.14, up = r.nextDouble() * 0.3;
                Vec3d p = e.pos.add(Math.cos(a) * speed * Math.min(t, 18), up * t - 0.022 * t * t,
                        Math.sin(a) * speed * Math.min(t, 18));
                if (p.y < floor.y) p = new Vec3d(p.x, floor.y, p.z);
                cube(p, 0.04 + r.nextDouble() * 0.06, color(0xB00010, fade));
            }
        } else if (e.type == LIGHTNING) {
            Random shape = new Random(e.seed + (int) (t / 2));
            Vec3d last = floor.add(0, 16, 0);
            for (int i = 1; i <= 14; i++) {
                double spread = i == 14 ? 0 : 0.6;
                Vec3d next = floor.add(shape.nextGaussian() * spread, 16 - i * 16.0 / 14, shape.nextGaussian() * spread);
                line(last, next, 0.28, color(Config.color(), 0.4 * fade));
                line(last, next, 0.08, color(0xFFFFFF, fade));
                last = next;
            }
            disc(floor, 0.3 + t / 6, color(Config.color(), 0.45 * fade));
        } else if (e.type == SOULS) {
            for (int i = 0; i < 7; i++) {
                for (int k = 0; k < 9; k++) {
                    double s = Math.max(0, t - k * 1.3), rad = 0.4 + s * 0.015, a = i * 0.9 + s * 0.18;
                    cube(e.pos.add(Math.cos(a) * rad, s * (0.03 + i * 0.006), Math.sin(a) * rad),
                            0.11 - k * 0.01, color(0x55E8FF, fade * (1 - k / 10.0)));
                }
            }
        } else {
            disc(floor, 1.8, color(0x0C0A08, 0.8 * fade));
            for (int i = 0; i < 22; i++) {
                double a = r.nextDouble() * 6.28, d = r.nextDouble() * 1.6;
                Vec3d p = floor.add(Math.cos(a) * d, 0.05, Math.sin(a) * d);
                double flicker = 0.5 + 0.5 * Math.sin(t * 0.9 + i);
                cube(p, 0.05 + 0.08 * flicker, color(flicker > 0.6 ? 0xFFC21A : 0xFF5A0A, fade));
                if (i < 8) {
                    double rise = (t * 0.06 + i * 0.4) % 3;
                    cube(p.add(0, rise, 0), 0.12 + rise * 0.1, color(0x222222, fade * (0.55 - rise * 0.16)));
                }
            }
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
            double size = 0.45 + 0.05 * Math.sin(t * 0.3);
            Vec3d[] p = new Vec3d[4];
            for (int i = 0; i < 4; i++) {
                double a = t * 0.08 + i * Math.PI / 2;
                p[i] = center.add(side.multiply(Math.cos(a) * size)).add(up.multiply(Math.sin(a) * size));
            }
            for (int i = 0; i < 4; i++) {
                line(p[i], p[(i + 1) % 4], 0.05, color(c, 1));
                cube(p[i], 0.05, color(0xFFFFFF, 1));
            }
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

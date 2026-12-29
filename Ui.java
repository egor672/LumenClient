package lumen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Гладкие прямоугольники, шрифт без тени и перетаскивание виджетов при открытом чате. */
final class Ui {
    static final int PANEL = 0xF0141419, ITEM = 0xFF1C1C23, HOVER = 0xFF262630, DIM = 0xFF8C8C9C;
    private static String dragging;
    private static int dx, dy;

    static Text font(String s) {
        return Text.literal(s);
    }
    static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(font(s)); }
    static void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(MinecraftClient.getInstance().textRenderer, font(s), x, y, color, false);
    }
    /** Цвет текста поверх заливки: на светлом тёмный. */
    static int on(int bg) {
        int light = (((bg >> 16) & 255) * 3 + ((bg >> 8) & 255) * 6 + (bg & 255)) / 10;
        return light > 165 ? 0xFF15151A : 0xFFFFFFFF;
    }

    static void round(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        var m = ctx.getMatrices();
        // учитываем увеличение меню, иначе углы выходят пиксельными
        int g = (int) Math.max(1, Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor() * m.m00()));
        m.pushMatrix();
        m.scale(1f / g, 1f / g);
        int X = x * g, Y = y * g, W = w * g, H = h * g, R = Math.min(radius * g, Math.min(W, H) / 2);
        ctx.fill(X, Y + R, X + W, Y + H - R, color);
        for (int i = 0; i < R; i++) {
            double cut = R - Math.sqrt((double) R * R - (R - i - 0.5) * (R - i - 0.5));
            int in = (int) Math.ceil(cut);
            // полупрозрачный крайний пиксель сглаживает ступеньки
            int soft = (int) ((color >>> 24) * (in - cut)) << 24 | (color & 0xFFFFFF);
            for (int row : new int[]{Y + i, Y + H - 1 - i}) {
                ctx.fill(X + in, row, X + W - in, row + 1, color);
                if (in > 0) {
                    ctx.fill(X + in - 1, row, X + in, row + 1, soft);
                    ctx.fill(X + W - in, row, X + W - in + 1, row + 1, soft);
                }
            }
        }
        m.popMatrix();
    }

    /** Скруглённая плашка с переходом цвета слева направо. */
    static void gradient(DrawContext ctx, int x, int y, int w, int h, int radius, int from, int to) {
        var m = ctx.getMatrices();
        // учитываем увеличение меню, иначе углы выходят пиксельными
        int g = (int) Math.max(1, Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor() * m.m00()));
        m.pushMatrix();
        m.scale(1f / g, 1f / g);
        int W = w * g, H = h * g, R = Math.min(radius * g, Math.min(W, H) / 2);
        for (int i = 0; i < W; i++) {
            int edge = Math.min(i, W - 1 - i);
            int cut = edge >= R ? 0 : (int) Math.ceil(R - Math.sqrt((double) R * R - (R - edge - 0.5) * (R - edge - 0.5)));
            double k = (double) i / W;
            int color = 0xFF000000;
            for (int shift = 0; shift <= 16; shift += 8)
                color |= (int) (((from >> shift) & 255) * (1 - k) + ((to >> shift) & 255) * k) << shift;
            ctx.fill(x * g + i, y * g + cut, x * g + i + 1, y * g + H - cut, color);
        }
        m.popMatrix();
    }

    /** Позиция виджета; при открытом чате его можно тащить мышью. */
    static int[] drag(String key, int defX, int defY, int w, int h) {
        var mc = MinecraftClient.getInstance();
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        int x = Config.num("px_" + key, defX, -50, 4000), y = Config.num("py_" + key, defY, -50, 4000);
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
        if (mc.currentScreen instanceof ChatScreen && down) {
            int mx = (int) (mc.mouse.getX() * sw / mc.getWindow().getWidth());
            int my = (int) (mc.mouse.getY() * sh / mc.getWindow().getHeight());
            if (dragging == null && mx >= x && mx < x + w && my >= y && my < y + h) {
                dragging = key;
                dx = mx - x;
                dy = my - y;
            }
            if (key.equals(dragging)) { x = mx - dx; y = my - dy; }
        } else if (key.equals(dragging)) {
            Config.set("px_" + key, x);
            Config.set("py_" + key, y);
            dragging = null;
        }
        if (key.equals(dragging)) { Config.put("px_" + key, x); Config.put("py_" + key, y); }
        return new int[]{Math.max(0, Math.min(sw - w, x)), Math.max(0, Math.min(sh - h, y))};
    }
}

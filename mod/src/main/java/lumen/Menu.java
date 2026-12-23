package lumen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

class Menu extends Screen {
    private static final String[] COLUMNS = {"Визуал", "HUD", "Мир", "Настройки"};
    private static final String[][][] ITEMS = {
        {{"Kill Effect", "kill"}},
        {{"Панель FPS", "panel"}, {"Координаты", "xyz"}, {"Эффекты", "potions"}, {"Броня", "armor"}},
        {{"Листья вокруг", "leaves"}},
        {{"Звуки", "sounds"}}
    };
    private static final String[][] TARGETS = {{"Мобы", "mobs"}, {"Игроки", "players"}, {"Животные", "animals"}};
    private static final int[] SWATCHES = {0xFF9B6CFF, 0xFFE5484D, 0xFFF7931E, 0xFFF5D90A,
            0xFF30C85E, 0xFF35C3F3, 0xFF3B6CFF, 0xFFEC5FC4};
    private boolean settings, custom;

    Menu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldPause() { return false; }

    static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        int[] inset = {3, 2, 1};
        for (int i = 0; i < 3; i++) {
            ctx.fill(x + inset[i], y + i, x + w - inset[i], y + i + 1, color);
            ctx.fill(x + inset[i], y + h - 1 - i, x + w - inset[i], y + h - i, color);
        }
        ctx.fill(x, y + 3, x + w, y + h - 3, color);
    }

    private int left(int column) { return width / 2 - 188 + column * 95; }
    private int popupX() { return width / 2 - 100; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int accent = Config.color();
        ctx.drawCenteredTextWithShadow(textRenderer, "L U M E N", width / 2, 12, accent);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            round(ctx, x - 2, 28, 95, 24 + ITEMS[c].length * 19, 0xE0121219);
            ctx.drawCenteredTextWithShadow(textRenderer, COLUMNS[c], x + 45, 35, accent);
            for (int i = 0; i < ITEMS[c].length; i++)
                button(ctx, x, 48 + i * 19, ITEMS[c][i][0], Config.on(ITEMS[c][i][1]), mx, my);
        }
        if (settings) {
            int x = popupX();
            round(ctx, x - 6, 132, 205, 100, 0xF0121219);
            ctx.drawCenteredTextWithShadow(textRenderer, "Kill Effect", width / 2, 138, accent);
            for (int i = 0; i < Config.MODES.length; i++)
                button(ctx, x, 152 + i * 19, Config.MODES[i], Config.mode() == i, mx, my);
            for (int i = 0; i < TARGETS.length; i++)
                button(ctx, x + 102, 152 + i * 19, TARGETS[i][0], Config.on(TARGETS[i][1]), mx, my);
        }
        for (int i = 0; i <= SWATCHES.length; i++)
            round(ctx, 8 + i * 13, 8, 11, 11, i < SWATCHES.length ? SWATCHES[i] : 0xFF33334A);
        ctx.drawTextWithShadow(textRenderer, "+", 11 + SWATCHES.length * 13, 10, 0xFFFFFFFF);
        if (custom) {
            round(ctx, 6, 22, 116, 50, 0xF8121219);
            for (int ch = 0; ch < 3; ch++) {
                int y = 28 + ch * 14, shift = 16 - ch * 8;
                for (int i = 0; i < 100; i++)
                    ctx.fill(14 + i, y, 15 + i, y + 9, (accent & ~(255 << shift)) | (i * 255 / 99) << shift);
                int knob = 14 + ((accent >> shift) & 255) * 99 / 255;
                ctx.fill(knob - 1, y - 2, knob + 2, y + 11, 0xFFFFFFFF);
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer,
                "ЛКМ: вкл/выкл   ПКМ: настройки   Слева вверху: цвет", width / 2, height - 14, 0xFFAAAAAA);
    }

    private void button(DrawContext ctx, int x, int y, String text, boolean on, int mx, int my) {
        boolean hover = inside(mx, my, x, y, 91, 17);
        round(ctx, x, y, 91, 17, on ? Config.color() : hover ? 0xFF2F2F42 : 0xFF1D1D29);
        ctx.drawCenteredTextWithShadow(textRenderer, text, x + 45, y + 5, on ? 0xFFFFFFFF : 0xFF8A8A9E);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (custom && inside(mx, my, 6, 22, 116, 50)) {
            int ch = Math.min(2, Math.max(0, (int) (my - 26) / 14)), shift = 16 - ch * 8;
            int value = (int) Math.max(0, Math.min(255, (mx - 14) * 255 / 99));
            Config.setColor((Config.color() & ~(255 << shift)) | value << shift);
            return true;
        }
        for (int i = 0; i <= SWATCHES.length; i++) {
            if (!inside(mx, my, 8 + i * 13, 8, 11, 11)) continue;
            if (i < SWATCHES.length) Config.setColor(SWATCHES[i]);
            else custom = !custom;
            return true;
        }
        if (settings) {
            int x = popupX();
            for (int i = 0; i < Config.MODES.length; i++)
                if (inside(mx, my, x, 152 + i * 19, 91, 17)) { Config.setMode(i); return true; }
            for (int i = 0; i < TARGETS.length; i++)
                if (inside(mx, my, x + 102, 152 + i * 19, 91, 17)) { Config.toggle(TARGETS[i][1]); return true; }
        }
        for (int c = 0; c < COLUMNS.length; c++) {
            for (int i = 0; i < ITEMS[c].length; i++) {
                if (!inside(mx, my, left(c), 48 + i * 19, 91, 17)) continue;
                if (c == 0 && button == 1) settings = !settings;
                else Config.toggle(ITEMS[c][i][1]);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}

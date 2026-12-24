package lumen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

class Menu extends Screen {
    private static final String[] COLUMNS = {"Визуал", "Эффекты", "Мир", "Настройки"};
    private static final String[][][] ITEMS = {
        {{"Kill Effect", "kill"}, {"Target ESP", "esp"}, {"HUD", "hud"}, {"Gui", "gui"}},
        {{"China Hat", "hat"}, {"Trails", "trails"}, {"Jump Circles", "jumps"}, {"Hit Particles", "hits"}},
        {{"Листья вокруг", "leaves"}},
        {{"Звуки", "sounds"}}
    };
    private static final String[][] HUD = {{"Панель FPS", "panel"}, {"Координаты", "xyz"},
            {"Эффекты", "potions"}, {"Броня", "armor"}};
    private static final String[][] TARGETS = {{"Мобы", "mobs"}, {"Игроки", "players"}, {"Животные", "animals"}};
    private static final int[] SWATCHES = {0xFF9B6CFF, 0xFFE5484D, 0xFFF7931E, 0xFFF5D90A,
            0xFF30C85E, 0xFF35C3F3, 0xFF3B6CFF, 0xFFEC5FC4, 0xFFFFFFFF};
    private int popup;
    private boolean custom;

    Menu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldPause() { return false; }

    static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        double r = Math.min(9, h / 2.0);
        for (int i = 0; i < h; i++) {
            double d = Math.max(0, r - Math.min(i, h - 1 - i) - 0.5);
            int inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
        }
    }

    private static Text ui(String s) {
        return Text.literal(s).styled(st -> st.withFont(net.minecraft.util.Identifier.of("lumen", "ui")));
    }

    private int left(int column) { return width / 2 - 188 + column * 95; }
    private int popupX() { return width / 2 - 100; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int accent = Config.color();
        ctx.drawCenteredTextWithShadow(textRenderer, ui("L U M E N  v12"), width / 2, 12, accent);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            round(ctx, x - 2, 28, 95, 24 + ITEMS[c].length * 19, 0xE0121219);
            ctx.drawCenteredTextWithShadow(textRenderer, ui(COLUMNS[c]), x + 45, 35, accent);
            for (int i = 0; i < ITEMS[c].length; i++)
                button(ctx, x, 48 + i * 19, ITEMS[c][i][0], Config.on(ITEMS[c][i][1]), mx, my);
        }
        if (popup != 0) {
            int x = popupX();
            round(ctx, x - 6, 132, 205, popup == 2 ? 122 : 100, 0xF0121219);
            ctx.drawCenteredTextWithShadow(textRenderer, ui(popup == 1 ? "Kill Effect" : popup == 2 ? "Target ESP" : popup == 3 ? "HUD" : "Gui: картинка"), width / 2, 138, accent);
            if (popup == 3) for (int i = 0; i < HUD.length; i++)
                button(ctx, x + 51, 152 + i * 19, HUD[i][0], Config.on(HUD[i][1]), mx, my);
            if (popup == 2) for (int i = 0; i < Fx.ESP.length; i++)
                button(ctx, x, 152 + i * 19, Fx.ESP[i], Config.espMode() == i, mx, my);
            if (popup == 1) for (int i = 0; i < Config.MODES.length; i++)
                button(ctx, x, 152 + i * 19, Config.MODES[i], Config.mode() == i, mx, my);
            String[][] esp = {{"Мобы", "espMobs"}, {"Игроки", "espPlayers"}, {"Боты", "espBots"}};
            if (popup == 2) for (int i = 0; i < esp.length; i++)
                button(ctx, x + 102, 152 + i * 19, esp[i][0], Config.on(esp[i][1]), mx, my);
            if (popup == 2) for (int i = 0; i < SWATCHES.length; i++)
                round(ctx, x + 34 + i * 14, 213, 12, 12, SWATCHES[i]);
            if (popup == 2) {
                button(ctx, x, 231, "- меньше", false, mx, my);
                ctx.drawCenteredTextWithShadow(textRenderer, ui(Config.num("espSize", 100, 40, 200) + "%"), width / 2, 236, 0xFFFFFFFF);
                button(ctx, x + 102, 231, "+ больше", false, mx, my);
            }
            if (popup == 4) for (int i = 0; i < 10; i++) {
                int bx = x + i % 5 * 39, by = 156 + i / 5 * 24;
                round(ctx, bx, by, 35, 19, Config.num("guiPic", 1, 1, 10) == i + 1 ? accent : 0xFF1D1D29);
                ctx.drawCenteredTextWithShadow(textRenderer, ui(String.valueOf(i + 1)), bx + 17, by + 6,
                        i < 2 ? 0xFFFFFFFF : 0xFF66667A);
            }
            if (popup == 1) for (int i = 0; i < TARGETS.length; i++)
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
        ctx.drawCenteredTextWithShadow(textRenderer, ui(text), x + 45, y + 5, on ? 0xFFFFFFFF : 0xFF8A8A9E);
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
        if (popup == 4) {
            for (int i = 0; i < 10; i++)
                if (inside(mx, my, popupX() + i % 5 * 39, 156 + i / 5 * 24, 35, 19)) { Config.set("guiPic", i + 1); return true; }
        }
        if (popup == 2) {
            int size = Config.num("espSize", 100, 40, 200);
            if (inside(mx, my, popupX(), 231, 91, 17)) { Config.set("espSize", Math.max(40, size - 20)); return true; }
            if (inside(mx, my, popupX() + 102, 231, 91, 17)) { Config.set("espSize", Math.min(200, size + 20)); return true; }
        }
        if (popup == 3) {
            for (int i = 0; i < HUD.length; i++)
                if (inside(mx, my, popupX() + 51, 152 + i * 19, 91, 17)) { Config.toggle(HUD[i][1]); return true; }
        }
        if (popup == 2) {
            for (int i = 0; i < SWATCHES.length; i++)
                if (inside(mx, my, popupX() + 34 + i * 14, 213, 12, 12)) { Config.setEspColor(SWATCHES[i]); return true; }
            for (int i = 0; i < Fx.ESP.length; i++)
                if (inside(mx, my, popupX(), 152 + i * 19, 91, 17)) { Config.setEspMode(i); return true; }
            String[] kinds = {"espMobs", "espPlayers", "espBots"};
            for (int i = 0; i < kinds.length; i++)
                if (inside(mx, my, popupX() + 102, 152 + i * 19, 91, 17)) { Config.toggle(kinds[i]); return true; }
        }
        if (popup == 1) {
            int x = popupX();
            for (int i = 0; i < Config.MODES.length; i++)
                if (inside(mx, my, x, 152 + i * 19, 91, 17)) { Config.setMode(i); return true; }
            for (int i = 0; i < TARGETS.length; i++)
                if (inside(mx, my, x + 102, 152 + i * 19, 91, 17)) { Config.toggle(TARGETS[i][1]); return true; }
        }
        for (int c = 0; c < COLUMNS.length; c++) {
            for (int i = 0; i < ITEMS[c].length; i++) {
                if (!inside(mx, my, left(c), 48 + i * 19, 91, 17)) continue;
                if (c == 0 && button == 1) popup = popup == i + 1 ? 0 : i + 1;
                else Config.toggle(ITEMS[c][i][1]);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}

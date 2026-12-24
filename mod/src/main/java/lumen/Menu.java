package lumen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

class Menu extends Screen {
    private static final String[] COLUMNS = {"Визуал", "Эффекты", "Мир", "Настройки"};
    private static final String[][][] ITEMS = {
        {{"Kill Effect", "kill"}, {"Target ESP", "esp"}, {"HUD", "hud"}, {"Gui", "gui"}},
        {{"China Hat", "hat"}, {"Trails", "trails"}, {"Jump Circles", "jumps"}, {"Hit Particles", "hits"}},
        {{"Листья вокруг", "leaves"}, {"Траектория", "traj"}},
        {{"Звуки", "sounds"}}
    };

    /** Строка настроек: T переключатель, C выбор из списка, S число с -/+, K цвет. */
    private record Row(char type, String label, String key, int def, int min, int max, int step, String[] options) {}
    private static Row t(String label, String key) { return new Row('T', label, key, 0, 0, 0, 0, null); }
    private static Row c(String label, String key, int def, String... o) { return new Row('C', label, key, def, 0, o.length - 1, 1, o); }
    private static Row n(String label, String key, int def, int min, int max, int step) { return new Row('S', label, key, def, min, max, step, null); }
    private static Row k(String key) { return new Row('K', "", key, 0, 0, 0, 0, null); }

    private static Row[] rows(String feature) {
        return switch (feature) {
            case "kill" -> new Row[]{c("Режим", "mode", 1, Config.MODES), t("Мобы", "mobs"), t("Игроки", "players"),
                    t("Животные", "animals"), n("Размер молнии", "killSize", 100, 40, 200, 20), k("killColor")};
            case "esp" -> new Row[]{c("Вид", "espMode", 0, Fx.ESP), t("Мобы", "espMobs"), t("Игроки", "espPlayers"),
                    t("Боты", "espBots"), n("Размер", "espSize", 100, 40, 200, 20), k("espColor")};
            case "hud" -> new Row[]{t("Панель FPS", "panel"), t("Координаты", "xyz"), t("Эффекты", "potions"), t("Броня", "armor")};
            case "gui" -> new Row[]{c("Картинка", "guiPic", 1, "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"),
                    n("Размер", "guiSize", 100, 40, 200, 20)};
            case "hat" -> new Row[]{n("Размер", "hatSize", 100, 50, 200, 10), n("Высота", "hatTall", 100, 30, 300, 20), k("hatColor")};
            case "trails" -> new Row[]{n("Длина", "trailLen", 20, 5, 60, 5), n("Высота", "trailTall", 100, 20, 180, 20), k("trailColor")};
            case "jumps" -> new Row[]{n("Размер", "jumpSize", 100, 40, 300, 20), n("Время", "jumpTime", 18, 8, 60, 4), k("jumpColor")};
            case "hits" -> new Row[]{c("Вид", "hitShape", 0, "Звёзды", "Снежинки", "Сердца", "Точки"),
                    n("Размер", "hitSize", 100, 40, 300, 20), n("Кол-во", "hitCount", 12, 4, 48, 4), k("hitColor")};
            case "traj" -> new Row[]{n("Толщина", "trajWidth", 3, 1, 10, 1), k("trajColor")};
            case "leaves" -> new Row[]{n("Кол-во", "leafCount", 2, 1, 10, 1)};
            default -> new Row[]{n("Громкость", "volume", 100, 20, 200, 20)};
        };
    }
    private static final int[] SWATCHES = {0xFF9B6CFF, 0xFFE5484D, 0xFFF7931E, 0xFFF5D90A,
            0xFF30C85E, 0xFF35C3F3, 0xFF3B6CFF, 0xFFEC5FC4, 0xFFFFFFFF};
    private String popup;
    private String popupTitle;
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
        ctx.drawCenteredTextWithShadow(textRenderer, ui("L U M E N  v14"), width / 2, 12, accent);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            round(ctx, x - 2, 28, 95, 24 + ITEMS[c].length * 19, 0xE0121219);
            ctx.drawCenteredTextWithShadow(textRenderer, ui(COLUMNS[c]), x + 45, 35, accent);
            for (int i = 0; i < ITEMS[c].length; i++)
                button(ctx, x, 48 + i * 19, ITEMS[c][i][0], Config.on(ITEMS[c][i][1]), mx, my);
        }
        if (popup != null) {
            Row[] rows = rows(popup);
            int x = popupX();
            round(ctx, x - 6, 132, 205, 26 + rows.length * 19, 0xF4121219);
            ctx.drawCenteredTextWithShadow(textRenderer, ui(popupTitle), width / 2, 138, accent);
            for (int i = 0; i < rows.length; i++) {
                Row r = rows[i];
                int y = 152 + i * 19;
                if (r.type() == 'T') {
                    wide(ctx, x, y, 193, r.label(), Config.on(r.key()), mx, my);
                } else if (r.type() == 'C') {
                    int v = Config.num(r.key(), r.def(), 0 + base(r), r.max() + base(r)) - base(r);
                    wide(ctx, x, y, 193, r.label() + ":  < " + r.options()[v] + " >", false, mx, my);
                } else if (r.type() == 'S') {
                    wide(ctx, x, y, 30, "-", false, mx, my);
                    ctx.drawCenteredTextWithShadow(textRenderer,
                            ui(r.label() + ": " + Config.num(r.key(), r.def(), r.min(), r.max())), width / 2, y + 5, 0xFFFFFFFF);
                    wide(ctx, x + 163, y, 30, "+", false, mx, my);
                } else {
                    // первый кружок "A" = цвет клиента
                    round(ctx, x + 26, y + 2, 13, 13, Config.color());
                    ctx.drawTextWithShadow(textRenderer, "A", x + 30, y + 5, 0xFF000000);
                    for (int w = 0; w < SWATCHES.length; w++) round(ctx, x + 41 + w * 15, y + 2, 13, 13, SWATCHES[w]);
                }
            }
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

    /** Картинки нумеруются с 1, остальные списки с 0. */
    private static int base(Row r) { return r.key().equals("guiPic") ? 1 : 0; }

    private void wide(DrawContext ctx, int x, int y, int w, String text, boolean on, int mx, int my) {
        boolean hover = inside(mx, my, x, y, w, 17);
        round(ctx, x, y, w, 17, on ? Config.color() : hover ? 0xFF2F2F42 : 0xFF1D1D29);
        ctx.drawCenteredTextWithShadow(textRenderer, ui(text), x + w / 2, y + 5, on ? 0xFFFFFFFF : 0xFFB0B0C4);
    }

    private void button(DrawContext ctx, int x, int y, String text, boolean on, int mx, int my) {
        wide(ctx, x, y, 91, text, on, mx, my);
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
        if (popup != null) {
            Row[] rows = rows(popup);
            int x = popupX();
            for (int i = 0; i < rows.length; i++) {
                Row r = rows[i];
                int y = 152 + i * 19;
                if (!inside(mx, my, x, y, 193, 17)) continue;
                if (r.type() == 'T') Config.toggle(r.key());
                else if (r.type() == 'C') {
                    int b = base(r), v = Config.num(r.key(), r.def(), b, r.max() + b) - b;
                    Config.set(r.key(), Math.floorMod(v + (button == 1 ? -1 : 1), r.max() + 1) + b);
                } else if (r.type() == 'S') {
                    int v = Config.num(r.key(), r.def(), r.min(), r.max());
                    if (mx < x + 30) Config.set(r.key(), Math.max(r.min(), v - r.step()));
                    else if (mx >= x + 163) Config.set(r.key(), Math.min(r.max(), v + r.step()));
                } else {
                    if (inside(mx, my, x + 26, y, 13, 17)) Config.unset(r.key());
                    for (int w = 0; w < SWATCHES.length; w++)
                        if (inside(mx, my, x + 41 + w * 15, y, 13, 17)) Config.set(r.key(), SWATCHES[w] & 0xFFFFFF);
                }
                return true;
            }
            // клик по пустому месту окна не должен проходить насквозь
            if (inside(mx, my, x - 6, 132, 205, 26 + rows.length * 19)) return true;
        }
        for (int c = 0; c < COLUMNS.length; c++) {
            for (int i = 0; i < ITEMS[c].length; i++) {
                if (!inside(mx, my, left(c), 48 + i * 19, 91, 17)) continue;
                if (button == 1) {
                    popup = ITEMS[c][i][1].equals(popup) ? null : ITEMS[c][i][1];
                    popupTitle = ITEMS[c][i][0];
                } else Config.toggle(ITEMS[c][i][1]);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}

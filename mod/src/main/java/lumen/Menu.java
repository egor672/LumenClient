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
    private boolean expanded;

    Menu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            row(ctx, x, 30, COLUMNS[c], 0xFF9B6CFF);
            int y = 48;
            for (String[] item : ITEMS[c]) {
                row(ctx, x, y, item[0], color(item[1]));
                y += 18;
            }
            if (c == 0 && expanded) {
                row(ctx, x, y, "Режим: " + Config.MODES[Config.mode()], 0xF0262636); y += 18;
                row(ctx, x, y, "Мобы", color("mobs")); y += 18;
                row(ctx, x, y, "Игроки", color("players")); y += 18;
                row(ctx, x, y, "Животные", color("animals"));
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer,
                "ЛКМ: вкл/выкл   ПКМ по Kill Effect: настройки", width / 2, height - 20, 0xFFAAAAAA);
    }

    private int left(int column) { return width / 2 - 188 + column * 95; }
    private int color(String key) { return Config.on(key) ? 0xF05B3FA8 : 0xF016161E; }

    private void row(DrawContext ctx, int x, int y, String text, int bg) {
        ctx.fill(x, y, x + 91, y + 17, bg);
        ctx.drawCenteredTextWithShadow(textRenderer, text, x + 45, y + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int c = 0; c < COLUMNS.length; c++) {
            if (mx < left(c) || mx >= left(c) + 91 || my < 48) continue;
            int i = (int) (my - 48) / 18;
            if (i < ITEMS[c].length) {
                if (c == 0 && button == 1) expanded = !expanded;
                else Config.toggle(ITEMS[c][i][1]);
                return true;
            }
            if (c == 0 && expanded) {
                int s = i - ITEMS[c].length;
                if (s == 0) Config.nextMode();
                else if (s == 1) Config.toggle("mobs");
                else if (s == 2) Config.toggle("players");
                else if (s == 3) Config.toggle("animals");
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}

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
        ctx.drawCenteredTextWithShadow(textRenderer, "L U M E N", width / 2, 12, 0xFFB99AFF);
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            int rows = ITEMS[c].length + (c == 0 && expanded ? Config.MODES.length + 3 : 0);
            ctx.fill(x - 2, 28, x + 93, 50 + rows * 18, 0xE0121219);
            ctx.fill(x - 2, 28, x + 93, 30, 0xFF9B6CFF);
            ctx.drawCenteredTextWithShadow(textRenderer, COLUMNS[c], x + 45, 35, 0xFFFFFFFF);
            int y = 48;
            for (String[] item : ITEMS[c]) {
                row(ctx, x, y, item[0], Config.on(item[1]), mx, my);
                y += 18;
            }
            if (c == 0 && expanded) {
                for (int m = 0; m < Config.MODES.length; m++, y += 18)
                    row(ctx, x, y, Config.MODES[m], Config.mode() == m, mx, my);
                for (String[] t : new String[][]{{"Мобы", "mobs"}, {"Игроки", "players"}, {"Животные", "animals"}}) {
                    row(ctx, x, y, t[0], Config.on(t[1]), mx, my);
                    y += 18;
                }
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer,
                "ЛКМ: вкл/выкл   ПКМ по Kill Effect: настройки", width / 2, height - 20, 0xFFAAAAAA);
    }

    private int left(int column) { return width / 2 - 188 + column * 95; }
    private void row(DrawContext ctx, int x, int y, String text, boolean on, int mx, int my) {
        boolean hover = mx >= x && mx < x + 91 && my >= y && my < y + 17;
        ctx.fill(x, y, x + 91, y + 17, hover ? 0xFF2C2C3D : 0xFF1B1B26);
        if (on) ctx.fill(x, y, x + 3, y + 17, 0xFF9B6CFF);
        ctx.drawTextWithShadow(textRenderer, text, x + 9, y + 5, on ? 0xFFFFFFFF : 0xFF77778A);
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
                int n = Config.MODES.length;
                if (s < n) Config.setMode(s);
                else if (s == n) Config.toggle("mobs");
                else if (s == n + 1) Config.toggle("players");
                else if (s == n + 2) Config.toggle("animals");
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }
}

package lumen;

import java.util.*;
import net.minecraft.client.gui.DrawContext;

/** Список включённых функций справа вверху: длинные названия сверху, цвет переливается. */
final class ArrayHud {
    static void render(DrawContext ctx, int right, int top) {
        if (!Config.on("arraylist")) return;
        var names = new ArrayList<String>();
        for (String key : Menu.features())
            if (!key.startsWith("i_") && !key.equals("arraylist") && !key.equals("itembinds") && Config.on(key)) names.add(Menu.title(key));
        names.sort(Comparator.comparingInt((String s) -> Ui.width(s)).reversed());
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate((float) right, (float) top);
        m.scale(0.75f, 0.75f);
        long time = System.currentTimeMillis() % 4000;
        for (int i = 0; i < names.size(); i++) {
            int w = Ui.width(names.get(i)), y = i * 10;
            int color = java.awt.Color.HSBtoRGB(time / 4000f - i * 0.035f, 0.55f, 1f);
            ctx.fill(-w - 8, y, 0, y + 10, 0xA0101016);
            ctx.fill(-2, y, 0, y + 10, color);
            Ui.text(ctx, names.get(i), -w - 5, y + 1, color);
        }
        m.popMatrix();
    }
}

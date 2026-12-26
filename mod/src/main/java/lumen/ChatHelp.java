package lumen;

import java.util.*;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;

/** Подсказки в чате для команд на точку. Tab подставляет первую. */
final class ChatHelp {
    private static final String[][] COMMANDS = {
        {".cfg save ", "имя: сохранить настройки"}, {".cfg load ", "имя: загрузить"},
        {".cfg clear", " сброс, с именем удаляет конфиг"}, {".cfg dir", " открыть папку конфигов"}};

    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ChatScreen)) return;
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                List<String[]> list = matches(field(screen));
                int y = s.height - 18 - list.size() * 14;
                for (String[] line : list) {
                    Ui.round(ctx, 4, y, Ui.width(line[0] + line[1]) + 12, 13, 4, Ui.PANEL);
                    Ui.text(ctx, line[0], 10, y + 2, Config.color());
                    Ui.text(ctx, line[1], 10 + Ui.width(line[0]), y + 2, Ui.DIM);
                    y += 14;
                }
            });
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scan, mods) -> {
                TextFieldWidget field = field(screen);
                List<String[]> list = matches(field);
                if (key != 258 || list.isEmpty()) return true;
                field.setText(list.get(0)[0]);
                return false;
            });
        });
    }

    private static TextFieldWidget field(net.minecraft.client.gui.screen.Screen screen) {
        for (var child : screen.children()) if (child instanceof TextFieldWidget text) return text;
        return null;
    }

    private static List<String[]> matches(TextFieldWidget field) {
        List<String[]> out = new ArrayList<>();
        if (field == null || !field.getText().startsWith(".")) return out;
        String typed = field.getText();
        for (String action : new String[]{".cfg load ", ".cfg clear "}) {
            if (!typed.startsWith(action)) continue;
            for (String name : Config.names())
                if ((action + name).startsWith(typed) && out.size() < 8) out.add(new String[]{action + name, ""});
            return out;
        }
        for (String[] c : COMMANDS) if (c[0].startsWith(typed) || typed.startsWith(c[0])) out.add(c);
        return out;
    }
}

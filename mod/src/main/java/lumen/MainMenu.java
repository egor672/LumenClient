package lumen;

import java.nio.charset.StandardCharsets;
import java.util.*;
import lumen.mixin.SessionAccessor;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Своё главное меню: мир, серверы и смена ника. */
class MainMenu extends Screen {
    private static Session original;
    private boolean accounts;
    private TextFieldWidget field;
    private String error = "";

    MainMenu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    protected void init() {
        if (original == null) original = client.getSession();
        if (!accounts) return;
        field = new TextFieldWidget(textRenderer, width / 2 - 60, height / 2 - 34, 90, 16, Text.literal("Ник"));
        field.setMaxLength(16);
        addDrawableChild(field);
        setInitialFocus(field);
    }

    private static List<String> list() {
        String saved = Config.str("accounts");
        return saved.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(saved.split(",")));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        // картинка заполняет весь экран без искажения
        int w = Math.max(width, height * 1280 / 718 + 1), h = w * 718 / 1280 + 1;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("lumen", "menu.png"),
                (width - w) / 2, (height - h) / 2, 0, 0, w, h, w, h);
        if (accounts) Ui.round(ctx, width / 2 - 70, height / 2 - 58, 140, 66 + list().size() * 18 + 20, 8, 0xF00C0C10);
    }

    private void button(DrawContext ctx, int x, int y, int w, String text, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        Ui.round(ctx, x, y, w, 16, 7, hover ? 0xF02A2A33 : 0xE00E0E12);
        Ui.text(ctx, text, x + (w - Ui.width(text)) / 2, y + 4, hover ? 0xFFFFFFFF : 0xFFC9C9D2);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int cx = width / 2, cy = height / 2;
        if (!accounts) {
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("lumen", "icon.png"), cx - 12, cy - 48, 0, 0, 24, 24, 24, 24);
            Ui.text(ctx, "L U M E N", cx - Ui.width("L U M E N") / 2, cy - 18, 0xFFFFFFFF);
            button(ctx, cx - 50, cy, 100, "Одиночная игра", mx, my);
            button(ctx, cx - 50, cy + 20, 100, "Сетевая игра", mx, my);
            button(ctx, cx - 50, cy + 40, 100, "Сменить аккаунт", mx, my);
        } else {
            Ui.text(ctx, "Ник: " + client.getSession().getUsername(), cx - 60, cy - 50, 0xFFFFFFFF);
            button(ctx, cx + 34, cy - 34, 26, "+", mx, my);
            int y = cy - 10;
            for (String name : list()) {
                button(ctx, cx - 60, y, 100, name, mx, my);
                button(ctx, cx + 44, y, 16, "x", mx, my);
                y += 18;
            }
            button(ctx, cx - 60, y, 58, "Мой ник", mx, my);
            button(ctx, cx + 2, y, 58, "Назад", mx, my);
            if (!error.isEmpty()) Ui.text(ctx, error, cx - Ui.width(error) / 2, y + 30, 0xFFFF6677);
        }
    }

    private static boolean in(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 16;
    }

    private void use(Session session) { ((SessionAccessor) client).lumen$setSession(session); }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int cx = width / 2, cy = height / 2;
        if (!accounts) {
            if (in(mx, my, cx - 50, cy, 100)) client.setScreen(new SelectWorldScreen(this));
            else if (in(mx, my, cx - 50, cy + 20, 100)) client.setScreen(new MultiplayerScreen(this));
            else if (in(mx, my, cx - 50, cy + 40, 100)) { accounts = true; clearAndInit(); }
            return true;
        }
        List<String> names = list();
        if (in(mx, my, cx + 34, cy - 34, 26)) {
            String name = field.getText().trim();
            if (!name.matches("[A-Za-z0-9_]{3,16}")) error = "3-16 букв, цифр или _";
            else if (!names.contains(name) && names.size() < 5) {
                names.add(name);
                Config.setStr("accounts", String.join(",", names));
                field.setText("");
                error = "";
            }
            return true;
        }
        int y = cy - 10;
        for (String name : names) {
            if (in(mx, my, cx - 60, y, 100)) {
                UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
                use(new Session(name, id, "0", Optional.empty(), Optional.empty(), Session.AccountType.LEGACY));
                return true;
            }
            if (in(mx, my, cx + 44, y, 16)) {
                names.remove(name);
                Config.setStr("accounts", String.join(",", names));
                return true;
            }
            y += 18;
        }
        if (in(mx, my, cx - 60, y, 58)) use(original);
        else if (in(mx, my, cx + 2, y, 58)) { accounts = false; error = ""; clearAndInit(); }
        else return super.mouseClicked(mx, my, b);
        return true;
    }
}

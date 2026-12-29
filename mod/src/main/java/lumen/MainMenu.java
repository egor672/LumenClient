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
    private String picked = "";

    MainMenu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    protected void init() {
        if (original == null) original = client.getSession();
        if (!accounts) return;
        field = new TextFieldWidget(textRenderer, width / 2 - 24, height / 2 - 40, 118, 16, Text.literal("Ник"));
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
        int w = Math.max(width, height * 16 / 9 + 1), h = w * 9 / 16 + 1;
        int choice = Config.num("menuBg", 1, 0, 6);
        Identifier image = choice > 0 && Background.frame(choice) ? Background.ID : Identifier.of("lumen", "menu.png");
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, image, (width - w) / 2, (height - h) / 2, 0, 0, w, h, w, h);
        if (accounts) {
            // слева список аккаунтов, справа ввод и кнопки
            Ui.round(ctx, width / 2 - 132, height / 2 - 62, 96, 134, 8, 0xF00C0C10);
            Ui.round(ctx, width / 2 - 30, height / 2 - 62, 130, 134, 8, 0xF00C0C10);
        }
    }

    private static Text pretty(String s) {
        return Text.literal(s).styled(st -> st.withFont(Identifier.of("lumen", "menu")));
    }
    private int width(String s) { return textRenderer.getWidth(pretty(s)); }
    private void text(DrawContext ctx, String s, int x, int y, int color) {
        ctx.drawText(textRenderer, pretty(s), x, y, color, true);
    }

    private void button(DrawContext ctx, int x, int y, int w, String text, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        Ui.round(ctx, x, y, w, 16, 7, hover ? 0xF02A2A33 : 0xE00E0E12);
        text(ctx, text, x + (w - width(text)) / 2, y + 4, hover ? 0xFFFFFFFF : 0xFFC9C9D2);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        // выбор заставки: фото и шесть видео
        for (int i = 0; i <= 6; i++)
            button(ctx, 6 + i * 20, 6, 17, i == 0 ? "Ф" : String.valueOf(i), mx, my);
        Ui.round(ctx, 6 + Config.num("menuBg", 1, 0, 6) * 20 + 3, 23, 11, 2, 1, 0xFFFFFFFF);
        int cx = width / 2, cy = height / 2;
        if (!accounts) {
            // тёмная подложка, чтобы L и кнопки читались на светлом фоне
            Ui.round(ctx, cx - 60, cy - 56, 120, 120, 12, 0x99000008);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("lumen", "icon.png"), cx - 12, cy - 48, 0, 0, 24, 24, 24, 24);
            text(ctx, "L U M E N", cx - width("L U M E N") / 2, cy - 18, 0xFFFFFFFF);
            button(ctx, cx - 50, cy, 100, "Одиночная игра", mx, my);
            button(ctx, cx - 50, cy + 20, 100, "Сетевая игра", mx, my);
            button(ctx, cx - 50, cy + 40, 100, "Сменить аккаунт", mx, my);
        } else {
            text(ctx, "Аккаунты", cx - 124, cy - 56, 0xFFFFFFFF);
            int y = cy - 42;
            for (String name : list()) {
                if (name.equals(picked)) Ui.round(ctx, cx - 129, y - 1, 90, 18, 8, Config.color());
                button(ctx, cx - 128, y, 88, name, mx, my);
                y += 20;
            }
            text(ctx, "Сейчас: " + client.getSession().getUsername(), cx - 24, cy - 56, 0xFFFFFFFF);
            button(ctx, cx - 24, cy - 20, 118, "Добавить аккаунт", mx, my);
            button(ctx, cx - 24, cy, 118, "Войти в выбранный", mx, my);
            button(ctx, cx - 24, cy + 18, 118, "Удалить", mx, my);
            button(ctx, cx - 24, cy + 36, 57, "Мой ник", mx, my);
            button(ctx, cx + 37, cy + 36, 57, "Назад", mx, my);
            if (!error.isEmpty()) text(ctx, error, cx - 24, cy + 58, 0xFFFF6677);
        }
    }

    private static boolean in(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 16;
    }

    private void use(Session session) { ((SessionAccessor) client).lumen$setSession(session); }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int cx = width / 2, cy = height / 2;
        for (int i = 0; i <= 6; i++)
            if (in(mx, my, 6 + i * 20, 6, 17)) { Config.set("menuBg", i); return true; }
        if (!accounts) {
            if (in(mx, my, cx - 50, cy, 100)) client.setScreen(new SelectWorldScreen(this));
            else if (in(mx, my, cx - 50, cy + 20, 100)) client.setScreen(new MultiplayerScreen(this));
            else if (in(mx, my, cx - 50, cy + 40, 100)) { accounts = true; clearAndInit(); }
            return true;
        }
        List<String> names = list();
        int y = cy - 42;
        for (String name : names) {
            if (in(mx, my, cx - 128, y, 88)) { picked = name; error = ""; return true; }
            y += 20;
        }
        if (in(mx, my, cx - 24, cy - 20, 118)) {
            String name = field.getText().trim();
            if (!name.matches("[A-Za-z0-9_]{3,16}")) error = "3-16 букв, цифр или _";
            else if (names.size() >= 5) error = "Максимум 5 аккаунтов";
            else {
                if (!names.contains(name)) names.add(name);
                Config.setStr("accounts", String.join(",", names));
                picked = name;
                field.setText("");
                error = "";
            }
        } else if (in(mx, my, cx - 24, cy, 118)) {
            if (!names.contains(picked)) error = "Сначала выбери слева";
            else {
                UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + picked).getBytes(StandardCharsets.UTF_8));
                use(new Session(picked, id, "0", Optional.empty(), Optional.empty(), Session.AccountType.LEGACY));
                error = "";
            }
        } else if (in(mx, my, cx - 24, cy + 18, 118)) {
            names.remove(picked);
            Config.setStr("accounts", String.join(",", names));
        } else if (in(mx, my, cx - 24, cy + 36, 57)) use(original);
        else if (in(mx, my, cx + 37, cy + 36, 57)) { accounts = false; error = ""; clearAndInit(); }
        else return super.mouseClicked(mx, my, b);
        return true;
    }
}

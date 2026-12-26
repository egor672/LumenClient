package lumen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

class Menu extends Screen {
    private static final String[] COLUMNS = {"Combat", "Visual", "Player", "Render", "Movement", "Items", "Extra"};
    private static final String[][][] ITEMS = {
        {{"Kill Effect", "kill"}, {"Target ESP", "esp"}, {"Hit Particles", "hits"}, {"Totem Effect", "totem"}, {"777", "777"}, {"Hit Sound", "hitsound"}, {"Firework", "firework"}},
        {{"Santa Hat", "hat"}, {"Cosmetics", "cosm"}, {"Block Overlay", "block"}, {"Name Tags", "info"}, {"Array List", "arraylist"}, {"Crosshair", "cross"}},
        {{"Shulker Viewer", "shulker"}, {"Saturation", "sat"}, {"Trajectory", "traj"}, {"Keystrokes", "keys"}, {"Clock", "clock"}},
        {{"Castom", "castom"}, {"HUD", "hud"}, {"Dark Hotbar", "darkhud"}, {"Dark Tab", "darktab"}, {"Gui", "gui"}, {"Custom World", "world"}, {"Atmosphere", "atmo"}, {"Removals", "removals"}, {"Sounds", "sounds"}},
        {{"Trails", "trails"}, {"Jump Circles", "jumps"}, {"Sprint", "sprint"}, {"Inventory Walk", "invwalk"}},
        {{"Дезка", "i_dez"}, {"Пласт", "i_plast"}, {"Божка", "i_bozhka"}, {"Трапка", "i_trap"}, {"Святая вода", "i_holy"}, {"Радиация", "i_rad"}, {"Явная пыль", "i_dust"}, {"Смерч", "i_fire"}, {"Заморозка", "i_ice"}, {"Хлопушка", "i_pop"}},
        {{"Cooldowns", "cooldowns"}, {"Item Count", "count"}, {"Armor Alert", "alert"}, {"Session Info", "session"}, {"Binds List", "bindlist"}, {"Notifications", "notify"}, {"Damage Numbers", "damage"}, {"Hit Marker", "marker"}, {"Zoom (C)", "zoom"}, {"Rainbow", "rainbow"}}
    };
    private static final java.util.Map<String, String> HELP = java.util.Map.ofEntries(
            java.util.Map.entry("info", "Ник, HP и вещи того, на кого смотришь"),
            java.util.Map.entry("castom", "Новый год: снег на земле, снегопад, гирлянды"),
            java.util.Map.entry("777", "Панель о том, кого ты ударил"),
            java.util.Map.entry("hitsound", "Звон при ударе"),
            java.util.Map.entry("cross", "Свой прицел"),
            java.util.Map.entry("keys", "Нажатые клавиши и клики в секунду"),
            java.util.Map.entry("clock", "Время и сторона света"),
            java.util.Map.entry("bright", "Ночью и в пещерах светло"),
            java.util.Map.entry("darkhud", "Тёмный хотбар"),
            java.util.Map.entry("darktab", "Тёмный список игроков на Tab"),
            java.util.Map.entry("i_dez", "Дезка из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_plast", "Пласт из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_bozhka", "Божка из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_trap", "Трапка из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_holy", "Святая вода из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_rad", "Радиация из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_dust", "Явная пыль из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_fire", "Смерч из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_ice", "Заморозка из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("i_pop", "Хлопушка из хотбара: нажми и выбери клавишу"),
            java.util.Map.entry("sprint", "Идёшь и сразу бежишь"),
            java.util.Map.entry("invwalk", "Ходить с открытым меню (с инвентарём только в одиночной)"),
            java.util.Map.entry("cooldowns", "Перезарядка перок, гэпплов и другого"),
            java.util.Map.entry("count", "Сколько гэпплов, перок и тотемов"),
            java.util.Map.entry("alert", "Предупреждает, что броня ломается"),
            java.util.Map.entry("session", "Время в игре, скорость, биом"),
            java.util.Map.entry("bindlist", "Список твоих биндов"),
            java.util.Map.entry("notify", "Плашка при включении функций"),
            java.util.Map.entry("damage", "Сколько HP ты снял"),
            java.util.Map.entry("marker", "Крестик при ударе и серия убийств"),
            java.util.Map.entry("zoom", "Приближение, пока зажата C"),
            java.util.Map.entry("rainbow", "Цвет клиента переливается"),
            java.util.Map.entry("firework", "Салют после убийства"),
            java.util.Map.entry("removals", "Убирает тряску, огонь на экране, тьму и тошноту"),
            java.util.Map.entry("arraylist", "Список включённых функций справа вверху"),
            java.util.Map.entry("kill", "Эффект после убийства: кровь, шахед, молния, душа"),
            java.util.Map.entry("esp", "Значок на том, кого ты бьёшь"),
            java.util.Map.entry("hits", "Частицы при ударе"),
            java.util.Map.entry("totem", "Эффект, когда срабатывает твой тотем"),
            java.util.Map.entry("hat", "Новогодний колпак (видно от 3-го лица, F5)"),
            java.util.Map.entry("cosm", "Крылья или нимб (F5)"),
            java.util.Map.entry("block", "Подсветка блока, на который смотришь"),
            java.util.Map.entry("shulker", "Показывает все вещи в шалкере при наведении"),
            java.util.Map.entry("sat", "Полоска насыщения над едой"),
            java.util.Map.entry("traj", "Куда прилетит бросок (только одиночный мир)"),
            java.util.Map.entry("hud", "FPS, координаты, эффекты, броня"),
            java.util.Map.entry("gui", "Картинка в левом нижнем углу"),
            java.util.Map.entry("world", "Своё время суток (видишь только ты)"),
            java.util.Map.entry("atmo", "Снег, светлячки и другие частицы вокруг"),
            java.util.Map.entry("leaves", "Лепестки вокруг тебя"),
            java.util.Map.entry("sounds", "Звуки эффектов"),
            java.util.Map.entry("trails", "Светящийся след за тобой"),
            java.util.Map.entry("jumps", "Круг на земле при прыжке"));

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
            case "info" -> new Row[]{t("Игроки", "infoPlayers"), t("Животные", "infoAnimals"), t("Мобы", "infoMobs"),
                    n("Размер", "infoSize", 100, 60, 200, 20)};
            case "castom" -> new Row[]{n("Снегопад", "snowFall", 4, 1, 10, 1), n("Радиус снега", "snowRadius", 48, 16, 96, 16), t("Ёлка и подарки", "tree")};
            case "777", "hitsound", "keys", "clock" -> new Row[0];
            case "cross" -> new Row[]{c("Вид", "crossType", 0, "Точка", "Крест", "Круг"), k("crossColor")};
            case "arraylist", "cooldowns", "count", "session", "bindlist", "notify", "damage", "marker", "zoom", "rainbow", "firework", "sprint", "invwalk", "darkhud", "darktab", "bright" -> new Row[0];
            case "totem" -> new Row[]{k("totemColor")};
            case "cosm" -> new Row[]{new Row('G', "", "", 0, 0, 0, 0, new String[]{"Крылья:c_wings", "Нимб:c_halo",
                    "Рога:c_horns", "Ушки:c_ears", "Аура:c_aura", "Хвост:c_tail"}),
                    n("Размер", "cosmSize", 100, 50, 200, 10), k("cosmColor")};
            case "block" -> new Row[]{n("Толщина", "blockWidth", 3, 1, 10, 1), n("Заливка", "blockFill", 20, 0, 80, 10), k("blockColor")};
            case "shulker", "sat" -> new Row[0];
            case "world" -> new Row[]{c("Время", "worldTime", 1, "День", "Закат", "Ночь", "Рассвет")};
            case "atmo" -> new Row[]{c("Вид", "atmoShape", 1, "Звёзды", "Снежинки", "Сердца", "Точки"), n("Кол-во", "atmoNum", 60, 10, 250, 10),
                    n("Радиус", "atmoRadius", 20, 5, 250, 5), n("Размер", "atmoSize", 100, 40, 250, 10), k("atmoColor")};
            case "removals" -> new Row[]{t("Тряска", "rm_shake"), t("Огонь на экране", "rm_fire"), t("Пульс тьмы", "rm_dark"), t("Тошнота", "rm_nausea"), t("Трава и цветы", "rm_grass"), t("Слепота (одиночная)", "rm_blind")};
            case "alert" -> new Row[]{n("Кричать при %", "alertAt", 20, 5, 60, 5)};
            case "leaves" -> new Row[]{n("Кол-во", "leafCount", 2, 1, 10, 1)};
            default -> new Row[]{n("Громкость", "volume", 100, 20, 200, 20)};
        };
    }
    private static final String[] THEMES = {"Лаванда", "Фиолетовая", "Океан", "Изумруд", "Закат", "Рубин", "Золото", "Лёд", "Монохром"};
    private static final int[] SWATCHES = {0xFF8C7BB0, 0xFF9B6CFF, 0xFF3B7BEF, 0xFF2FBF71, 0xFFF2813D,
            0xFFD9364C, 0xFFE9B732, 0xFF8FD8F5, 0xFFEDEDF2};
    private String popup, popupTitle;
    private boolean custom;
    private String binding;
    private final long opened = System.currentTimeMillis();

    static String title(String key) {
        for (var column : ITEMS) for (var item : column) if (item[1].equals(key)) return item[0];
        return null;
    }

    static java.util.List<String> features() {
        var all = new java.util.ArrayList<String>();
        for (var column : ITEMS) for (var item : column) all.add(item[1]);
        return all;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (binding == null) return super.keyPressed(key, scan, mods);
        boolean remove = key == 256 || key == 261;
        Config.set("bind_" + binding, remove ? -1 : key);
        // Esc только убирает бинд и не закрывает меню
        binding = null;
        return true;
    }

    Menu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldPause() { return false; }

    // меню рисуется в своём масштабе, чтобы влезть на любой экран
    private float zoom() { return Math.min(1f, Math.min(width / 880f, height / 270f)); }
    private int vw() { return (int) (width / zoom()); }
    private int vh() { return (int) (height / zoom()); }
    private int left(int column) { return vw() / 2 - 336 + column * 96; }
    private int themeX() { return vw() / 2 - 432; }
    private int popX() { return vw() / 2 - 100; }
    private int popY() { return Math.max(20, vh() / 2 - 90); }
    private static int rowHeight(Row r) { return r.type() == 'G' ? (r.options().length + 2) / 3 * 19 : 19; }
    private static int popHeight(Row[] rows) {
        int h = 30;
        for (Row r : rows) h += rowHeight(r);
        return h;
    }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private static int base(Row r) { return r.key().equals("guiPic") ? 1 : 0; }

    private void item(DrawContext ctx, int x, int y, int w, String text, boolean on, double mx, double my) {
        int bg = on ? Config.color() : inside(mx, my, x, y, w, 17) ? Ui.HOVER : Ui.ITEM;
        Ui.round(ctx, x, y, w, 17, 4, bg);
        Ui.text(ctx, text, x + 6, y + 4, on ? Ui.on(bg) : 0xFFD6D6E0);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        double mx = mouseX / zoom(), my = mouseY / zoom();
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.scale(zoom(), zoom());
        // меню мягко выезжает снизу при открытии
        double left = 1 - Math.min(1, (System.currentTimeMillis() - opened) / 180.0);
        m.translate(0f, (float) (left * left * 40));
        String tip = "Lumen v35   |   колёсико мыши по функции = бинд";
        int tx = themeX();
        Ui.round(ctx, tx, 40, 92, 26 + (THEMES.length + 1) * 18, 6, Ui.PANEL);
        Ui.text(ctx, "Темы", tx + 8, 46, 0xFFFFFFFF);
        for (int i = 0; i <= THEMES.length; i++) {
            int y = 60 + i * 18;
            boolean own = i == THEMES.length;
            item(ctx, tx + 4, y, 84, own ? "   Своя" : "   " + THEMES[i], false, mx, my);
            Ui.round(ctx, tx + 9, y + 5, 7, 7, 3, own ? Config.color() : SWATCHES[i]);
        }
        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left(c);
            Ui.round(ctx, x, 40, 92, 26 + (THEMES.length + 1) * 18, 6, Ui.PANEL);
            Ui.text(ctx, COLUMNS[c], x + 8, 46, 0xFFFFFFFF);
            for (int i = 0; i < ITEMS[c].length; i++) {
                int y = 60 + i * 18;
                boolean on = Config.on(ITEMS[c][i][1]);
                item(ctx, x + 4, y, 84, ITEMS[c][i][0], on, mx, my);
                String mark = ITEMS[c][i][1].equals(binding) ? "..." : Hooks.keyName(ITEMS[c][i][1]);
                Ui.text(ctx, mark.isEmpty() ? ">" : mark, x + 85 - Ui.width(mark.isEmpty() ? ">" : mark), y + 4, on ? Ui.on(Config.color()) : Ui.DIM);
                if (popup == null && inside(mx, my, x + 4, y, 84, 17)) tip = HELP.get(ITEMS[c][i][1]);
            }
        }
        Ui.text(ctx, tip, vw() / 2 - Ui.width(tip) / 2, 24, 0xFFFFFFFF);
        if (custom) {
            Ui.round(ctx, tx, 232, 114, 50, 6, Ui.PANEL);
            int accent = Config.color();
            for (int ch = 0; ch < 3; ch++) {
                int y = 238 + ch * 14, shift = 16 - ch * 8;
                for (int i = 0; i < 100; i++)
                    ctx.fill(tx + 7 + i, y, tx + 8 + i, y + 8, (accent & ~(255 << shift)) | (i * 255 / 99) << shift);
                int knob = tx + 7 + ((accent >> shift) & 255) * 99 / 255;
                Ui.round(ctx, knob - 2, y - 1, 5, 10, 2, 0xFFFFFFFF);
            }
        }
        ArrayHud.render(ctx, vw() - 2, 2);
        if (popup != null) popup(ctx, mx, my);
        m.popMatrix();
    }

    private void popup(DrawContext ctx, double mx, double my) {
        Row[] rows = rows(popup);
        int x = popX(), y = popY();
        Ui.round(ctx, x - 6, y, 212, popHeight(rows), 8, 0xFC141419);
        Ui.text(ctx, popupTitle, x, y + 7, 0xFFFFFFFF);
        Ui.text(ctx, "x", x + 192, y + 7, Ui.DIM);
        if (rows.length == 0) Ui.text(ctx, "Настроек нет", x, y + 19, Ui.DIM);
        y += 22;
        for (Row r : rows) {
            if (r.type() == 'T') item(ctx, x, y, 200, r.label(), Config.on(r.key()), mx, my);
            else if (r.type() == 'G') {
                for (int i = 0; i < r.options().length; i++) {
                    String[] o = r.options()[i].split(":");
                    item(ctx, x + i % 3 * 68, y + i / 3 * 19, 64, o[0], Config.on(o[1]), mx, my);
                }
            } else if (r.type() == 'C') {
                int v = Config.num(r.key(), r.def(), base(r), r.max() + base(r)) - base(r);
                item(ctx, x, y, 200, r.label() + ":   < " + r.options()[v] + " >", false, mx, my);
            } else if (r.type() == 'S') {
                item(ctx, x, y, 200, "–        " + r.label() + ": " + Config.num(r.key(), r.def(), r.min(), r.max()), false, mx, my);
                Ui.text(ctx, "+", x + 188, y + 4, 0xFFFFFFFF);
            } else {
                Ui.round(ctx, x + 2, y + 2, 13, 13, 6, Config.color());
                Ui.text(ctx, "A", x + 6, y + 4, Ui.on(Config.color()));
                for (int w = 0; w < SWATCHES.length; w++) Ui.round(ctx, x + 22 + w * 18, y + 2, 13, 13, 6, SWATCHES[w]);
            }
            y += rowHeight(r);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double mx = mouseX / zoom(), my = mouseY / zoom();
        if (binding != null) {
            Config.set("bind_" + binding, 1000 + button);
            binding = null;
            return true;
        }
        if (popup != null) {
            Row[] rows = rows(popup);
            int x = popX(), y = popY();
            if (!inside(mx, my, x - 6, y, 212, popHeight(rows)) || inside(mx, my, x + 186, y, 20, 20)) {
                popup = null;
                return true;
            }
            y += 22;
            for (Row r : rows) {
                if (my >= y && my < y + rowHeight(r) && mx >= x && mx < x + 200) click(r, mx - x, my - y, button);
                y += rowHeight(r);
            }
            return true;
        }
        int tx = themeX();
        if (custom && inside(mx, my, tx, 232, 114, 50)) {
            int ch = Math.min(2, Math.max(0, (int) (my - 236) / 14)), shift = 16 - ch * 8;
            int value = (int) Math.max(0, Math.min(255, (mx - tx - 7) * 255 / 99));
            Config.setColor((Config.color() & ~(255 << shift)) | value << shift);
            return true;
        }
        for (int i = 0; i <= THEMES.length; i++) {
            if (!inside(mx, my, tx + 4, 60 + i * 18, 84, 17)) continue;
            if (i == THEMES.length) custom = !custom;
            else Config.setColor(SWATCHES[i]);
            return true;
        }
        for (int c = 0; c < COLUMNS.length; c++) {
            for (int i = 0; i < ITEMS[c].length; i++) {
                if (!inside(mx, my, left(c) + 4, 60 + i * 18, 84, 17)) continue;
                if (button == 2 || ITEMS[c][i][1].startsWith("i_")) {
                    binding = ITEMS[c][i][1];
                    return true;
                }
                if (button == 1 || mx >= left(c) + 76) {
                    popup = ITEMS[c][i][1];
                    popupTitle = ITEMS[c][i][0];
                } else Config.toggle(ITEMS[c][i][1]);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void click(Row r, double x, double y, int button) {
        if (r.type() == 'T') Config.toggle(r.key());
        else if (r.type() == 'G') {
            int i = (int) y / 19 * 3 + Math.min(2, (int) x / 68);
            if (i < r.options().length) Config.toggle(r.options()[i].split(":")[1]);
        } else if (r.type() == 'C') {
            int b = base(r), v = Config.num(r.key(), r.def(), b, r.max() + b) - b;
            Config.set(r.key(), Math.floorMod(v + (button == 1 ? -1 : 1), r.max() + 1) + b);
        } else if (r.type() == 'S') {
            int v = Config.num(r.key(), r.def(), r.min(), r.max());
            if (x < 100) Config.set(r.key(), Math.max(r.min(), v - r.step()));
            else Config.set(r.key(), Math.min(r.max(), v + r.step()));
        } else {
            if (x < 18) Config.unset(r.key());
            for (int w = 0; w < SWATCHES.length; w++)
                if (x >= 22 + w * 18 && x < 35 + w * 18) Config.set(r.key(), SWATCHES[w] & 0xFFFFFF);
        }
    }
}

package lumen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

class Menu extends Screen {
    private static final String[] COLUMNS = {"Combat", "Visual", "Player", "Render", "Movement", "Items", "Extra"};
    private static final String[][][] ITEMS = {
        {{"Kill Effect", "kill"}, {"Target ESP", "esp"}, {"Hit Particles", "hits"}, {"Totem Effect", "totem"}, {"777", "777"}, {"Hit Sound", "hitsound"}, {"Firework", "firework"}},
        {{"Santa Hat", "hat"}, {"Cosmetics", "cosm"}, {"Block Overlay", "block"}, {"Name Tags", "info"}, {"Array List", "arraylist"}, {"Crosshair", "cross"}},
        {{"Shulker Viewer", "shulker"}, {"Saturation", "sat"}, {"Trajectory", "traj"}, {"Keystrokes", "keys"}, {"Clock", "clock"}},
        {{"Castom", "castom"}, {"HUD", "hud"}, {"Dark Hotbar", "darkhud"}, {"Dark Tab", "darktab"}, {"Gui", "gui"}, {"Custom World", "world"}, {"Atmosphere", "atmo"}, {"Removals", "removals"}, {"Sounds", "sounds"}},
        {{"Trails", "trails"}, {"Jump Circles", "jumps"}, {"Sprint", "sprint"}, {"Inventory Walk", "invwalk"}},
        {{"Дезка", "i_dez"}, {"Пласт", "i_plast"}, {"Божка", "i_bozhka"}, {"Трапка", "i_trap"}, {"Святая вода", "i_holy"}, {"Радиация", "i_rad"}, {"Явная пыль", "i_dust"}, {"Смерч", "i_fire"}, {"Заморозка", "i_ice"}, {"Хлопушка", "i_pop"}, {"Зелье ассасина", "i_ass"}, {"Снотворное", "i_sleep"}, {"Паладин", "i_pal"}, {"Item Binds", "itembinds"}},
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
            java.util.Map.entry("itembinds", "Клавиши на предметы из хотбара"),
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
            case "itembinds" -> java.util.Arrays.stream(ITEM_KEYS).map(key -> new Row('B', title(key), key, 0, 0, 0, 0, null)).toArray(Row[]::new);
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

    private static final String[] TABS = {"Combat", "Movement", "Render", "Player", "Util", "Configs", "Themes"};
    private static final String[][] CARDS = {
        {"kill", "esp", "hits", "totem", "777", "hitsound", "firework", "damage", "marker"},
        {"trails", "jumps", "sprint", "invwalk"},
        {"bright", "castom", "hat", "cosm", "block", "info", "arraylist", "cross", "world", "atmo", "removals", "traj", "zoom"},
        {"itembinds", "shulker", "sat", "cooldowns", "count", "alert"},
        {"hud", "keys", "clock", "darkhud", "darktab", "gui", "sounds", "session", "bindlist", "notify", "rainbow"}};
    private static final String[] ITEM_KEYS = {"i_dez", "i_plast", "i_bozhka", "i_trap", "i_holy", "i_rad", "i_dust",
            "i_fire", "i_ice", "i_pop", "i_ass", "i_sleep", "i_pal"};
    private static final int[][] THEMES = {{0x5433FF, 0x00D4FF}, {0xFC00FF, 0x00DBDE}, {0xC8A2C8, 0xB93B8F}, {0x0ABFBC, 0xFC354C},
            {0x0099F7, 0xF11712}, {0xE0115F, 0x9B111E}, {0x8E43ED, 0xF0B86B}, {0xB57EDC, 0x7F50C0}, {0xFF4500, 0xFFA500},
            {0x44D7A8, 0x006442}, {0xFF6347, 0xFF69B4}, {0x8FD8F5, 0x3B6CFF}};
    private static final String[] THEME_NAMES = {"Фиолет-голубой", "Конфетный", "Сиреневый", "Мятно-малиновый", "Супермен",
            "Рубиновый", "Аметист", "Лавандовый", "Закат", "Эвкалипт", "Коралл-роза", "Лёд"};
    private static final int[] SWATCHES = {0xFF5433FF, 0xFF9B6CFF, 0xFF3B7BEF, 0xFF2FBF71, 0xFFF2813D,
            0xFFD9364C, 0xFFE9B732, 0xFF8FD8F5, 0xFFEDEDF2};
    private static int tab, scroll;
    private String popup, search = "";

    Menu() { super(Text.literal("Lumen")); }

    @Override public boolean shouldPause() { return false; }

    private float zoom() { return Math.min(width / 690f, height / 270f); }
    private int wx() { return (int) (width / zoom()) / 2 - 200; }
    private int wy() { return (int) (height / zoom()) / 2 - 125; }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
    private static int base(Row r) { return r.key().equals("guiPic") ? 1 : 0; }
    private static int rowHeight(Row r) { return r.type() == 'G' ? (r.options().length + 1) / 2 * 17 : r.type() == 'K' ? 34 : r.type() == 'B' ? 15 : 19; }

    private List<String> cards() {
        var out = new ArrayList<String>();
        if (search.isEmpty()) return tab < CARDS.length ? List.of(CARDS[tab]) : out;
        String q = search.toLowerCase(Locale.ROOT);
        for (String[] group : CARDS)
            for (String key : group) if (title(key).toLowerCase(Locale.ROOT).contains(q)) out.add(key);
        return out;
    }

    private void box(DrawContext ctx, int x, int y, int w, int h, String text, boolean on) {
        if (on) Ui.gradient(ctx, x, y, w, h, 5, Config.color(), Config.color2());
        else Ui.round(ctx, x, y, w, h, 5, Ui.ITEM);
        Ui.text(ctx, text, x + 5, y + (h - 9) / 2, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.scale(zoom(), zoom());
        double left = 1 - Math.min(1, (System.currentTimeMillis() - opened) / 180.0);
        m.translate(0f, (float) (left * left * 40));
        int x = wx(), y = wy();
        Ui.round(ctx, x, y, 400, 250, 10, 0xF50E0E10);
        ctx.fill(x + 92, y + 6, x + 93, y + 244, 0xFF1E1E24);
        ctx.drawTexture(net.minecraft.client.gl.RenderPipelines.GUI_TEXTURED, net.minecraft.util.Identifier.of("lumen", "icon.png"),
                x + 8, y + 9, 0, 0, 18, 18, 18, 18);
        Ui.text(ctx, "LumenClient", x + 29, y + 9, 0xFFFFFFFF);
        Ui.text(ctx, "v2", x + 29, y + 20, Config.color());
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 38 + i * 24 + (i >= 5 ? 8 : 0);
            if (i == tab) Ui.gradient(ctx, x + 6, ty, 80, 20, 6, Config.color(), Config.color2());
            Ui.text(ctx, TABS[i], x + 14, ty + 6, i == tab ? 0xFFFFFFFF : Ui.DIM);
        }
        Ui.text(ctx, "Выйти", x + 14, y + 232, Ui.DIM);
        Ui.round(ctx, x + 100, y + 8, 292, 18, 6, Ui.ITEM);
        Ui.text(ctx, search.isEmpty() ? "Поиск..." : search, x + 108, y + 13, search.isEmpty() ? Ui.DIM : 0xFFFFFFFF);
        if (tab == 5 && search.isEmpty()) configs(ctx, x, y);
        else if (tab == 6 && search.isEmpty()) {
            for (int i = 0; i < THEMES.length; i++) {
                int cx = x + 100 + i % 3 * 98, cy = y + 34 + i / 3 * 46;
                Ui.gradient(ctx, cx, cy, 94, 42, 7, 0xFF000000 | THEMES[i][0], 0xFF000000 | THEMES[i][1]);
                Ui.text(ctx, THEME_NAMES[i], cx + 6, cy + 6, 0xFFFFFFFF);
            }
            Ui.text(ctx, "Свой цвет:", x + 100, y + 224, Ui.DIM);
            for (int i = 0; i < SWATCHES.length; i++) Ui.round(ctx, x + 160 + i * 17, y + 221, 13, 13, 6, SWATCHES[i]);
        } else {
            var list = cards();
            for (int i = scroll * 2; i < list.size() && i < scroll * 2 + 12; i++) {
                String key = list.get(i);
                int n = i - scroll * 2, cx = x + 100 + n % 2 * 148, cy = y + 34 + n / 2 * 35;
                boolean on = !key.equals("itembinds") && Config.on(key);
                if (on) Ui.gradient(ctx, cx, cy, 144, 31, 7, Config.color(), Config.color2());
                else Ui.round(ctx, cx, cy, 144, 31, 7, Ui.ITEM);
                String bind = key.equals(binding) ? "[...]" : Hooks.keyName(key).isEmpty() ? "" : "[" + Hooks.keyName(key) + "]";
                Ui.text(ctx, title(key) + " " + bind, cx + 6, cy + 4, 0xFFFFFFFF);
                Ui.text(ctx, "•••", cx + 127, cy + 3, 0xFFFFFFFF);
                String help = HELP.getOrDefault(key, "");
                m.pushMatrix();
                m.translate(cx + 6f, cy + 18f);
                m.scale(0.85f, 0.85f);
                while (help.length() > 3 && Ui.width(help) > 158) help = help.substring(0, help.length() - 1);
                Ui.text(ctx, help, 0, 0, on ? 0xFFE8E8F0 : Ui.DIM);
                m.popMatrix();
            }
            if (list.size() > 12) Ui.text(ctx, "Колесо мыши: ещё", x + 200, y + 239, Ui.DIM);
        }
        if (popup != null) settings(ctx, x - 140, y);
        ArrayHud.render(ctx, (int) (width / zoom()) - 2, 2);
        m.popMatrix();
    }

    private void configs(DrawContext ctx, int x, int y) {
        box(ctx, x + 100, y + 32, 80, 18, "+ Создать", true);
        box(ctx, x + 186, y + 32, 80, 18, "Папка", false);
        var names = Config.names();
        for (int i = 0; i < names.size() && i < 7; i++) {
            int cy = y + 56 + i * 26;
            Ui.round(ctx, x + 100, cy, 292, 22, 6, Ui.ITEM);
            Ui.text(ctx, names.get(i), x + 108, cy + 7, 0xFFFFFFFF);
            box(ctx, x + 262, cy + 3, 46, 16, "Удалить", false);
            box(ctx, x + 312, cy + 3, 30, 16, "Save", false);
            box(ctx, x + 346, cy + 3, 40, 16, "Load", true);
        }
        if (names.isEmpty()) Ui.text(ctx, "Конфигов пока нет", x + 108, y + 62, Ui.DIM);
    }

    private void settings(DrawContext ctx, int x, int y) {
        Row[] rows = rows(popup);
        int h = 28;
        for (Row r : rows) h += rowHeight(r);
        Ui.round(ctx, x, y, 134, h, 8, 0xF80E0E10);
        Ui.gradient(ctx, x, y, 134, 19, 8, Config.color(), Config.color2());
        Ui.text(ctx, title(popup), x + 8, y + 5, 0xFFFFFFFF);
        Ui.text(ctx, "x", x + 122, y + 5, 0xFFFFFFFF);
        int cy = y + 24;
        if (rows.length == 0) Ui.text(ctx, "Настроек нет", x + 8, cy, Ui.DIM);
        for (Row r : rows) {
            if (r.type() == 'T') box(ctx, x + 5, cy, 124, 17, r.label(), Config.on(r.key()));
            else if (r.type() == 'B') {
                String key = Hooks.keyName(r.key());
                box(ctx, x + 5, cy, 124, 14, r.label() + (r.key().equals(binding) ? "  [...]" : key.isEmpty() ? "" : "  [" + key + "]"), false);
            } else if (r.type() == 'G') {
                for (int i = 0; i < r.options().length; i++) {
                    String[] o = r.options()[i].split(":");
                    box(ctx, x + 5 + i % 2 * 63, cy + i / 2 * 17, 61, 15, o[0], Config.on(o[1]));
                }
            } else if (r.type() == 'C') {
                int v = Config.num(r.key(), r.def(), base(r), r.max() + base(r)) - base(r);
                box(ctx, x + 5, cy, 124, 17, "< " + r.options()[v] + " >", false);
            } else if (r.type() == 'S') {
                box(ctx, x + 5, cy, 124, 17, "-  " + r.label() + ": " + Config.num(r.key(), r.def(), r.min(), r.max()), false);
                Ui.text(ctx, "+", x + 119, cy + 4, 0xFFFFFFFF);
            } else {
                Ui.text(ctx, "Цвет (A = тема)", x + 8, cy, Ui.DIM);
                Ui.round(ctx, x + 6, cy + 14, 11, 11, 5, Config.color());
                Ui.text(ctx, "A", x + 9, cy + 15, 0xFF101014);
                for (int i = 0; i < SWATCHES.length; i++) Ui.round(ctx, x + 18 + i * 12, cy + 14, 11, 11, 5, SWATCHES[i]);
            }
            cy += rowHeight(r);
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        int max = Math.max(0, (cards().size() + 1) / 2 - 6);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        if (binding == null && chr >= ' ' && search.length() < 24) { search += chr; scroll = 0; }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (binding != null) {
            Config.set("bind_" + binding, key == 256 || key == 261 ? -1 : key);
            binding = null;
            return true;
        }
        if (key == 259 && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double mx = mouseX / zoom(), my = mouseY / zoom();
        if (binding != null) {
            Config.set("bind_" + binding, 1000 + button);
            binding = null;
            return true;
        }
        int x = wx(), y = wy();
        if (popup != null && inside(mx, my, x - 140, y, 134, 270)) {
            if (my < y + 20) { if (mx > x - 26) popup = null; return true; }
            int cy = y + 24;
            for (Row r : rows(popup)) {
                if (my >= cy && my < cy + rowHeight(r)) click(r, mx - (x - 135), my - cy, button);
                cy += rowHeight(r);
            }
            return true;
        }
        for (int i = 0; i < TABS.length; i++)
            if (inside(mx, my, x + 6, y + 38 + i * 24 + (i >= 5 ? 8 : 0), 80, 20)) {
                tab = i; scroll = 0; search = ""; popup = null;
                return true;
            }
        if (inside(mx, my, x + 6, y + 228, 80, 18)) { close(); return true; }
        if (tab == 5 && search.isEmpty()) {
            var names = Config.names();
            if (inside(mx, my, x + 100, y + 32, 80, 18)) {
                int n = 1;
                while (names.contains("config" + n)) n++;
                Config.command("save config" + n);
            } else if (inside(mx, my, x + 186, y + 32, 80, 18)) Config.command("dir");
            for (int i = 0; i < names.size() && i < 7; i++) {
                int cy = y + 59 + i * 26;
                if (inside(mx, my, x + 262, cy, 46, 16)) Config.command("clear " + names.get(i));
                if (inside(mx, my, x + 312, cy, 30, 16)) Config.command("save " + names.get(i));
                if (inside(mx, my, x + 346, cy, 40, 16)) Config.command("load " + names.get(i));
            }
            return true;
        }
        if (tab == 6 && search.isEmpty()) {
            for (int i = 0; i < THEMES.length; i++)
                if (inside(mx, my, x + 100 + i % 3 * 98, y + 34 + i / 3 * 46, 94, 42)) {
                    Config.set("color2", THEMES[i][1]);
                    Config.setColor(THEMES[i][0]);
                }
            for (int i = 0; i < SWATCHES.length; i++)
                if (inside(mx, my, x + 160 + i * 17, y + 221, 13, 13)) {
                    Config.unset("color2");
                    Config.setColor(SWATCHES[i]);
                }
            return true;
        }
        var list = cards();
        for (int i = scroll * 2; i < list.size() && i < scroll * 2 + 12; i++) {
            int n = i - scroll * 2, cx = x + 100 + n % 2 * 148, cy = y + 34 + n / 2 * 35;
            if (!inside(mx, my, cx, cy, 144, 31)) continue;
            String key = list.get(i);
            if (button == 2) binding = key;
            else if (button == 1 || key.equals("itembinds") || mx > cx + 122) popup = key;
            else Config.toggle(key);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void click(Row r, double x, double y, int button) {
        if (r.type() == 'T') Config.toggle(r.key());
        else if (r.type() == 'B') binding = r.key();
        else if (r.type() == 'G') {
            int i = (int) y / 17 * 2 + (x > 62 ? 1 : 0);
            if (i < r.options().length) Config.toggle(r.options()[i].split(":")[1]);
        } else if (r.type() == 'C') {
            int b = base(r), v = Config.num(r.key(), r.def(), b, r.max() + b) - b;
            Config.set(r.key(), Math.floorMod(v + (button == 1 ? -1 : 1), r.max() + 1) + b);
        } else if (r.type() == 'S') {
            int v = Config.num(r.key(), r.def(), r.min(), r.max());
            if (x < 62) Config.set(r.key(), Math.max(r.min(), v - r.step()));
            else Config.set(r.key(), Math.min(r.max(), v + r.step()));
        } else if (y >= 12) {
            if (x < 13) Config.unset(r.key());
            for (int i = 0; i < SWATCHES.length; i++)
                if (x >= 13 + i * 12 && x < 24 + i * 12) Config.set(r.key(), SWATCHES[i] & 0xFFFFFF);
        }
    }
}

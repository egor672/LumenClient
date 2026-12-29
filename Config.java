package lumen;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen.properties");
    private static final Properties P = new Properties();
    static final String[] MODES = {"Кровь", "Шахед", "Молния", "Души"};

    static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); } catch (IOException ignored) {}
    }
    private static final java.util.Set<String> OFF = java.util.Set.of("notify", "i_ass", "i_sleep", "i_pal", "potions", "removals", "tree", "rainbow", "i_dez", "i_plast", "i_bozhka", "i_trap", "i_holy", "i_rad", "i_dust", "i_fire", "i_ice", "i_pop", "bright", "c_halo", "c_horns", "c_ears", "c_aura", "c_tail", "block", "world", "atmo", "cosm", "castom", "hitsound", "keys", "cross", "clock");
    static boolean on(String key) { return Boolean.parseBoolean(P.getProperty(key, String.valueOf(!OFF.contains(key)))); }
    static void toggle(String key) { P.setProperty(key, String.valueOf(!on(key))); save(); Extra.toggled(key); }
    static int mode() {
        try { return Math.floorMod(Integer.parseInt(P.getProperty("mode", "1")), MODES.length); }
        catch (NumberFormatException e) { return 1; }
    }
    static int espMode() {
        try { return Math.floorMod(Integer.parseInt(P.getProperty("espMode", "0")), 3); }
        catch (NumberFormatException e) { return 1; }
    }
    static void setEspMode(int m) { P.setProperty("espMode", String.valueOf(m)); save(); }
    static int espColor() {
        try { return 0xFF000000 | Integer.parseInt(P.getProperty("espColor")); }
        catch (NumberFormatException e) { return color(); }
    }
    static void setEspColor(int c) { P.setProperty("espColor", String.valueOf(c & 0xFFFFFF)); save(); }
    static int num(String key, int def, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(P.getProperty(key, String.valueOf(def))))); }
        catch (NumberFormatException e) { return def; }
    }
    static void set(String key, int value) { P.setProperty(key, String.valueOf(value)); save(); }
    static void unset(String key) { P.remove(key); save(); }
    static int colorOr(String key, int def) { return P.containsKey(key) ? colorOf(key) : 0xFF000000 | def; }
    static int colorOf(String key) {
        try { return 0xFF000000 | Integer.parseInt(P.getProperty(key)); }
        catch (NumberFormatException e) { return color(); }
    }
    static double scale(String key) { return num(key, 100, 20, 300) / 100.0; }
    static void put(String key, int value) { P.setProperty(key, String.valueOf(value)); }

    static java.util.List<String> names() {
        var dir = FILE.resolveSibling("lumen-configs");
        if (!Files.isDirectory(dir)) return java.util.List.of();
        try (var files = Files.list(dir)) {
            return files.map(f -> f.getFileName().toString()).filter(f -> f.endsWith(".properties"))
                    .map(f -> f.substring(0, f.length() - 11)).sorted().toList();
        } catch (IOException e) { return java.util.List.of(); }
    }

    static String command(String line) {
        String[] parts = line.trim().split("\\s+");
        String action = parts[0], name = parts.length > 1 ? parts[1] : "default";
        if (!name.matches("[A-Za-zА-Яа-яЁё0-9_-]{1,32}")) return "Имя: буквы, цифры, _ и -";
        Path dir = FILE.resolveSibling("lumen-configs"), saved = dir.resolve(name + ".properties");
        try {
            Files.createDirectories(dir);
            String all = names().isEmpty() ? "пока нет" : String.join(", ", names());
            if (parts.length < 2 && (action.equals("load") || action.equals("save")))
                return "Напиши имя. Твои конфиги: " + all;
            if (action.equals("clear") && parts.length > 1)
                return Files.deleteIfExists(saved) ? "Удалён: " + name : "Нет конфига " + name;
            if (action.equals("save")) { save(); Files.copy(FILE, saved, StandardCopyOption.REPLACE_EXISTING); return "Сохранён: " + name; }
            if (action.equals("load")) {
                if (!Files.exists(saved)) return "Нет конфига " + name;
                P.clear();
                try (Reader r = Files.newBufferedReader(saved)) { P.load(r); }
                save();
                return "Загружен: " + name;
            }
            if (action.equals("dir")) {
                net.minecraft.util.Util.getOperatingSystem().open(dir.toFile());
                return "Твои конфиги: " + all;
            }
            if (action.equals("clear")) { P.clear(); save(); return "Настройки сброшены"; }
        } catch (IOException e) { return "Ошибка: " + e.getMessage(); }
        return "Команды: .cfg save имя, .cfg load имя, .cfg dir, .cfg clear";
    }
    static String str(String key) { return P.getProperty(key, ""); }
    static void setStr(String key, String value) { P.setProperty(key, value); save(); }
    static int color2() { return on("rainbow") || !P.containsKey("color2") ? color() : 0xFF000000 | num("color2", 0, 0, 0xFFFFFF); }
    static int color() {
        if (on("rainbow")) return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 6000) / 6000f, 0.6f, 1f);
        try { return 0xFF000000 | Integer.parseInt(P.getProperty("color", "10185983")); }
        catch (NumberFormatException e) { return 0xFF9B6CFF; }
    }
    static void setColor(int c) { P.setProperty("color", String.valueOf(c & 0xFFFFFF)); save(); }
    static void setMode(int m) { P.setProperty("mode", String.valueOf(m)); save(); }
    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Lumen"); } catch (IOException ignored) {}
    }
}

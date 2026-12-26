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
    private static final java.util.Set<String> OFF = java.util.Set.of("i_dez", "i_plast", "i_bozhka", "i_trap", "i_holy", "i_rad", "i_dust", "i_fire", "i_ice", "i_pop", "bright", "c_halo", "c_horns", "c_ears", "c_aura", "c_tail", "block", "world", "atmo", "cosm", "castom", "hitsound", "keys", "cross", "clock");
    static boolean on(String key) { return Boolean.parseBoolean(P.getProperty(key, String.valueOf(!OFF.contains(key)))); }
    static void toggle(String key) { P.setProperty(key, String.valueOf(!on(key))); save(); }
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

    static String command(String action) {
        Path saved = FILE.resolveSibling("lumen-saved.properties");
        try {
            if (action.equals("save")) { save(); Files.copy(FILE, saved, StandardCopyOption.REPLACE_EXISTING); return "Конфиг сохранён"; }
            if (action.equals("load")) {
                if (!Files.exists(saved)) return "Сначала напиши .cfg save";
                P.clear();
                try (Reader r = Files.newBufferedReader(saved)) { P.load(r); }
                save();
                return "Конфиг загружен";
            }
            if (action.equals("clear")) { P.clear(); save(); return "Настройки сброшены"; }
        } catch (IOException e) { return "Ошибка: " + e.getMessage(); }
        return "Команды: .cfg save, .cfg load, .cfg clear";
    }
    static String str(String key) { return P.getProperty(key, ""); }
    static void setStr(String key, String value) { P.setProperty(key, value); save(); }
    static int color() {
        try { return 0xFF000000 | Integer.parseInt(P.getProperty("color", "10185983")); }
        catch (NumberFormatException e) { return 0xFF9B6CFF; }
    }
    static void setColor(int c) { P.setProperty("color", String.valueOf(c & 0xFFFFFF)); save(); }
    static void setMode(int m) { P.setProperty("mode", String.valueOf(m)); save(); }
    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Lumen"); } catch (IOException ignored) {}
    }
}

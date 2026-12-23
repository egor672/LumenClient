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
    static boolean on(String key) { return Boolean.parseBoolean(P.getProperty(key, "true")); }
    static void toggle(String key) { P.setProperty(key, String.valueOf(!on(key))); save(); }
    static int mode() {
        try { return Math.floorMod(Integer.parseInt(P.getProperty("mode", "1")), MODES.length); }
        catch (NumberFormatException e) { return 1; }
    }
    static void nextMode() { P.setProperty("mode", String.valueOf((mode() + 1) % MODES.length)); save(); }
    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "Lumen"); } catch (IOException ignored) {}
    }
}

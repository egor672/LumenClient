package lumen;

import java.util.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

/** Кулдауны, счётчики, уведомления, цифры урона, зум. */
public final class Extra {
    private record Note(String text, long at) {}
    private static final List<Note> notes = new ArrayList<>();
    private static final List<Note> damage = new ArrayList<>();
    private static final long start = System.currentTimeMillis();
    private static LivingEntity target;
    private static float lastHp, zoom = 1;
    private static int watch, streak;
    private static long marker, lastKill;
    private static double speed, lastX, lastZ;

    static void toggled(String key) {
        try {
        String name = Menu.title(key);
        if (name != null && Config.on("notify")) notes.add(new Note(name + (Config.on(key) ? "  включено" : "  выключено"), System.currentTimeMillis()));
        } catch (Exception e) {
            System.err.println("Lumen notify: " + e);
        }
    }
    static void hit(LivingEntity e) {
        target = e;
        lastHp = e.getHealth();
        watch = 20;
        marker = System.currentTimeMillis();
    }
    static void kill() {
        long now = System.currentTimeMillis();
        streak = now - lastKill < 10000 ? streak + 1 : 1;
        lastKill = now;
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null) return;
        speed = Math.hypot(mc.player.getX() - lastX, mc.player.getZ() - lastZ) * 20;
        lastX = mc.player.getX();
        lastZ = mc.player.getZ();
        if (watch > 0 && target != null) {
            watch--;
            float lost = lastHp - target.getHealth();
            if (lost > 0.05f) {
                damage.add(new Note(String.format("-%.1f", lost), System.currentTimeMillis()));
                lastHp = target.getHealth();
            }
        }
    }

    /** Множитель угла обзора: плавно приближает, пока зажата C. */
    public static float zoom() {
        var mc = MinecraftClient.getInstance();
        boolean held = Config.on("zoom") && mc.currentScreen == null
                && GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_C) == GLFW.GLFW_PRESS;
        zoom += ((held ? 0.28f : 1f) - zoom) * 0.12f;
        return zoom;
    }

    private static void panel(DrawContext ctx, String id, int x, int y, List<String> lines, int color) {
        if (lines.isEmpty()) return;
        int w = 16;
        for (String s : lines) w = Math.max(w, Ui.width(s) + 16);
        int h = lines.size() * 12 + 8;
        int[] at = Ui.drag(id, x, y, w, h);
        Ui.round(ctx, at[0], at[1], w, h, 6, Ui.PANEL);
        for (int i = 0; i < lines.size(); i++) Ui.text(ctx, lines.get(i), at[0] + 8, at[1] + 5 + i * 12, color);
    }

    static void render(DrawContext ctx, MinecraftClient mc) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight(), accent = Config.color();
        long now = System.currentTimeMillis();
        var inv = mc.player.getInventory();
        var cool = new LinkedHashMap<String, String>();
        var count = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isEmpty()) continue;
            float left = mc.player.getItemCooldownManager().getCooldownProgress(s, 0);
            if (left > 0) cool.put(s.getName().getString(), (int) (left * 100) + "%");
            if (s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE) || s.isOf(Items.ENDER_PEARL)
                    || s.isOf(Items.TOTEM_OF_UNDYING))
                count.merge(s.getItem().getName().getString(), s.getCount(), Integer::sum);
        }
        if (Config.on("cooldowns"))
            panel(ctx, "cool", w - 130, 40, cool.entrySet().stream().map(e -> e.getKey() + "  " + e.getValue()).toList(), 0xFFFFFFFF);
        if (Config.on("count"))
            panel(ctx, "count", w - 130, 100, count.entrySet().stream().map(e -> e.getKey() + ": " + e.getValue()).toList(), 0xFFFFFFFF);
        if (Config.on("alert")) {
            var lines = new ArrayList<String>();
            String[] names = {"ШЛЕМ", "НАГРУДНИК", "ШТАНЫ", "БОТИНКИ"};
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int row = 0;
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.player.getEquippedStack(slots[i]);
                if (!s.isDamageable()) continue;
                int hp = s.getMaxDamage() - s.getDamage(), percent = hp * 100 / s.getMaxDamage();
                lines.add(names[i] + "  " + hp + " HP  " + percent + "%");
                if (percent > Config.num("alertAt", 20, 5, 60)) continue;
                // крупная тёмно-красная надпись, мигает
                String text = "БРАТАН, " + names[i] + " " + hp + " HP!";
                var m = ctx.getMatrices();
                m.pushMatrix();
                m.translate(w / 2f, h / 2f - 60 - row++ * 20);
                m.scale(1.8f, 1.8f);
                int red = now / 300 % 2 == 0 ? 0xFFD00010 : 0xFF8B0000;
                for (int dx = 0; dx <= 1; dx++) Ui.text(ctx, text, -Ui.width(text) / 2 + dx, 0, red);
                m.popMatrix();
            }
        }
        if (Config.on("session")) {
            long sec = (now - start) / 1000;
            String biome = mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?");
            panel(ctx, "session", 4, h - 70, List.of("В игре " + sec / 3600 + "ч " + sec / 60 % 60 + "м",
                    String.format("Скорость %.1f", speed), "Биом " + biome), 0xFFFFFFFF);
        }
        if (Config.on("bindlist")) {
            var lines = new ArrayList<String>();
            for (String f : Menu.features())
                if (!f.startsWith("i_") && Config.on(f) && !Hooks.keyName(f).isEmpty()) lines.add(Menu.title(f) + "  [" + Hooks.keyName(f) + "]");
            panel(ctx, "binds", w - 130, 160, lines, accent);
        }
        notes.removeIf(n -> now - n.at > 2000);
        for (int i = 0; i < notes.size(); i++) {
            Note n = notes.get(i);
            long age = now - n.at;
            // выезжает справа и уезжает обратно
            double slide = Math.min(1, Math.min(age, 2000 - age) / 200.0);
            int nw = Ui.width(n.text) + 16, x = w - (int) (nw * slide) - (int) (6 * slide), y = h - 50 - i * 22;
            Ui.round(ctx, x, y, nw, 18, 6, Ui.PANEL);
            Ui.text(ctx, n.text, x + 8, y + 5, 0xFFFFFFFF);
        }
        damage.removeIf(n -> now - n.at > 900);
        if (Config.on("damage"))
            for (Note n : damage) Ui.text(ctx, n.text, w / 2 + 12, h / 2 - 8 - (int) ((now - n.at) / 40), 0xFFFF6677);
        if (Config.on("marker")) {
            if (now - marker < 200)
                for (int i = 3; i < 7; i++)
                    for (int sx = -1; sx <= 1; sx += 2)
                        for (int sy = -1; sy <= 1; sy += 2)
                            ctx.fill(w / 2 + sx * i, h / 2 + sy * i, w / 2 + sx * i + 1, h / 2 + sy * i + 1, 0xFFFFFFFF);
            if (streak > 1 && now - lastKill < 2500) {
                String text = "СЕРИЯ x" + streak;
                Ui.text(ctx, text, (w - Ui.width(text)) / 2, h / 2 - 56, accent);
            }
        }
    }
}

package lumen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** То, что вызывают mixin-классы, и клавиши функций. */
public final class Hooks {
    private static final java.util.Set<String> held = new java.util.HashSet<>();

    public static boolean hideLabel(net.minecraft.entity.LivingEntity e) { return Info.shown(e); }

    private static boolean sprinting;

    static void tickMovement(MinecraftClient mc) {
        if (mc.player == null) return;
        var o = mc.options;
        // ходьба с открытым меню; с инвентарём только в одиночной игре
        boolean free = mc.currentScreen instanceof Menu || (mc.isInSingleplayer()
                && mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen);
        if (free && Config.on("invwalk")) {
            for (var key : new net.minecraft.client.option.KeyBinding[]{o.forwardKey, o.backKey, o.leftKey, o.rightKey,
                    o.jumpKey, o.sprintKey}) {
                int code = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(key).getCode();
                if (code > 31) key.setPressed(GLFW.glfwGetKey(mc.getWindow().getHandle(), code) == GLFW.GLFW_PRESS);
            }
        }
        if (Config.on("sprint") && o.forwardKey.isPressed()) {
            o.sprintKey.setPressed(true);
            sprinting = true;
        } else if (sprinting) {
            o.sprintKey.setPressed(false);
            sprinting = false;
        }
    }

    private static volatile boolean noGrass;

    public static boolean hidden(net.minecraft.block.BlockState state) {
        if (!noGrass) return false;
        var block = state.getBlock();
        return state.isIn(net.minecraft.registry.tag.BlockTags.SMALL_FLOWERS)
                || block == net.minecraft.block.Blocks.SHORT_GRASS || block == net.minecraft.block.Blocks.TALL_GRASS
                || block == net.minecraft.block.Blocks.FERN || block == net.minecraft.block.Blocks.LARGE_FERN
                || block == net.minecraft.block.Blocks.DEAD_BUSH || block == net.minecraft.block.Blocks.SUNFLOWER
                || block == net.minecraft.block.Blocks.LILAC || block == net.minecraft.block.Blocks.ROSE_BUSH
                || block == net.minecraft.block.Blocks.PEONY || block == net.minecraft.block.Blocks.PINK_PETALS
                || block == net.minecraft.block.Blocks.WILDFLOWERS;
    }

    private static void fullBright(MinecraftClient mc) {
        var gamma = mc.options.getGamma();
        boolean bright = gamma.getValue() > 1.0;
        if (Config.on("bright") != bright && (Object) gamma instanceof lumen.mixin.OptionAccessor option)
            option.lumen$setValue(Config.on("bright") ? 16.0 : 1.0);
    }

    public static boolean noFire() { return Config.on("removals") && Config.on("rm_fire"); }

    private static boolean frost;

    static void tickVisuals(MinecraftClient mc) {
        // после включения Castom чанки надо перерисовать, чтобы трава поменяла цвет
        if (mc.world != null && frost != winter()) {
            frost = winter();
            mc.worldRenderer.reload();
        }
        boolean grass = Config.on("removals") && Config.on("rm_grass");
        if (mc.world != null && grass != noGrass) {
            noGrass = grass;
            mc.worldRenderer.reload();
        }
        fullBright(mc);
        if (!Config.on("removals")) return;
        // слепоту убираем только в одиночной игре
        if (Config.on("rm_blind") && mc.player != null && mc.isInSingleplayer())
            mc.player.removeStatusEffect(net.minecraft.entity.effect.StatusEffects.BLINDNESS);
        var o = mc.options;
        if (Config.on("rm_shake")) { o.getDamageTiltStrength().setValue(0.0); o.getBobView().setValue(false); }
        if (Config.on("rm_dark")) o.getDarknessEffectScale().setValue(0.0);
        if (Config.on("rm_nausea")) o.getDistortionEffectScale().setValue(0.0);
    }

    public static boolean winter() { return Config.on("castom"); }

    public static boolean hotbar(DrawContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (!Config.on("darkhud") || mc.player == null) return false;
        var inv = mc.player.getInventory();
        int x = ctx.getScaledWindowWidth() / 2 - 91, y = ctx.getScaledWindowHeight() - 22;
        Ui.round(ctx, x, y, 182, 21, 6, Ui.PANEL);
        Ui.round(ctx, x + 1 + inv.getSelectedSlot() * 20, y + 1, 20, 19, 5, 0x70000000 | Config.color() & 0xFFFFFF);
        for (int i = 0; i < 9; i++) slot(ctx, inv.getStack(i), x + 3 + i * 20, y + 2);
        ItemStack off = mc.player.getOffHandStack();
        if (!off.isEmpty()) {
            Ui.round(ctx, x - 26, y, 22, 21, 6, Ui.PANEL);
            slot(ctx, off, x - 23, y + 2);
        }
        return true;
    }

    private static void slot(DrawContext ctx, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        ctx.drawItem(stack, x, y);
        ctx.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stack, x, y);
    }

    public static boolean tab(DrawContext ctx, int width) {
        var mc = MinecraftClient.getInstance();
        if (!Config.on("darktab") || mc.getNetworkHandler() == null) return false;
        var list = mc.getNetworkHandler().getListedPlayerListEntries().stream().limit(80).toList();
        int columns = Math.max(1, (list.size() + 19) / 20), rows = Math.min(20, list.size());
        int w = columns * 116 + 8, x = width / 2 - w / 2;
        Ui.round(ctx, x, 8, w, rows * 13 + 26, 8, Ui.PANEL);
        String title = "Игроки: " + list.size();
        Ui.text(ctx, title, width / 2 - Ui.width(title) / 2, 14, Config.color());
        int i = 0;
        for (var entry : list) {
            int px = x + 4 + i / 20 * 116, py = 27 + i % 20 * 13;
            Ui.round(ctx, px + 1, py, 114, 12, 3, Ui.ITEM);
            PlayerSkinDrawer.draw(ctx, entry.getSkinTextures(), px + 3, py + 2, 8);
            var name = entry.getDisplayName() != null ? entry.getDisplayName()
                    : net.minecraft.text.Text.literal(entry.getProfile().getName());
            ctx.drawText(mc.textRenderer, name, px + 14, py + 2, 0xFFFFFFFF, false);
            String ping = String.valueOf(entry.getLatency());
            Ui.text(ctx, ping, px + 112 - Ui.width(ping), py + 2, Ui.DIM);
            i++;
        }
        return true;
    }

    static String keyName(String feature) {
        int code = Config.num("bind_" + feature, -1, -1, 1100);
        if (code >= 1000) return "M" + (code - 999);
        return code < 0 ? "" : net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(code).getLocalizedText().getString();
    }

    private static int back = -1, wait;

    /** Одно нажатие = одно использование предмета из хотбара. */
    private static void use(MinecraftClient mc, String feature) {
        String part = java.util.Map.ofEntries(java.util.Map.entry("i_dez", "дезор"), java.util.Map.entry("i_plast", "пласт"), java.util.Map.entry("i_bozhka", "божь"), java.util.Map.entry("i_trap", "трапк"), java.util.Map.entry("i_holy", "свят"), java.util.Map.entry("i_rad", "радиац"), java.util.Map.entry("i_dust", "явн"), java.util.Map.entry("i_fire", "смерч"), java.util.Map.entry("i_ice", "заморо"), java.util.Map.entry("i_pop", "хлопуш"), java.util.Map.entry("i_ass", "ассасин"), java.util.Map.entry("i_sleep", "снотвор"), java.util.Map.entry("i_pal", "алад")).get(feature);
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (!inv.getStack(i).getName().getString().toLowerCase(java.util.Locale.ROOT).contains(part)) continue;
            if (back < 0) back = inv.getSelectedSlot();
            wait = 2;
            inv.setSelectedSlot(i);
            mc.interactionManager.interactItem(mc.player, net.minecraft.util.Hand.MAIN_HAND);
            return;
        }
        mc.player.sendMessage(Ui.font("Нет такого предмета в хотбаре"), true);
    }

    static void tickBinds(MinecraftClient mc) {
        // вернуть прежний слот после использования предмета
        if (back >= 0 && --wait <= 0 && mc.player != null) {
            mc.player.getInventory().setSelectedSlot(back);
            back = -1;
        }
        for (String feature : Menu.features()) {
            int code = Config.num("bind_" + feature, -1, -1, 1100);
            long window = mc.getWindow().getHandle();
            // 1000+ это кнопки мыши
            boolean down = code >= 1000 ? GLFW.glfwGetMouseButton(window, code - 1000) == GLFW.GLFW_PRESS
                    : code >= 0 && GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS;
            if (!down) held.remove(feature);
            else if (held.add(feature) && mc.currentScreen == null && mc.player != null) {
                if (feature.startsWith("i_")) { use(mc, feature); continue; }
                Config.toggle(feature);
                mc.player.sendMessage(Ui.font(feature + (Config.on(feature) ? ": включено" : ": выключено")), true);
            }
        }
    }
}

package lumen;

import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/** 777, клавиши, прицел и часы. */
final class Screen2 {
    private static LivingEntity target;
    private static int time;
    private static boolean wasAttack;
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();

    static void hit(LivingEntity e) { target = e; time = 100; }

    static void tick(MinecraftClient mc) {
        if (time > 0 && (--time == 0 || target.isRemoved())) { target = null; time = 0; }
        boolean attack = mc.options.attackKey.isPressed();
        if (attack && !wasAttack) clicks.add(System.currentTimeMillis());
        wasAttack = attack;
        while (!clicks.isEmpty() && System.currentTimeMillis() - clicks.peek() > 1000) clicks.poll();
    }

    static void render(DrawContext ctx, MinecraftClient mc) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight(), accent = Config.color();
        var font = mc.textRenderer;
        LivingEntity e = target;
        // при открытом чате показываем себя, чтобы панель можно было передвинуть
        if (e == null && mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen) e = mc.player;
        if (Config.on("777") && e != null && !e.isInvisible()) {
            int[] at = Ui.drag("target", w / 2 + 24, h / 2 + 14, 130, 38);
            int x = at[0], y = at[1];
            Ui.round(ctx, x, y, 130, 38, 8, Ui.PANEL);
            if (e instanceof AbstractClientPlayerEntity p) PlayerSkinDrawer.draw(ctx, p.getSkinTextures(), x + 6, y + 6, 26);
            else InventoryScreen.drawEntity(ctx, x + 6, y + 4, x + 32, y + 34, (int) (22 / Math.max(1, e.getHeight())), 0.06f,
                    x + 36, y + 10, e);
            String hp = (int) Math.ceil(e.getHealth() + e.getAbsorptionAmount()) + "hp";
            Ui.text(ctx, e.getName().getString(), x + 38, y + 9, 0xFFFFFFFF);
            Ui.text(ctx, hp, x + 122 - Ui.width(hp), y + 9, Ui.DIM);
            Ui.round(ctx, x + 38, y + 25, 84, 4, 2, 0xFF2A2A36);
            Ui.round(ctx, x + 38, y + 25, Math.max(4, (int) (84 * Math.min(1, e.getHealth() / e.getMaxHealth()))), 4, 2, accent);
            int ix = x + 4;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
                ItemStack stack = e.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, ix, y - 17);
                ix += 18;
            }
        }
        if (Config.on("keys")) {
            var o = mc.options;
            key(ctx, mc, "W", 26, h / 2 - 30, 20, o.forwardKey.isPressed());
            key(ctx, mc, "A", 4, h / 2 - 8, 20, o.leftKey.isPressed());
            key(ctx, mc, "S", 26, h / 2 - 8, 20, o.backKey.isPressed());
            key(ctx, mc, "D", 48, h / 2 - 8, 20, o.rightKey.isPressed());
            key(ctx, mc, "ЛКМ " + clicks.size(), 4, h / 2 + 14, 31, o.attackKey.isPressed());
            key(ctx, mc, "ПКМ", 37, h / 2 + 14, 31, o.useKey.isPressed());
        }
        if (Config.on("cross")) {
            int x = w / 2, y = h / 2, shape = Config.num("crossType", 0, 0, 2), c = Config.colorOf("crossColor");
            if (shape == 0) ctx.fill(x - 1, y - 1, x + 1, y + 1, c);
            else if (shape == 1) { ctx.fill(x - 5, y, x + 6, y + 1, c); ctx.fill(x, y - 5, x + 1, y + 6, c); }
            else for (int i = 0; i < 32; i++) {
                int px = x + (int) Math.round(Math.cos(i * Math.PI / 16) * 6), py = y + (int) Math.round(Math.sin(i * Math.PI / 16) * 6);
                ctx.fill(px, py, px + 1, py + 1, c);
            }
        }
        if (Config.on("clock") && mc.player != null) {
            String text = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                    + "  |  " + mc.player.getHorizontalFacing().asString();
            Ui.round(ctx, w / 2 - font.getWidth(text) / 2 - 6, 3, font.getWidth(text) + 12, 14, 5, Ui.PANEL);
            ctx.drawCenteredTextWithShadow(font, text, w / 2, 6, accent);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String text, int x, int y, int w, boolean down) {
        Ui.round(ctx, x, y, w, 20, 5, down ? Config.color() : Ui.PANEL);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, text, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}

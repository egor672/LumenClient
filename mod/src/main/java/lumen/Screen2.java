package lumen;

import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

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
        if (Config.on("777") && e != null && !e.isInvisible()) {
            int x = w / 2 + 24, y = h / 2 + 14;
            Menu.round(ctx, x, y, 150, 56, 0xE0101016);
            if (e instanceof AbstractClientPlayerEntity p) PlayerSkinDrawer.draw(ctx, p.getSkinTextures(), x + 6, y + 6, 30);
            else InventoryScreen.drawEntity(ctx, x + 6, y + 4, x + 36, y + 38, (int) (26 / Math.max(1, e.getHeight())), 0.06f,
                    x + 40, y + 10, e);
            float hp = e.getHealth() + e.getAbsorptionAmount();
            ctx.drawTextWithShadow(font, e.getName(), x + 42, y + 6, 0xFFFFFFFF);
            ctx.drawTextWithShadow(font, String.format("HP %.1f", hp), x + 42, y + 17, 0xFFFF6677);
            ctx.fill(x + 42, y + 29, x + 142, y + 34, 0xFF2A2A36);
            ctx.fill(x + 42, y + 29, x + 42 + (int) (100 * Math.min(1, e.getHealth() / e.getMaxHealth())), y + 34, accent);
            int ix = x + 42;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}) {
                ctx.drawItem(e.getEquippedStack(slot), ix, y + 37);
                ix += 17;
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
            Menu.round(ctx, w / 2 - font.getWidth(text) / 2 - 6, 3, font.getWidth(text) + 12, 14, 0xC0101016);
            ctx.drawCenteredTextWithShadow(font, text, w / 2, 6, accent);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, String text, int x, int y, int w, boolean down) {
        Menu.round(ctx, x, y, w, 20, down ? Config.color() : 0xB0101016);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, text, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}

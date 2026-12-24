package lumen;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class LumenHud implements ClientModInitializer {
    private static final Identifier ICON = Identifier.of("lumen", "icon.png");

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.of("lumen", "hud"), (ctx, tick) -> render(ctx));
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню Lumen", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Lumen"));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient) KillEffects.attacked(entity);
            return ActionResult.PASS;
        });
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(KillEffects::render);
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Fx::render);
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            var box = stack.get(net.minecraft.component.DataComponentTypes.CONTAINER);
            if (box == null || !Config.on("shulker")) return;
            for (var item : box.iterateNonEmpty())
                lines.add(net.minecraft.text.Text.literal(item.getCount() + "x ").append(item.getName()));
        });
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(Info::render);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new Menu());
            KillEffects.tick(mc);
            Screen2.tick(mc);
        });
    }

    private void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        if (Config.on("gui")) {
            // картинка в левом нижнем углу
            int n = Config.num("guiPic", 1, 1, 10);
            double zoom = Config.scale("guiSize");
            if (n <= 2) {
                int h = (int) (96 * zoom), w = n == 1 ? h * 216 / 384 : h;
                ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("lumen", "gui/" + n + ".png"),
                        2, ctx.getScaledWindowHeight() - h - 2, 0, 0, w, h, w, h);
            }
        }
        Screen2.render(ctx, mc);
        if (Fx.flight >= 0) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, String.format("%.1f с", Fx.flight),
                    ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2 + 12, 0xFFFFFFFF);
        }
        if (Config.on("sat") && !mc.player.getAbilities().creativeMode) {
            int x = ctx.getScaledWindowWidth() / 2 + 10, y = ctx.getScaledWindowHeight() - 42;
            float level = mc.player.getHungerManager().getSaturationLevel();
            ctx.fill(x, y, x + 81, y + 2, 0x80000000);
            ctx.fill(x + 81 - (int) (81 * level / 20), y, x + 81, y + 2, 0xFFFFD83D);
        }
        if (!Config.on("hud")) return;

        var entry = mc.getNetworkHandler() == null ? null
                : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency();

        String title = "Lumen  |  " + mc.getCurrentFps() + " FPS  |  " + ping + " ms";
        if (Config.on("panel")) {
        ctx.fill(4, 4, 30 + mc.textRenderer.getWidth(title), 24, 0xB016161E);
        ctx.fill(4, 24, 30 + mc.textRenderer.getWidth(title), 25, Config.color());
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, ICON, 6, 6, 0, 0, 16, 16, 16, 16);
        ctx.drawTextWithShadow(mc.textRenderer, title, 26, 10, 0xFFFFFFFF);
        }

        var p = mc.player.getBlockPos();
        if (Config.on("xyz")) line(ctx, mc, "XYZ " + p.getX() + " " + p.getY() + " " + p.getZ(), 30);

        int y = 44;
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            if (!Config.on("potions")) break;
            String name = e.getEffectType().value().getName().getString();
            int sec = e.getDuration() / 20;
            line(ctx, mc, name + (sec < 0 ? "" : " " + sec / 60 + ":" + String.format("%02d", sec % 60)), y);
            y += 14;
        }

        int x = 6;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty() || !Config.on("armor")) continue;
            ctx.drawItem(stack, x, y);
            ctx.drawStackOverlay(mc.textRenderer, stack, x, y);
            x += 18;
        }
    }

    private void line(DrawContext ctx, MinecraftClient mc, String text, int y) {
        ctx.fill(4, y - 2, 8 + mc.textRenderer.getWidth(text), y + 10, 0xB016161E);
        ctx.drawTextWithShadow(mc.textRenderer, text, 6, y, 0xFFFFFFFF);
    }
}

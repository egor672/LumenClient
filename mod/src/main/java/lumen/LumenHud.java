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
        net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.startsWith(".cfg")) return true;
            var player = MinecraftClient.getInstance().player;
            if (player != null) player.sendMessage(Ui.font(Config.command(message.substring(4).trim())), false);
            return false;
        });
        ChatHelp.register();
        Discord.start();
        net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (message.startsWith(".dsgif ")) {
                Config.setStr("discordImg", message.substring(7).trim());
                Discord.start();
                var self = MinecraftClient.getInstance().player;
                if (self != null) self.sendMessage(Ui.font("Картинка для Discord сохранена"), false);
                return false;
            }
            if (!message.startsWith(".ds ")) return true;
            Config.setStr("discord", message.substring(4).trim());
            Discord.start();
            var player = MinecraftClient.getInstance().player;
            if (player != null) player.sendMessage(Ui.font("Discord ID сохранён"), false);
            return false;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new Menu());
            if (mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen) mc.setScreen(new MainMenu());
            Hooks.tickBinds(mc);
            Hooks.tickMovement(mc);
            Hooks.tickVisuals(mc);
            KillEffects.tick(mc);
            Screen2.tick(mc);
            Extra.tick(mc);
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
        Extra.render(ctx, mc);
        if (mc.currentScreen == null) ArrayHud.render(ctx, ctx.getScaledWindowWidth() - 2, 2);
        if (Fx.flight >= 0) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, String.format("%.1f с", Fx.flight),
                    ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() / 2 + 12, 0xFFFFFFFF);
        }
        if (Config.on("sat") && !mc.player.getAbilities().creativeMode && !mc.player.isSpectator()) {
            // второй ряд «еды» показывает насыщение
            int right = ctx.getScaledWindowWidth() / 2 + 91;
            int y = ctx.getScaledWindowHeight() - (mc.player.getAir() < mc.player.getMaxAir() ? 59 : 49);
            float level = mc.player.getHungerManager().getSaturationLevel();
            for (int i = 0; i < 10; i++) {
                // пустой значок виден всегда
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla("hud/food_empty"), right - i * 8 - 9, y, 9, 9);
                if (level <= i * 2) continue;
                String icon = level >= i * 2 + 2 ? "hud/food_full" : "hud/food_half";
                ctx.drawGuiTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla(icon), right - i * 8 - 9, y, 9, 9, 0xFFFFD83D);
            }
        }
        if (!Config.on("hud")) return;

        var entry = mc.getNetworkHandler() == null ? null
                : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency();

        String title = "Lumen  |  " + mc.getCurrentFps() + " FPS  |  " + ping + " ms";
        int accent = Config.color(), sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        if (Config.on("panel")) {
            String info = mc.player.getName().getString() + "   " + mc.getCurrentFps() + " fps   " + ping + " ms";
            int w = 34 + Ui.width(info);
            int[] at = Ui.drag("mark", 4, 4, w, 20);
            Ui.round(ctx, at[0], at[1], w, 20, 6, Ui.PANEL);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, ICON, at[0] + 6, at[1] + 4, 0, 0, 12, 12, 12, 12);
            Ui.text(ctx, info, at[0] + 26, at[1] + 6, 0xFFFFFFFF);
        }
        if (Config.on("xyz")) {
            var p = mc.player.getBlockPos();
            String xyz = "XYZ  " + p.getX() + "  " + p.getY() + "  " + p.getZ();
            int[] at = Ui.drag("xyz", 4, 28, Ui.width(xyz) + 16, 18);
            Ui.round(ctx, at[0], at[1], Ui.width(xyz) + 16, 18, 5, Ui.PANEL);
            Ui.text(ctx, xyz, at[0] + 8, at[1] + 5, 0xFFFFFFFF);
        }
        var effects = mc.player.getStatusEffects();
        boolean chat = mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen;
        if (Config.on("potions") && (chat || !effects.isEmpty())) {
            int h = 20 + Math.max(1, effects.size()) * 13;
            int[] at = Ui.drag("potions", 4, 52, 120, h);
            Ui.round(ctx, at[0], at[1], 120, h, 6, Ui.PANEL);
            Ui.text(ctx, "Эффекты", at[0] + 8, at[1] + 5, accent);
            int y = at[1] + 20;
            for (StatusEffectInstance e : effects) {
                int sec = e.getDuration() / 20;
                Ui.text(ctx, e.getEffectType().value().getName().getString(), at[0] + 8, y, 0xFFFFFFFF);
                if (sec >= 0) Ui.text(ctx, sec / 60 + ":" + String.format("%02d", sec % 60), at[0] + 94, y, Ui.DIM);
                y += 13;
            }
        }
        if (Config.on("armor")) {
            int[] at = Ui.drag("armor", sw / 2 + 96, sh - 24, 76, 20);
            Ui.round(ctx, at[0], at[1], 76, 20, 5, Ui.PANEL);
            int x = at[0] + 2;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                ctx.drawItem(stack, x, at[1] + 2);
                ctx.drawStackOverlay(mc.textRenderer, stack, x, at[1] + 2);
                x += 18;
            }
        }
    }

}

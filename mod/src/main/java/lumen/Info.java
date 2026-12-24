package lumen;

import java.util.ArrayList;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Карточка над тем, на кого смотришь. Сквозь стены и на невидимых не показывается. */
final class Info {
    static void render(WorldRenderContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (!Config.on("info") || mc.player == null || ctx.consumers() == null) return;
        float delta = ctx.tickCounter().getTickProgress(false);
        Vec3d start = mc.player.getCameraPosVec(delta), look = mc.player.getRotationVec(delta);
        Vec3d end = start.add(look.multiply(32));
        var wall = mc.world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, mc.player));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getPos();
        EntityHitResult hit = ProjectileUtil.raycast(mc.player, start, end,
                mc.player.getBoundingBox().stretch(end.subtract(start)).expand(1),
                Info::wanted, start.squaredDistanceTo(end));
        if (hit == null || !(hit.getEntity() instanceof LivingEntity e)) return;

        var camera = ctx.camera();
        Vec3d at = e.getLerpedPos(delta).add(0, e.getHeight() + 0.75, 0).subtract(camera.getPos());
        float scale = (float) Config.scale("infoSize");
        var matrices = ctx.matrixStack();
        matrices.push();
        matrices.translate(at.x, at.y, at.z);
        matrices.multiply(camera.getRotation());
        matrices.scale(scale, scale, scale);

        matrices.push();
        matrices.scale(0.025f, -0.025f, 0.025f);
        String hp = String.format("♥ %.1f / %.0f", e.getHealth() + e.getAbsorptionAmount(), e.getMaxHealth());
        Text[] lines = {e.getDisplayName(), Text.literal(hp)};
        int[] colors = {0xFFFFFFFF, 0xFFFF5566};
        for (int i = 0; i < lines.length; i++) {
            mc.textRenderer.draw(lines[i], -mc.textRenderer.getWidth(lines[i]) / 2f, i * 10, colors[i], false,
                    matrices.peek().getPositionMatrix(), ctx.consumers(), TextRenderer.TextLayerType.NORMAL,
                    0x90000000, LightmapTextureManager.MAX_LIGHT_COORDINATE);
        }
        matrices.pop();

        var items = new ArrayList<ItemStack>();
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.HEAD,
                EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND}) {
            ItemStack stack = e.getEquippedStack(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        for (int i = 0; i < items.size(); i++) {
            matrices.push();
            matrices.translate((i - (items.size() - 1) / 2.0) * 0.28, 0.17, 0);
            matrices.scale(0.26f, 0.26f, 0.01f);
            mc.getItemRenderer().renderItem(items.get(i), ItemDisplayContext.GUI, LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV, matrices, ctx.consumers(), mc.world, 0);
            matrices.pop();
        }
        matrices.pop();
    }

    private static boolean wanted(Entity e) {
        if (!(e instanceof LivingEntity) || !e.isAlive() || e.isInvisible() || e.isSpectator()) return false;
        if (e instanceof PlayerEntity) return Config.on("infoPlayers");
        if (e instanceof AnimalEntity) return Config.on("infoAnimals");
        return Config.on("infoMobs");
    }
}

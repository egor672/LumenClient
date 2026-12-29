package lumen.mixin;

import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LabelMixin {
    // прячем обычный ник там, где рисуется карточка ESP, чтобы их не было два
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void lumen$label(LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (lumen.Hooks.hideLabel(entity)) cir.setReturnValue(false);
    }
}

package lumen.mixin;

import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// убираем стандартные значки эффектов в углу экрана
@Mixin(InGameHud.class)
public class EffectsMixin {
    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void lumen$effects(CallbackInfo ci) {
        ci.cancel();
    }
}

package lumen.mixin;

import net.minecraft.client.render.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"))
    private void lumen$fog(CallbackInfoReturnable<Vector4f> cir) {
        if (lumen.Hooks.winter()) cir.getReturnValue().set(0.74f, 0.78f, 0.85f, 1f);
    }
}

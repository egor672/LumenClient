package lumen.mixin;

import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void lumen$zoom(CallbackInfoReturnable<Float> cir) {
        float zoom = lumen.Extra.zoom();
        if (zoom < 0.999f) cir.setReturnValue(cir.getReturnValue() * zoom);
    }
}

package lumen.mixin;

import net.minecraft.client.color.world.BiomeColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeColors.class)
public class GrassMixin {
    @Inject(method = {"getGrassColor", "getFoliageColor"}, at = @At("RETURN"), cancellable = true)
    private static void lumen$frost(CallbackInfoReturnable<Integer> cir) {
        if (lumen.Hooks.winter()) cir.setReturnValue(0xE4EEF8);
    }
}

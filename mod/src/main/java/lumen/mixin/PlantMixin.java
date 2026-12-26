package lumen.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.AbstractBlockState.class)
public class PlantMixin {
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void lumen$plants(CallbackInfoReturnable<BlockRenderType> cir) {
        if (lumen.Hooks.hidden((BlockState) (Object) this)) cir.setReturnValue(BlockRenderType.INVISIBLE);
    }
}

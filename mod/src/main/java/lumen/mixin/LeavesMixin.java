package lumen.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// берёза и ель красятся не биомом, поэтому белим любую листву здесь
@Mixin(BlockColors.class)
public class LeavesMixin {
    @Inject(method = "getColor", at = @At("HEAD"), cancellable = true)
    private void lumen$leaves(BlockState state, BlockRenderView world, BlockPos pos, int tint, CallbackInfoReturnable<Integer> cir) {
        if (lumen.Hooks.winter() && state.getBlock() instanceof LeavesBlock) cir.setReturnValue(0xE4EEF8);
    }
}

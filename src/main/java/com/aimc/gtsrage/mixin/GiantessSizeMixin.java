package com.aimc.gtsrage.mixin;

import net.mcreator.gts.giantess.GiantessSize;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Old-port FOLLOW_RANGE 160: GTS 4.3 recomputes FOLLOW_RANGE from size via GiantessSize.sight()
 * (base 80 at S=16, growing up to 256). Keep the original growth curve but never go below 160.
 */
@Mixin(value = GiantessSize.class, remap = false)
public abstract class GiantessSizeMixin {
    @Inject(method = "sight(D)D", at = @At("RETURN"), cancellable = true)
    private static void gtsrage$minSight(double size, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(Math.max(160.0, cir.getReturnValueD()));
    }
}

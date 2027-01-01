package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import net.mcreator.gts.giantess.attack.AttackArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GTS 4.3.0 clamps AttackArea.bigness(S) to [0, 1], so extra windup stops growing at S=16.
 * When tweaks.uncapSize16 is enabled, restore the unbounded 4.2 formula
 * max(0, (areaSize(S) - 3) / (areaSize(16) - 3)).
 */
@Mixin(value = AttackArea.class, remap = false)
public abstract class AttackAreaMixin {
    @Inject(method = "bigness(D)D", at = @At("RETURN"), cancellable = true)
    private static void gtsrage$uncapWindupBigness(double size, CallbackInfoReturnable<Double> cir) {
        if (RageConfig.UNCAP_SIZE16.get()) {
            double area = AttackArea.areaSize(size);
            double base = AttackArea.areaSize(16.0) - 3.0;
            cir.setReturnValue(Math.max(0.0, (area - 3.0) / base));
        }
    }
}

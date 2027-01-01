package com.aimc.gtsrage.mixin;

import net.mcreator.gts.giantess.firefly.TrippingAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Old-port tripping: max sit time 400t -> 100t (landing damage 6.0 is set by Tweaks).
 */
@Mixin(value = TrippingAttack.class, remap = false)
public abstract class TrippingAttackMixin {
    @ModifyConstant(
            method = "runTick(Lnet/mcreator/gts/giantess/attack/AttackContext;I)V",
            constant = @Constant(intValue = 400)
    )
    private int gtsrage$maxSitTicks(int original) {
        return 100;
    }
}

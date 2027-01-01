package com.aimc.gtsrage.mixin;

import net.mcreator.gts.giantess.attack.GiantessAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Old-port default weights carried over: toki sweep_kick 6 -> 2, candy shockwave 1 -> 3.
 * Returning them from defaultWeight() keeps GTS config defaults in sync for new worlds;
 * existing gts-server.toml files keep their stored values, as before.
 */
@Mixin(value = GiantessAttack.class, remap = false)
public abstract class GiantessAttackMixin {
    @Inject(method = "defaultWeight()I", at = @At("RETURN"), cancellable = true)
    private void gtsrage$defaultWeight(CallbackInfoReturnable<Integer> cir) {
        String id = ((GiantessAttack) (Object) this).id();
        if ("sweep_kick".equals(id)) {
            cir.setReturnValue(2);
        } else if ("shockwave".equals(id)) {
            cir.setReturnValue(3);
        }
    }
}

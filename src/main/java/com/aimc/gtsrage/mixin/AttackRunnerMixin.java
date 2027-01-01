package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.rage.RageManager;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.attack.AttackRunner;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AttackRunner.class, remap = false)
public abstract class AttackRunnerMixin {
    @Shadow
    @Final
    private GtsEntity owner;

    @Shadow
    public abstract GiantessAttack currentAttack();

    @Inject(method = "stop(Z)V", at = @At("HEAD"))
    private void gtsrage$onAttackStop(boolean interrupted, CallbackInfo ci) {
        GiantessAttack current = this.currentAttack();
        if (current != null) {
            RageManager.consumePendingCost(this.owner, current, interrupted);
        }
    }
}

package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.rage.RageManager;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.attack.AttackContext;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AttackContext.class, remap = false)
public abstract class AttackContextMixin {
    @Shadow
    @Final
    private GtsEntity owner;

    @Shadow
    @Final
    private GiantessAttack attack;

    @Inject(method = "damageMultiplier()D", at = @At("RETURN"), cancellable = true)
    private void gtsrage$scaleMeleeDamage(CallbackInfoReturnable<Double> cir) {
        if (this.owner == null || this.attack == null) return;
        if (this.attack.kind() != GiantessAttack.Kind.MELEE) return;
        if (!RageManager.shouldAffect(this.owner)) return;

        double mult = RageConfig.getDamageMultiplier(this.owner.definition().id(), this.attack.id());
        if (Math.abs(mult - 1.0) > 1.0E-6) {
            cir.setReturnValue(cir.getReturnValue() * mult);
        }
    }
}

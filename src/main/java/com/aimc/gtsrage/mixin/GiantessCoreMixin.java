package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.rage.RageManager;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.GiantessCore;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = GiantessCore.class, remap = false)
public abstract class GiantessCoreMixin {
    @Shadow
    @Final
    private GtsEntity giantess;

    @Shadow
    protected abstract GiantessAttack pick(List<GiantessAttack> candidates, List<Integer> weights);

    @Redirect(
            method = "tryStartAttack(Lnet/mcreator/gts/giantess/attack/GiantessAttack$Kind;Lnet/minecraft/world/entity/LivingEntity;Z)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/giantess/GiantessCore;pick(Ljava/util/List;Ljava/util/List;)Lnet/mcreator/gts/giantess/attack/GiantessAttack;"
            )
    )
    private GiantessAttack gtsrage$adjustAndPick(GiantessCore self, List<GiantessAttack> candidates, List<Integer> weights) {
        List<Integer> adjusted = RageManager.adjustWeights(this.giantess, candidates, weights);
        GiantessAttack chosen = this.pick(candidates, adjusted);
        RageManager.recordPendingCost(this.giantess, chosen, candidates);
        return chosen;
    }

    /**
     * 4.2.0 checked per-attack reach via GiantessCore.inReach/GiantessAttack.reach; 4.3.0
     * replaced it with the global GiantessCore.attackReach(scale) used by computeCanReach.
     * Scale that target reach by the global range multiplier. Per-attack rangeOverrides still
     * scale Hit areas through HitMixin.
     */
    @Redirect(
            method = "computeCanReach(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/giantess/GiantessCore;attackReach(D)D"
            )
    )
    private double gtsrage$scaleTargetReach(double scale) {
        double base = GiantessCore.attackReach(scale);
        if (RageManager.shouldAffect(this.giantess)) {
            double mult = RageConfig.GLOBAL_RANGE_MULTIPLIER.get();
            if (Math.abs(mult - 1.0) > 1.0E-6) {
                return base * mult;
            }
        }
        return base;
    }
}

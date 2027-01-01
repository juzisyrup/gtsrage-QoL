package com.aimc.gtsrage.mixin;

import net.mcreator.gts.GtsScale;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.SpotGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Old-port targeting: giantesses (GtsEntity seekers) use the full search distance as their
 * vertical half-height instead of min(distance, 32 + 2S); other seekers such as TokiDrone keep
 * the vanilla formula.
 */
@Mixin(value = SpotGoal.class, remap = false)
public abstract class SpotGoalMixin {
    @Inject(method = "m_7255_(D)Lnet/minecraft/world/phys/AABB;", at = @At("HEAD"), cancellable = true)
    private void gtsrage$searchHeight(double distance, CallbackInfoReturnable<AABB> cir) {
        Mob mob = ((TargetGoalAccessor) (Object) this).gtsrage$getMob();
        double height = mob instanceof GtsEntity
                ? distance
                : Math.min(distance, 32.0 + 2.0 * GtsScale.get(mob));
        cir.setReturnValue(mob.m_20191_().m_82377_(distance, height, distance));
    }
}

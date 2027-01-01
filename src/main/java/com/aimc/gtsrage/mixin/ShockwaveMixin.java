package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.rage.RageManager;
import net.mcreator.gts.giantess.attack.AttackContext;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import net.mcreator.gts.giantess.attack.Shockwave;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Shockwave.class, remap = false)
public abstract class ShockwaveMixin {
    /**
     * Old-port candy shockwave change: crawlTicks 60 -> 0. Toki sitting already uses 0, so
     * disabling Shockwave.crawl() globally is behaviourally identical.
     */
    @Inject(method = "crawl(Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("HEAD"), cancellable = true)
    private void gtsrage$disableCrawl(LivingEntity living, CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(
            method = "hurt(Lnet/mcreator/gts/giantess/attack/AttackContext;Lnet/minecraft/world/entity/LivingEntity;D)V",
            at = @At("TAIL")
    )
    private static void gtsrage$addShockwaveVerticalKnockback(AttackContext ctx, LivingEntity victim, double damage, CallbackInfo ci) {
        if (ctx == null || victim == null || !victim.m_6084_()) return;
        if (ctx.attack().kind() != GiantessAttack.Kind.MELEE) return;
        if (!RageManager.shouldAffect(ctx.owner())) return;

        double baseUp = RageConfig.SHOCKWAVE_KB_UP.get();
        if (baseUp <= 0.0) return;

        double up = RageConfig.SHOCKWAVE_SCALE_UP_WITH_SIZE.get() ? baseUp * ctx.scale() : baseUp;
        Vec3 vel = victim.m_20184_();
        victim.m_20334_(vel.f_82479_, Math.max(vel.f_82480_, up), vel.f_82481_);
        victim.f_19864_ = true;
    }
}

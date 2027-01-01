package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.tweaks.SegmentContext;
import net.mcreator.gts.GtsScale;
import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.attack.AnimationTimeline;
import net.mcreator.gts.giantess.attack.AttackArea;
import net.mcreator.gts.giantess.attack.AttackContext;
import net.mcreator.gts.giantess.attack.AttackRules;
import net.mcreator.gts.giantess.attack.AnimatedAttack;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import net.mcreator.gts.giantess.attack.GroundEffects;
import net.mcreator.gts.giantess.attack.Hit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

@Mixin(value = AnimatedAttack.class, remap = false)
public abstract class AnimatedAttackMixin {
    @Shadow
    @Final
    private String file;

    @Shadow
    private Hit hit;

    @Shadow
    private boolean pinDown;

    @Shadow
    private Consumer<AttackContext> firstHitAction;

    /**
     * Configurable extra windup: if windupValues contains "definitionId:attackId=n", use n
     * instead of the value baked into GTS. Otherwise fall through to the original method.
     */
    @Inject(method = "extraWindup(Lnet/mcreator/gts/entity/GtsEntity;Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void gtsrage$configuredWindup(GtsEntity giantess, String playing, CallbackInfoReturnable<Integer> cir) {
        if (giantess == null || playing == null) return;
        GiantessAttack self = (GiantessAttack) (Object) this;
        Integer configured = RageConfig.getWindupOverride(giantess.definition().id(), self.id());
        if (configured == null) return;

        boolean applies = configured != 0
                && !GiantessEntity.isTamed(giantess)
                && playing.equals(AnimationTimeline.resolve(this.file, self.animation()))
                && AnimationTimeline.get(this.file, playing).flagTick("damage", 0) > 0;
        cir.setReturnValue(applies
                ? (int) Math.round((double) configured * AttackArea.bigness(GtsScale.get(giantess.asMob())))
                : 0);
    }

    /**
     * Toki sweep_kick: old port condition is plain low (no isOnlyChoice / livingAround > 3).
     */
    @Inject(method = "canStart(Lnet/mcreator/gts/giantess/attack/AttackContext;)Z", at = @At("HEAD"), cancellable = true)
    private void gtsrage$sweepKickLowOnly(AttackContext ctx, CallbackInfoReturnable<Boolean> cir) {
        GiantessAttack self = (GiantessAttack) (Object) this;
        if ("sweep_kick".equals(self.id())) {
            cir.setReturnValue(AttackRules.low(ctx));
        }
    }

    /**
     * - Records the current damage occurrence for Hit.hurtArea (stomp_barrage segments).
     * - Re-implements the multi-hit pinDown branch so every damage flag re-applies / refreshes
     *   the pin (old GTS only did it on occurrence 0). A victim missed on one segment is unpinned
     *   and can be pinned again by a later segment.
     */
    @Inject(method = "damageFlag(Lnet/mcreator/gts/giantess/attack/AttackContext;I)V", at = @At("HEAD"), cancellable = true)
    private void gtsrage$damageFlagHead(AttackContext ctx, int occurrence, CallbackInfo ci) {
        SegmentContext.begin(occurrence);
        if (!this.pinDown || this.hit == null) return;
        if (ctx.timeline(ctx.currentAnimation()).flagCount("damage") <= 1) return;

        GiantessAttack self = (GiantessAttack) (Object) this;
        Set<Entity> victims = this.hit.apply(ctx, occurrence > 0);
        ctx.data().m_128405_("LastHit", ctx.tick());
        if (occurrence == 0 && this.firstHitAction != null) {
            this.firstHitAction.accept(ctx);
        }

        int remaining = Math.max(20, self.length(ctx) - ctx.tick() + 5);
        List<LivingEntity> alreadyPinned = AnimatedAttack.pinned(ctx);
        for (Entity victim : victims) {
            if (victim instanceof LivingEntity living && living.m_6084_()) {
                AnimatedAttack.pinFromCode(ctx, living, remaining);
                if (!alreadyPinned.contains(living)) {
                    GroundEffects.tell(living, "pinned");
                }
            }
        }

        for (LivingEntity pinned : AnimatedAttack.pinned(ctx)) {
            if (victims.contains(pinned) && pinned.m_6084_()) {
                pinned.m_20334_(0.0, Math.min(0.0, pinned.m_20184_().f_82480_), 0.0);
                pinned.f_19864_ = true;
            } else {
                AnimatedAttack.unpin(ctx, pinned);
            }
        }

        SegmentContext.end();
        ci.cancel();
    }

    @Inject(method = "damageFlag(Lnet/mcreator/gts/giantess/attack/AttackContext;I)V", at = @At("RETURN"))
    private void gtsrage$damageFlagReturn(AttackContext ctx, int occurrence, CallbackInfo ci) {
        SegmentContext.end();
    }
}

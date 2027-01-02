package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import net.mcreator.gts.giantess.attack.AttackContext;
import net.mcreator.gts.giantess.firefly.HeavyStep;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FireFly's Heavy Step (heavy_step) tweaks:
 * - [tweaks] heavyStepStickChance: probability that the attack sticks a valid victim to her sole.
 *   Rolling once per cast at rememberWhoIsUnderHerFoot (first hit, before the 22t mount flag);
 *   on a failed roll "UnderFoot" is never written, so stick()/drop() become no-ops while damage,
 *   animation length and every other part of the attack stay unchanged. Applies uniformly to all
 *   valid targets (players and mobs).
 * - Grind damage (damage flags after the first hit at 33t/40t/47t): 0.25 x S -> 1.5 x S each,
 *   giving 4.0 + 1.5 x 3 = 8.5 x S total.
 */
@Mixin(value = HeavyStep.class, remap = false)
public abstract class HeavyStepMixin {
    private static final double GTSRAGE_GRIND_DAMAGE = 1.5;

    @Inject(method = "rememberWhoIsUnderHerFoot(Lnet/mcreator/gts/giantess/attack/AttackContext;)V", at = @At("HEAD"), cancellable = true)
    private void gtsrage$heavyStepStickChance(AttackContext ctx, CallbackInfo ci) {
        double chance = RageConfig.HEAVY_STEP_STICK_CHANCE.get();
        if (chance >= 1.0) {
            return;
        }
        if (chance <= 0.0 || ctx.giantess().m_217043_().m_188500_() >= chance) {
            ctx.data().m_128473_("UnderFoot");
            ctx.data().m_128473_("LookedAway");
            ci.cancel();
        }
    }

    @Redirect(
            method = "damageFlag(Lnet/mcreator/gts/giantess/attack/AttackContext;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/giantess/attack/AttackContext;hurtIgnoringCooldown(Lnet/minecraft/world/entity/Entity;D)V"
            )
    )
    private void gtsrage$heavyStepGrindDamage(AttackContext ctx, Entity victim, double originalDamage) {
        ctx.hurtIgnoringCooldown(victim, GTSRAGE_GRIND_DAMAGE * ctx.scale());
    }
}

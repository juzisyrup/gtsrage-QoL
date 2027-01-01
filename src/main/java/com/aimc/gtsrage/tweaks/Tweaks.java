package com.aimc.gtsrage.tweaks;

import com.aimc.gtsrage.GtsRageMod;
import com.aimc.gtsrage.mixin.AnimatedAttackAccessor;
import com.aimc.gtsrage.mixin.TrippingAttackAccessor;
import net.mcreator.gts.giantess.GiantessDefinition;
import net.mcreator.gts.giantess.attack.AnimatedAttack;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import net.mcreator.gts.giantess.attack.Hit;
import net.mcreator.gts.giantess.candy.CandyAttacks;
import net.mcreator.gts.giantess.firefly.FireFlyAttacks;
import net.mcreator.gts.giantess.firefly.TrippingAttack;
import net.mcreator.gts.giantess.toki.TokiAttacks;

/**
 * One-time runtime mutations of GTS 4.3.0 attack definitions carried over from the old 4.2 port.
 * All other tweaks (weights, windup, per-segment damage, multi-hit pinDown, targeting, ...)
 * live in mixins or RageConfig; this class only edits existing attack objects in place.
 */
public final class Tweaks {
    private static boolean applied = false;

    private Tweaks() {
    }

    public static synchronized void apply() {
        if (applied) return;
        applied = true;
        try {
            applyFirefly();
            applyToki();
            applyCandy();
            GtsRageMod.LOGGER.info("GTS Rage 2.0.0 attack tweaks applied.");
        } catch (Throwable t) {
            GtsRageMod.LOGGER.error("GTS Rage 2.0.0 failed to apply attack tweaks", t);
        }
    }

    private static void applyFirefly() {
        // Tamed stepping: multi-hit pinDown (4 damage flags at 25/30/35/40t).
        GiantessAttack tamedStep = FireFlyAttacks.TAMED_DEFINITION.attack("stepping");
        if (tamedStep instanceof AnimatedAttack stepping) {
            stepping.pinDown();
        }
        // Tamed dive_slash: 4.0 -> 6.0 (wild keeps 4.0).
        GiantessAttack tamedDive = FireFlyAttacks.TAMED_DEFINITION.attack("dive_slash");
        if (tamedDive instanceof AnimatedAttack dive) {
            Hit hit = ((AnimatedAttackAccessor) dive).gtsrage$getHit();
            if (hit != null) {
                hit.damage(6.0);
            }
        }
        // Tripping: landing damage 3.0 -> 6.0 (max sit 100t is handled by TrippingAttackMixin).
        GiantessAttack trip = FireFlyAttacks.DEFINITION.attack("tripping");
        if (trip instanceof TrippingAttack tripping) {
            Hit landing = ((TrippingAttackAccessor) tripping).gtsrage$getLanding();
            if (landing != null) {
                landing.damage(6.0);
            }
        }
    }

    private static void applyToki() {
        for (GiantessDefinition def : new GiantessDefinition[]{TokiAttacks.DEFINITION, TokiAttacks.TAMED_DEFINITION}) {
            GiantessAttack sweep = def.attack("sweep_kick");
            if (sweep instanceof AnimatedAttack animated) {
                Hit hit = ((AnimatedAttackAccessor) animated).gtsrage$getHit();
                if (hit != null) {
                    hit.cylinder(2.5, 2.4).margin(0.6).damage(4.0);
                }
            }
            GiantessAttack sitting = def.attack("sitting");
            if (sitting instanceof AnimatedAttack animated) {
                ((AnimatedAttackAccessor) animated).gtsrage$setPinDown(false);
            }
        }
    }

    private static void applyCandy() {
        for (GiantessDefinition def : new GiantessDefinition[]{CandyAttacks.DEFINITION, CandyAttacks.TAMED_DEFINITION}) {
            GiantessAttack shock = def.attack("shockwave");
            if (shock instanceof AnimatedAttack animated) {
                ((AnimatedAttackAccessor) animated).gtsrage$setPinDown(false);
            }
        }
    }
}

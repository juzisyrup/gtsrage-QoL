package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.rage.KnockbackManager;
import com.aimc.gtsrage.rage.RageManager;
import com.aimc.gtsrage.tweaks.SegmentContext;
import net.mcreator.gts.giantess.attack.AttackArea;
import net.mcreator.gts.giantess.attack.AttackContext;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import net.mcreator.gts.giantess.attack.Hit;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

@Mixin(value = Hit.class, remap = false)
public abstract class HitMixin {
    @Shadow
    private double knockback;

    @Shadow
    private double knockbackUp;

    @Shadow
    private double damage;

    @Unique
    private final ThreadLocal<Double> gtsrage$savedDamage = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<AttackContext> gtsrage$areaCtx = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<AttackContext> gtsrage$hurtCtx = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<double[]> gtsrage$savedKb = new ThreadLocal<>();

    @Unique
    private static final ThreadLocal<Set<ServerPlayer>> gtsrage$managedPlayers = new ThreadLocal<>();

    @Inject(method = "area(Lnet/mcreator/gts/giantess/attack/AttackContext;)Lnet/mcreator/gts/giantess/attack/AttackArea;", at = @At("HEAD"))
    private void gtsrage$enterArea(AttackContext ctx, CallbackInfoReturnable<AttackArea> cir) {
        gtsrage$areaCtx.set(ctx);
    }

    @Inject(method = "area(Lnet/mcreator/gts/giantess/attack/AttackContext;)Lnet/mcreator/gts/giantess/attack/AttackArea;", at = @At("RETURN"))
    private void gtsrage$exitArea(AttackContext ctx, CallbackInfoReturnable<AttackArea> cir) {
        gtsrage$areaCtx.remove();
    }

    @Redirect(
            method = "area(Lnet/mcreator/gts/giantess/attack/AttackContext;)Lnet/mcreator/gts/giantess/attack/AttackArea;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/giantess/attack/AttackArea;cylinder(Lnet/minecraft/world/phys/Vec3;DD)Lnet/mcreator/gts/giantess/attack/AttackArea;"
            )
    )
    private AttackArea gtsrage$scaleCylinder(Vec3 center, double radius, double halfHeight) {
        double mult = gtsrage$rangeMult(gtsrage$areaCtx.get());
        return AttackArea.cylinder(center, radius * mult, halfHeight * mult);
    }

    @Redirect(
            method = "area(Lnet/mcreator/gts/giantess/attack/AttackContext;)Lnet/mcreator/gts/giantess/attack/AttackArea;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/giantess/attack/AttackArea;box(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;DDD)Lnet/mcreator/gts/giantess/attack/AttackArea;"
            )
    )
    private AttackArea gtsrage$scaleBox(Entity giantess, Vec3 center, double halfWidth, double halfHeight, double halfLength) {
        double mult = gtsrage$rangeMult(gtsrage$areaCtx.get());
        return AttackArea.box(giantess, center, halfWidth * mult, halfHeight * mult, halfLength * mult);
    }

    @Inject(
            method = "hurtArea(Lnet/mcreator/gts/giantess/attack/AttackContext;DZLjava/util/Set;)V",
            at = @At("HEAD")
    )
    private void gtsrage$enterHurtArea(AttackContext ctx, double scale, boolean first, Set<Entity> alreadyHit, CallbackInfo ci) {
        gtsrage$hurtCtx.set(ctx);
        gtsrage$savedKb.set(new double[]{this.knockback, this.knockbackUp});
        gtsrage$managedPlayers.set(new HashSet<>());
        int occurrence = SegmentContext.occurrence();
        if (ctx != null && ctx.attack() != null && occurrence >= 0) {
            double override = SegmentContext.overrideFor(ctx.attack().id(), occurrence);
            if (!Double.isNaN(override)) {
                gtsrage$savedDamage.set(this.damage);
                this.damage = override;
            }
        }
        if (ctx != null && ctx.attack().kind() == GiantessAttack.Kind.MELEE && RageManager.shouldAffect(ctx.owner())) {
            String defId = ctx.owner().definition().id();
            String atkId = ctx.attack().id();

            Double ovH = RageConfig.getHorizontalKnockbackOverride(defId, atkId);
            Double ovV = RageConfig.getVerticalKnockbackOverride(defId, atkId);

            double baseH = ovH != null ? ovH : this.knockback;
            double baseV = ovV != null ? ovV : this.knockbackUp;

            double sizeScale = RageConfig.SCALE_KB_V_WITH_SIZE.get() ? ctx.scale() : 1.0;

            this.knockback = baseH * RageConfig.GLOBAL_KB_H_MULTIPLIER.get();
            this.knockbackUp = baseV * RageConfig.GLOBAL_KB_V_MULTIPLIER.get() * sizeScale;
        }
    }

    @Inject(
            method = "hurtArea(Lnet/mcreator/gts/giantess/attack/AttackContext;DZLjava/util/Set;)V",
            at = @At("RETURN")
    )
    private void gtsrage$exitHurtArea(AttackContext ctx, double scale, boolean first, Set<Entity> alreadyHit, CallbackInfo ci) {
        Set<ServerPlayer> managed = gtsrage$managedPlayers.get();
        if (managed != null) {
            for (ServerPlayer player : managed) {
                // The exact velocity was already sent by KnockbackManager; suppress the vanilla clamped packet.
                player.f_19864_ = false;
            }
            gtsrage$managedPlayers.remove();
        }
        double[] saved = gtsrage$savedKb.get();
        if (saved != null) {
            this.knockback = saved[0];
            this.knockbackUp = saved[1];
            gtsrage$savedKb.remove();
        }
        Double savedDamage = gtsrage$savedDamage.get();
        if (savedDamage != null) {
            this.damage = savedDamage;
            gtsrage$savedDamage.remove();
        }
        gtsrage$hurtCtx.remove();
    }

    /**
     * Original GTS pushes the victim along the giantess's body yaw (frozen when the attack starts),
     * which turns into a diagonal/sideways push whenever the victim has moved off that axis during
     * the wind-up or is hit near the edge of the wide melee box. Redirect the velocity write so the
     * horizontal part always points from the giantess's feet to the victim, i.e. straight backwards.
     */
    @Redirect(
            method = "hurtArea(Lnet/mcreator/gts/giantess/attack/AttackContext;DZLjava/util/Set;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;m_20334_(DDD)V"
            )
    )
    private void gtsrage$applyKnockbackDirection(Entity victim, double x, double y, double z) {
        AttackContext ctx = gtsrage$hurtCtx.get();
        if (victim != null && ctx != null && ctx.attack().kind() == GiantessAttack.Kind.MELEE) {
            if (RageConfig.RADIAL_KNOCKBACK.get()) {
                double horiz = Math.sqrt(x * x + z * z);
                if (horiz > 1.0E-6) {
                    Entity giantess = ctx.giantess();
                    double dx = victim.m_20185_() - giantess.m_20185_();
                    double dz = victim.m_20189_() - giantess.m_20189_();
                    double lenSq = dx * dx + dz * dz;
                    if (lenSq > 1.0E-8) {
                        double inv = horiz / Math.sqrt(lenSq);
                        x = dx * inv;
                        z = dz * inv;
                    }
                }
            }
        }
        if (victim instanceof ServerPlayer player) {
            if (KnockbackManager.apply(player, x, y, z)) {
                Set<ServerPlayer> managed = gtsrage$managedPlayers.get();
                if (managed != null) {
                    managed.add(player);
                }
            }
            return;
        }
        victim.m_20334_(x, y, z);
    }

    /**
     * Old-port uncap: GTS 4.3.0 scales horizontal knockback by min(scale, 16). When
     * tweaks.uncapSize16 is enabled, use the full scale instead (restores 4.2 behaviour).
     */
    @Redirect(
            method = "hurtArea(Lnet/mcreator/gts/giantess/attack/AttackContext;DZLjava/util/Set;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Math;min(DD)D"
            )
    )
    private double gtsrage$uncapKnockbackScale(double a, double b) {
        if (RageConfig.UNCAP_SIZE16.get()) return a;
        return Math.min(a, b);
    }

    @Unique
    private static double gtsrage$rangeMult(AttackContext ctx) {
        if (ctx == null || ctx.attack().kind() != GiantessAttack.Kind.MELEE) return 1.0;
        if (!RageManager.shouldAffect(ctx.owner())) return 1.0;
        return RageConfig.getRangeMultiplier(ctx.owner().definition().id(), ctx.attack().id());
    }
}

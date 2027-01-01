package com.aimc.gtsrage.mixin;

import com.aimc.gtsrage.tweaks.OwnerlessSpotGoal;
import com.aimc.gtsrage.tweaks.PlayerHuntGoal;
import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.settings.GtsSettings;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


/**
 * Old-port tamed giantess behaviour:
 * - wild: add the independent 320-block PlayerHuntGoal at priority 1;
 * - ownerless tamed: add PlayerHuntGoal + golem/villager SpotGoals (priorities 6/7/8);
 * - ownerless tamed: m_6779_ ignores the owner-spot range check;
 * - ownerless tamed: stayWithOwner() clears ownerSpot and returns without dropping targets.
 */
@Mixin(value = GiantessEntity.class, remap = false)
public abstract class GiantessEntityMixin {
    @Shadow
    private Vec3 ownerSpot;

    @Inject(method = "stayWithOwner", at = @At("HEAD"), cancellable = true)
    private void gtsrage$ownerlessStayWithOwner(CallbackInfo ci) {
        GiantessEntity self = (GiantessEntity) (Object) this;
        if (self.m_269323_() == null) {
            this.ownerSpot = null;
            ci.cancel();
        }
    }

    @Inject(method = "registerWildGoals", at = @At("TAIL"))
    private void gtsrage$addWildPlayerHunt(CallbackInfo ci) {
        GiantessEntity self = (GiantessEntity) (Object) this;
        ((MobAccessor) (Object) this).gtsrage$getTargetSelector().m_25352_(1, new PlayerHuntGoal(self, GtsSettings.HUNT_PLAYERS));
    }

    @Inject(method = "registerTamedGoals", at = @At("TAIL"))
    private void gtsrage$addOwnerlessGoals(CallbackInfo ci) {
        GiantessEntity self = (GiantessEntity) (Object) this;
        ((MobAccessor) (Object) this).gtsrage$getTargetSelector().m_25352_(6, new PlayerHuntGoal(self, GtsSettings.HUNT_PLAYERS, true));
        ((MobAccessor) (Object) this).gtsrage$getTargetSelector().m_25352_(7, new OwnerlessSpotGoal<>(self, AbstractGolem.class, GtsSettings.HUNT_GOLEMS));
        ((MobAccessor) (Object) this).gtsrage$getTargetSelector().m_25352_(8, new OwnerlessSpotGoal<>(self, Villager.class, GtsSettings.HUNT_VILLAGERS));
    }

    @Redirect(
            method = "m_6779_(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/mcreator/gts/entity/GiantessEntity;isNearOwner(Lnet/minecraft/world/entity/LivingEntity;D)Z"
            )
    )
    private boolean gtsrage$ownerlessCanAttack(GiantessEntity self, LivingEntity target, double range) {
        if (self.m_269323_() == null) {
            return true;
        }
        return this.ownerSpot == null || target.m_20182_().m_82557_(this.ownerSpot) <= range * range;
    }
}

package com.aimc.gtsrage.tweaks;

import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.network.GtsModVariables;
import net.mcreator.gts.settings.Setting;
import net.minecraft.world.entity.Entity;

/**
 * Replicates GiantessEntity.mobAggroCondition() plus the ownerless check used by the old
 * 4.2 port, from public APIs only so goals can evaluate it without mixin access.
 */
public final class GoalConditions {
    private GoalConditions() {
    }

    public static boolean ownerlessAggro(GiantessEntity giantess) {
        if (giantess == null) return false;
        if (giantess.m_269323_() != null) return false;
        if (giantess.isResting()) return false;
        if (giantess.core().steeringRider() != null) return false;
        return !GtsModVariables.MapVariables.get(((Entity) giantess).m_9236_()).DisableTamedGiantessMobAggro;
    }

    public static boolean ownerlessHunt(GiantessEntity giantess, Setting setting) {
        return ownerlessAggro(giantess) && setting.enabled(((Entity) giantess).m_9236_());
    }
}

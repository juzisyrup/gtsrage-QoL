package com.aimc.gtsrage.tweaks;

import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.giantess.SpotGoal;
import net.mcreator.gts.settings.Setting;
import net.minecraft.world.entity.LivingEntity;

/**
 * SpotGoal that only runs while the tamed giantess has no owner and mob aggro is enabled,
 * and the given hunting setting is on (golems / villagers).
 */
public class OwnerlessSpotGoal<T extends LivingEntity> extends SpotGoal<T> {
    private final GiantessEntity giantess;
    private final Setting hunt;

    public OwnerlessSpotGoal(GiantessEntity giantess, Class<T> prey, Setting hunt) {
        super(giantess, prey);
        this.giantess = giantess;
        this.hunt = hunt;
    }

    @Override
    public boolean m_8036_() {
        return GoalConditions.ownerlessHunt(this.giantess, this.hunt) && super.m_8036_();
    }

    @Override
    public boolean m_8045_() {
        return GoalConditions.ownerlessHunt(this.giantess, this.hunt) && super.m_8045_();
    }
}

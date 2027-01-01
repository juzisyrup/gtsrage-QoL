package com.aimc.gtsrage.tweaks;

import java.util.EnumSet;
import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.SpotGoal;
import net.mcreator.gts.settings.Setting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * 320-block (horizontal 320, vertical +/-320) player hunt, independent of FOLLOW_RANGE.
 * Used by wild giantesses and by ownerless tamed ones (ownerlessOnly = true).
 */
public class PlayerHuntGoal extends Goal {
    private static final double HORIZONTAL = 320.0;
    private static final double VERTICAL = 320.0;

    private final GtsEntity owner;
    private final PathfinderMob giantess;
    private final Setting setting;
    private final boolean ownerlessOnly;
    private ServerPlayer chosen;

    public PlayerHuntGoal(GtsEntity giantess, Setting setting) {
        this(giantess, setting, false);
    }

    public PlayerHuntGoal(GtsEntity giantess, Setting setting, boolean ownerlessOnly) {
        this.owner = giantess;
        this.giantess = giantess.asMob();
        this.setting = setting;
        this.ownerlessOnly = ownerlessOnly;
        this.m_7021_(EnumSet.of(Goal.Flag.TARGET));
    }

    private boolean allowed() {
        if (!this.ownerlessOnly) return true;
        return this.owner instanceof GiantessEntity g && GoalConditions.ownerlessAggro(g);
    }

    private boolean canTarget(LivingEntity target) {
        if (!target.m_6084_() || !this.giantess.m_6779_(target)) {
            return false;
        }
        double dx = target.m_20185_() - this.giantess.m_20185_();
        double dz = target.m_20189_() - this.giantess.m_20189_();
        double dy = target.m_20186_() - this.giantess.m_20186_();
        if (dx * dx + dz * dz > HORIZONTAL * HORIZONTAL) {
            return false;
        }
        return !(Math.abs(dy) > VERTICAL) && SpotGoal.sees(this.giantess, target);
    }

    @Override
    public boolean m_8036_() {
        if (!this.allowed()) return false;
        if (!this.setting.enabled(this.giantess.m_9236_())) {
            return false;
        }

        LivingEntity current = this.giantess.m_5448_();
        if (current != null && current.m_6084_()) {
            return false;
        }

        if (!(this.giantess.m_9236_() instanceof ServerLevel level)) {
            return false;
        }

        ServerPlayer best = null;
        double bestDistance = Double.MAX_VALUE;

        for (ServerPlayer player : level.m_6907_()) {
            if (this.canTarget(player)) {
                double distance = this.giantess.m_20280_(player);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    best = player;
                }
            }
        }

        this.chosen = best;
        return best != null;
    }

    @Override
    public void m_8056_() {
        if (this.chosen != null) {
            this.giantess.m_6710_(this.chosen);
        }
    }

    @Override
    public boolean m_8045_() {
        LivingEntity target = this.giantess.m_5448_();
        if (target == null || target != this.chosen) {
            return false;
        }
        return this.allowed() && this.setting.enabled(this.giantess.m_9236_()) && this.canTarget(target);
    }

    @Override
    public void m_8041_() {
        if (this.chosen != null && this.giantess.m_5448_() == this.chosen) {
            this.giantess.m_6710_((LivingEntity) null);
        }
        this.chosen = null;
    }
}

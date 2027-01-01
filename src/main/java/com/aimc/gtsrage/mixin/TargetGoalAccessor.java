package com.aimc.gtsrage.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes TargetGoal.mob (f_26135_), declared in TargetGoal, for mixins targeting subclasses
 * such as SpotGoal.
 */
@Mixin(value = TargetGoal.class, remap = false)
public interface TargetGoalAccessor {
    @Accessor("f_26135_")
    Mob gtsrage$getMob();
}

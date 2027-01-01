package com.aimc.gtsrage.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes Mob's goal selectors (f_21345_ / f_21346_), which are declared in Mob and therefore
 * cannot be @Shadow-ed directly from a mixin targeting a Mob subclass.
 */
@Mixin(value = Mob.class, remap = false)
public interface MobAccessor {
    @Accessor("f_21346_")
    GoalSelector gtsrage$getTargetSelector();

    @Accessor("f_21345_")
    GoalSelector gtsrage$getGoalSelector();
}

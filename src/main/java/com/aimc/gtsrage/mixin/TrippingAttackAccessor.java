package com.aimc.gtsrage.mixin;

import net.mcreator.gts.giantess.attack.Hit;
import net.mcreator.gts.giantess.firefly.TrippingAttack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TrippingAttack.class, remap = false)
public interface TrippingAttackAccessor {
    @Accessor("landing")
    Hit gtsrage$getLanding();
}

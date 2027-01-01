package com.aimc.gtsrage.mixin;

import net.mcreator.gts.giantess.attack.AnimatedAttack;
import net.mcreator.gts.giantess.attack.Hit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = AnimatedAttack.class, remap = false)
public interface AnimatedAttackAccessor {
    @Accessor("hit")
    Hit gtsrage$getHit();

    @Accessor("pinDown")
    void gtsrage$setPinDown(boolean value);
}

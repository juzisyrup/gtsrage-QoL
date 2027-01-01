package com.aimc.gtsrage.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class RageKnockbackClient {
    private RageKnockbackClient() {
    }

    public static void apply(double vx, double vy, double vz, boolean overrideY) {
        Minecraft mc = Minecraft.m_91087_();
        Player player = mc.f_91074_;
        if (player == null || !player.m_6084_()) return;
        double y = overrideY ? vy : player.m_20184_().f_82480_;
        player.m_20334_(vx, y, vz);
    }
}

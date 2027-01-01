package com.aimc.gtsrage.rage;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.network.RageNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Splits large melee knockback into several ticks so that every horizontal component stays below
 * the vanilla 3.9 per-axis clamp in ClientboundSetEntityMotionPacket. The direction is preserved
 * and the total horizontal impulse equals the original single-tick knockback.
 */
public final class KnockbackManager {
    private static final double VANILLA_AXIS_LIMIT = 3.9;
    private static final Map<UUID, State> ACTIVE = new HashMap<>();

    private static final class State {
        int ticksLeft;
        final double vx;
        final double vz;
        final double yPerTick;
        final boolean splitY;
        final long startGameTime;

        State(int ticksLeft, double vx, double vz, double yPerTick, boolean splitY, long startGameTime) {
            this.ticksLeft = ticksLeft;
            this.vx = vx;
            this.vz = vz;
            this.yPerTick = yPerTick;
            this.splitY = splitY;
            this.startGameTime = startGameTime;
        }
    }

    private KnockbackManager() {
    }

    /**
     * @return true if the knockback was split into multiple ticks and its velocity packet was sent here.
     */
    public static boolean apply(ServerPlayer player, double x, double y, double z) {
        ACTIVE.remove(player.m_20148_());

        double cap = RageConfig.MAX_KNOCKBACK_PER_TICK.get();
        if (!(cap > 0.0)) cap = 3.5;
        cap = Math.min(cap, VANILLA_AXIS_LIMIT);

        double maxH = Math.max(Math.abs(x), Math.abs(z));
        double absY = Math.abs(y);

        if (!RageConfig.MULTI_TICK_KNOCKBACK.get() || (maxH <= cap && absY <= VANILLA_AXIS_LIMIT)) {
            player.m_20334_(x, y, z);
            return false;
        }

        int nH = maxH > 0.0 ? (int) Math.ceil(maxH / cap) : 1;
        int nY = absY > VANILLA_AXIS_LIMIT ? (int) Math.ceil(absY / VANILLA_AXIS_LIMIT) : 1;
        int n = Math.max(2, Math.max(nH, nY));

        double vx = x / n;
        double vz = z / n;
        boolean splitY = absY > VANILLA_AXIS_LIMIT;
        double yPerTick = splitY ? y / n : 0.0;
        double firstY = splitY ? yPerTick : y;

        player.m_20334_(vx, firstY, vz);
        RageNetwork.sendKnockbackChunk(player, vx, firstY, vz, true);
        ACTIVE.put(player.m_20148_(), new State(n - 1, vx, vz, yPerTick, splitY, player.m_9236_().m_46467_()));
        return true;
    }

    public static void tickPlayer(ServerPlayer player) {
        State state = ACTIVE.get(player.m_20148_());
        if (state == null) return;
        if (!player.m_6084_() || player.m_5833_() || player.m_213877_()) {
            ACTIVE.remove(player.m_20148_());
            return;
        }

        long now = player.m_9236_().m_46467_();
        if (now <= state.startGameTime) return;
        if (state.ticksLeft <= 0) {
            ACTIVE.remove(player.m_20148_());
            return;
        }

        if (state.splitY) {
            player.m_20334_(state.vx, state.yPerTick, state.vz);
        } else {
            Vec3 current = player.m_20184_();
            player.m_20334_(state.vx, current.f_82480_, state.vz);
        }
        RageNetwork.sendKnockbackChunk(player, state.vx, state.splitY ? state.yPerTick : 0.0, state.vz, state.splitY);

        state.ticksLeft--;
        if (state.ticksLeft <= 0) {
            ACTIVE.remove(player.m_20148_());
        }
    }

    public static void clear(ServerPlayer player) {
        if (player != null) {
            ACTIVE.remove(player.m_20148_());
        }
    }
}

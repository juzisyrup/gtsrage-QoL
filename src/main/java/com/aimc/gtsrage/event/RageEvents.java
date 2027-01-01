package com.aimc.gtsrage.event;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.network.RageHudSyncPacket;
import com.aimc.gtsrage.network.RageNetwork;
import com.aimc.gtsrage.rage.KnockbackManager;
import com.aimc.gtsrage.rage.RageManager;
import com.aimc.gtsrage.tweaks.Tweaks;
import net.mcreator.gts.entity.GtsEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class RageEvents {
    private RageEvents() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Tweaks.apply();
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0.0F) return;
        Entity victim = event.getEntity();
        if (!(victim instanceof GtsEntity giantess)) return;
        if (victim.m_9236_().m_5776_()) return;

        Entity attacker = event.getSource().m_7639_();
        if (attacker instanceof Player) {
            RageManager.tryAddPlayerHitRage(giantess);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof GtsEntity giantess)) return;
        if (entity.m_9236_().m_5776_()) return;
        if (entity.f_19797_ % 20 == 0) {
            RageManager.tickPerSecond(giantess);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        KnockbackManager.tickPlayer(player);

        // Sync every 5 ticks (4 times/second) for responsive HUD without network spam
        if (player.f_19797_ % 5 != 0) return;

        if (!RageConfig.HUD_ENABLED.get()) {
            RageNetwork.sendToPlayer(player, RageHudSyncPacket.empty());
            return;
        }

        if (!(player.m_9236_() instanceof ServerLevel serverLevel)) return;

        double maxDist = RageConfig.HUD_RANGE.get();
        GtsEntity nearest = null;
        float nearestDist = Float.MAX_VALUE;

        for (Entity e : serverLevel.m_8583_()) {
            if (!(e instanceof GtsEntity giantess)) continue;
            if (!RageManager.shouldAffect(giantess)) continue;
            float dist = player.m_20270_(e);
            if (dist <= maxDist && dist < nearestDist) {
                nearestDist = dist;
                nearest = giantess;
            }
        }

        if (nearest == null) {
            RageNetwork.sendToPlayer(player, RageHudSyncPacket.empty());
        } else {
            String name = nearest.asMob().m_7755_().getString();
            double rage = RageManager.getRage(nearest);
            double maxRage = RageConfig.MAX_RAGE.get();
            RageNetwork.sendToPlayer(player, new RageHudSyncPacket(true, name, rage, maxRage, nearestDist));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            KnockbackManager.clear(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            KnockbackManager.clear(player);
        }
    }
}

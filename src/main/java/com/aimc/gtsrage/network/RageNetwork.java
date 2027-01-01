package com.aimc.gtsrage.network;

import com.aimc.gtsrage.GtsRageMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class RageNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(GtsRageMod.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static int nextId = 0;

    private RageNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                nextId++,
                RageHudSyncPacket.class,
                RageHudSyncPacket::encode,
                RageHudSyncPacket::decode,
                RageHudSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
        CHANNEL.registerMessage(
                nextId++,
                KnockbackChunkPacket.class,
                KnockbackChunkPacket::encode,
                KnockbackChunkPacket::decode,
                KnockbackChunkPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void sendToPlayer(ServerPlayer player, RageHudSyncPacket packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendKnockbackChunk(ServerPlayer player, double vx, double vy, double vz, boolean overrideY) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new KnockbackChunkPacket(vx, vy, vz, overrideY));
    }
}

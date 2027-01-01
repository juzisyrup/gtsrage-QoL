package com.aimc.gtsrage.network;

import com.aimc.gtsrage.client.RageKnockbackClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sends one horizontal knockback slice to the hit player. When overrideY is false the client keeps
 * its current vertical velocity, so gravity and vertical impulses from other attacks still work.
 */
public final class KnockbackChunkPacket {
    private final double vx;
    private final double vy;
    private final double vz;
    private final boolean overrideY;

    public KnockbackChunkPacket(double vx, double vy, double vz, boolean overrideY) {
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
        this.overrideY = overrideY;
    }

    public static void encode(KnockbackChunkPacket pkt, FriendlyByteBuf buf) {
        buf.writeDouble(pkt.vx);
        buf.writeDouble(pkt.vy);
        buf.writeDouble(pkt.vz);
        buf.writeBoolean(pkt.overrideY);
    }

    public static KnockbackChunkPacket decode(FriendlyByteBuf buf) {
        return new KnockbackChunkPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean());
    }

    public static void handle(KnockbackChunkPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> RageKnockbackClient.apply(pkt.vx, pkt.vy, pkt.vz, pkt.overrideY));
        ctx.setPacketHandled(true);
    }
}

package com.aimc.gtsrage.network;

import com.aimc.gtsrage.client.RageHudData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class RageHudSyncPacket {
    private final boolean hasTarget;
    private final String name;
    private final double rage;
    private final double maxRage;
    private final float distance;

    public RageHudSyncPacket(boolean hasTarget, String name, double rage, double maxRage, float distance) {
        this.hasTarget = hasTarget;
        this.name = name == null ? "" : name;
        this.rage = rage;
        this.maxRage = maxRage;
        this.distance = distance;
    }

    public static RageHudSyncPacket empty() {
        return new RageHudSyncPacket(false, "", 0.0, 100.0, 0.0F);
    }

    public static void encode(RageHudSyncPacket pkt, FriendlyByteBuf buf) {
        buf.writeBoolean(pkt.hasTarget);
        if (pkt.hasTarget) {
            buf.m_130070_(pkt.name);
            buf.writeDouble(pkt.rage);
            buf.writeDouble(pkt.maxRage);
            buf.writeFloat(pkt.distance);
        }
    }

    public static RageHudSyncPacket decode(FriendlyByteBuf buf) {
        boolean hasTarget = buf.readBoolean();
        if (!hasTarget) {
            return empty();
        }
        String name = buf.m_130136_(64);
        double rage = buf.readDouble();
        double maxRage = buf.readDouble();
        float distance = buf.readFloat();
        return new RageHudSyncPacket(true, name, rage, maxRage, distance);
    }

    public static void handle(RageHudSyncPacket pkt, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> RageHudData.update(pkt.hasTarget, pkt.name, pkt.rage, pkt.maxRage, pkt.distance));
        ctx.setPacketHandled(true);
    }
}

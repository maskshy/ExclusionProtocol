/*
 * Stamina Surge - Network Packet for Stamina Refill
 * Fixed: proper static handler, no lambda capture issues
 */
package com.staminasurge.network;

import com.staminasurge.StaminaSurge;
import com.staminasurge.client.ClientExecutor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RefillRequestPacket(int ticks) {
    public static void encode(RefillRequestPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.ticks);
    }

    public static RefillRequestPacket decode(FriendlyByteBuf buf) {
        return new RefillRequestPacket(buf.readVarInt());
    }

    public static void handle(RefillRequestPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            try {
                ClientExecutor.startRefill(msg.ticks);
            } catch (Throwable t) {
                StaminaSurge.LOGGER.warn("[EP] refill packet handling failed: {}", t.toString());
            }
        });
        ctx.setPacketHandled(true);
    }
}
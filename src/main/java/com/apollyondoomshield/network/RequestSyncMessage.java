package com.apollyondoomshield.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class RequestSyncMessage {
    public static void encode(RequestSyncMessage message, FriendlyByteBuf buf) {
    }

    public static RequestSyncMessage decode(FriendlyByteBuf buf) {
        return new RequestSyncMessage();
    }

    public static void handle(RequestSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                NetworkHandler.sendSnapshot(player);
            }
        });
        context.setPacketHandled(true);
    }
}

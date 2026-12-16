package com.apollyondoomshield.network;

import com.apollyondoomshield.data.ProtectionData;
import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SetInertCuriosMessage {
    private final boolean inertCurios;

    public SetInertCuriosMessage(boolean inertCurios) {
        this.inertCurios = inertCurios;
    }

    public static void encode(SetInertCuriosMessage message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.inertCurios);
    }

    public static SetInertCuriosMessage decode(FriendlyByteBuf buf) {
        return new SetInertCuriosMessage(buf.readBoolean());
    }

    public static void handle(SetInertCuriosMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            ProtectionData data = ProtectionData.get(player.server);
            data.setInertCurios(message.inertCurios);
            ProtectionState.set(data.getIds(), data.isInertCurios());
            NetworkHandler.broadcastSnapshot();
        });
        context.setPacketHandled(true);
    }
}

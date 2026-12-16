package com.apollyondoomshield.network;

import com.apollyondoomshield.data.ProtectionData;
import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public final class SetProtectionMessage {
    private final ResourceLocation id;
    private final boolean protect;

    public SetProtectionMessage(ResourceLocation id, boolean protect) {
        this.id = id;
        this.protect = protect;
    }

    public static void encode(SetProtectionMessage message, FriendlyByteBuf buf) {
        buf.writeUtf(message.id.toString());
        buf.writeBoolean(message.protect);
    }

    public static SetProtectionMessage decode(FriendlyByteBuf buf) {
        String idString = buf.readUtf();
        return new SetProtectionMessage(ResourceLocation.tryParse(idString), buf.readBoolean());
    }

    public static void handle(SetProtectionMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || message.id == null) {
                return;
            }
            if (!ForgeRegistries.ITEMS.containsKey(message.id)) {
                NetworkHandler.sendSnapshot(player);
                return;
            }
            ProtectionData data = ProtectionData.get(player.server);
            data.setProtected(message.id, message.protect);
            ProtectionState.set(data.getIds(), data.isInertCurios());
            NetworkHandler.broadcastSnapshot();
        });
        context.setPacketHandled(true);
    }
}

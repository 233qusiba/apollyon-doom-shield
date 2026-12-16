package com.apollyondoomshield.network;

import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

public final class SyncProtectionMessage {
    private final List<ResourceLocation> ids;
    private final boolean inertCurios;

    public SyncProtectionMessage(Collection<ResourceLocation> ids, boolean inertCurios) {
        this.ids = List.copyOf(ids);
        this.inertCurios = inertCurios;
    }

    public static void encode(SyncProtectionMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.ids.size());
        for (ResourceLocation id : message.ids) {
            buf.writeUtf(id.toString());
        }
        buf.writeBoolean(message.inertCurios);
    }

    public static SyncProtectionMessage decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        if (size < 0 || size > 1_000_000) {
            throw new IllegalArgumentException("Invalid protected item list size: " + size);
        }
        List<ResourceLocation> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ResourceLocation id = ResourceLocation.tryParse(buf.readUtf());
            if (id != null) {
                ids.add(id);
            }
        }
        return new SyncProtectionMessage(ids, buf.readBoolean());
    }

    public static void handle(SyncProtectionMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> ProtectionState.set(message.ids, message.inertCurios));
        context.setPacketHandled(true);
    }
}

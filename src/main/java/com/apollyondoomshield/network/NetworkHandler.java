package com.apollyondoomshield.network;

import com.apollyondoomshield.ApollyonDoomShield;
import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class NetworkHandler {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ApollyonDoomShield.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static boolean registered;

    private NetworkHandler() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        CHANNEL.registerMessage(
                0,
                SetProtectionMessage.class,
                SetProtectionMessage::encode,
                SetProtectionMessage::decode,
                SetProtectionMessage::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                1,
                RequestSyncMessage.class,
                RequestSyncMessage::encode,
                RequestSyncMessage::decode,
                RequestSyncMessage::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                2,
                SyncProtectionMessage.class,
                SyncProtectionMessage::encode,
                SyncProtectionMessage::decode,
                SyncProtectionMessage::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
        CHANNEL.registerMessage(
                3,
                SetInertCuriosMessage.class,
                SetInertCuriosMessage::encode,
                SetInertCuriosMessage::decode,
                SetInertCuriosMessage::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
    }

    public static void sendSnapshot(ServerPlayer player) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncProtectionMessage(ProtectionState.getIds(), ProtectionState.isInertCurios())
        );
    }

    public static void broadcastSnapshot() {
        CHANNEL.send(
                PacketDistributor.ALL.noArg(),
                new SyncProtectionMessage(ProtectionState.getIds(), ProtectionState.isInertCurios())
        );
    }

    public static void requestSync() {
        CHANNEL.sendToServer(new RequestSyncMessage());
    }

    public static void setProtection(ResourceLocation id, boolean protect) {
        CHANNEL.sendToServer(new SetProtectionMessage(id, protect));
    }

    public static void setInertCurios(boolean inertCurios) {
        CHANNEL.sendToServer(new SetInertCuriosMessage(inertCurios));
    }
}

package com.apollyondoomshield.event;

import com.apollyondoomshield.ApollyonDoomShield;
import com.apollyondoomshield.compat.InertCurioStateManager;
import com.apollyondoomshield.data.ProtectionData;
import com.apollyondoomshield.data.ProtectionState;
import com.apollyondoomshield.network.NetworkHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ApollyonDoomShield.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerEvents {
    private ServerEvents() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ProtectionData data = ProtectionData.get(event.getServer());
        ProtectionState.set(data.getIds(), data.isInertCurios());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ProtectionState.clear();
        InertCurioStateManager.clearAll();
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            NetworkHandler.sendSnapshot(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        InertCurioStateManager.clear(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            InertCurioStateManager.tickServer(player);
        }
    }
}

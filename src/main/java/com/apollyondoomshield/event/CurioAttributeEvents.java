package com.apollyondoomshield.event;

import com.apollyondoomshield.ApollyonDoomShield;
import com.apollyondoomshield.compat.InertCurios;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

/**
 * Removes attribute modifiers from curios that are being kept but treated as
 * not worn during the Doom phase.
 */
@Mod.EventBusSubscriber(modid = ApollyonDoomShield.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CurioAttributeEvents {
    private CurioAttributeEvents() {
    }

    @SubscribeEvent
    public static void onCurioAttributeModifiers(CurioAttributeModifierEvent event) {
        SlotContext context = event.getSlotContext();
        if (context != null && InertCurios.shouldDisableFor(context.entity(), event.getItemStack())) {
            event.clearModifiers();
        }
    }
}

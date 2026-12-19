package com.apollyondoomshield.event;

import com.apollyondoomshield.ApollyonDoomShield;
import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.util.ArrayList;

/**
 * Removes non-slot attribute modifiers from curios that are being kept but
 * treated as not worn during the Doom phase.
 * <p>
 * Curios slot modifiers ({@link SlotAttribute}) are whitelisted and left in
 * place, so retained slot-increasing curios keep their extra slots. Direct
 * changes made through
 * {@code ICuriosItemHandler#addTransientSlotModifiers} and
 * {@code #addPermanentSlotModifiers} do not pass through this event and are
 * likewise not removed here.
 */
@Mod.EventBusSubscriber(modid = ApollyonDoomShield.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CurioAttributeEvents {
    private CurioAttributeEvents() {
    }

    @SubscribeEvent
    public static void onCurioAttributeModifiers(CurioAttributeModifierEvent event) {
        if (InertCurios.isFilterBypassed()) {
            return;
        }
        SlotContext context = event.getSlotContext();
        if (context != null && InertCurios.shouldDisableFor(context.entity(), event.getItemStack())) {
            for (Attribute attribute : new ArrayList<>(event.getModifiers().keySet())) {
                if (!(attribute instanceof SlotAttribute)) {
                    event.removeAttribute(attribute);
                }
            }
        }
    }
}

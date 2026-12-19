package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep the Sea-in-a-Bottle extra slots while the bottle is inert. Its other
 * bonuses already go through the filtered Curios lookups.
 */
@Pseudo
@Mixin(targets = "com.thelongtravail.abyss.SeaBottle", remap = false)
public abstract class TheLongTravailSeaBottleMixin {
    @Inject(
            method = "tick(Lnet/minecraftforge/event/TickEvent$PlayerTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$tick(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            Item bottle = CuriosCompatUtil.item("the_long_travail", "sea_in_a_bottle").orElse(null);
            if (bottle != null && CuriosCompatUtil.hasInertCurio(player, bottle)) {
                ci.cancel();
            }
        }
    }
}

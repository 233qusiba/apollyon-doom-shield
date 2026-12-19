package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Traveler Hat grants one extra head slot from its tick handler. When the
 * hat is inert that slot increase must stay, so do not let the handler shrink
 * the head slot while the inert hat is still present.
 */
@Pseudo
@Mixin(targets = "com.hengx.enigmaticenhance.TravelerHatHandler", remap = false)
public abstract class EnigmaticTravelerHatMixin {
    @Inject(
            method = "removeBonusHeadSlot(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$keepHeadSlot(Player player, CallbackInfo ci) {
        Item hat = CuriosCompatUtil.item("enigmaticenhance", "traveler_hat").orElse(null);
        if (hat != null && CuriosCompatUtil.hasInertCurio(player, hat)) {
            ci.cancel();
        }
    }
}

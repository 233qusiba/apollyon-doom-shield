package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep the Long Travail diary's extra Curios slots while the diary itself is
 * retained-but-inert. The slots are a slot increase, not a special ability.
 */
@Pseudo
@Mixin(targets = "com.thelongtravail.runtime.player.TravailPlayerMaintenance", remap = false)
public abstract class TheLongTravailMaintenanceMixin {
    @Inject(
            method = "removeExtraSlots(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$removeExtraSlots(ServerPlayer player, CallbackInfo ci) {
        Item diary = CuriosCompatUtil.item("the_long_travail", "the_long_travail").orElse(null);
        if (diary != null && CuriosCompatUtil.hasInertCurio(player, diary)) {
            ci.cancel();
        }
    }
}

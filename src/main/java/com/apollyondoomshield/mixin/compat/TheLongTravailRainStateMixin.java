package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The Long Travail's Tokaido presence check walks the raw Curios slots. Use
 * Curios' filtered lookup so an inert Tokaido no longer counts as equipped.
 */
@Pseudo
@Mixin(targets = "com.thelongtravail.abyss.rain.RainState", remap = false)
public abstract class TheLongTravailRainStateMixin {
    @Inject(
            method = "equipped(Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$equipped(Player player, CallbackInfoReturnable<Boolean> cir) {
        Item tokaido = CuriosCompatUtil.item("the_long_travail", "tokaido").orElse(null);
        if (tokaido == null) {
            cir.setReturnValue(false);
            return;
        }
        cir.setReturnValue(CuriosApi.getCuriosHelper().findFirstCurio(player, tokaido).isPresent());
    }
}

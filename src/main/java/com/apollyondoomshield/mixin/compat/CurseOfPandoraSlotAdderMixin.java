package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CursePandoraCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SlotAdder tokens keep their extra slots through periodic curio ticks. While
 * the owning curse curio is inert, defer the expiry-time removal instead of
 * shrinking the Curios slot count.
 */
@Pseudo
@Mixin(targets = "dev.xkmc.curseofpandora.content.complex.SlotAdder", remap = false)
public abstract class CurseOfPandoraSlotAdderMixin {
    @Inject(
            method = "removeImpl(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$removeImpl(Player player, CallbackInfo ci) {
        if (CursePandoraCompat.deferRemoval(player, this)) {
            ci.cancel();
        }
    }
}

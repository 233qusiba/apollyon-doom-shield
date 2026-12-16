package com.apollyondoomshield.mixin;

import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Treats items in this mod's live list as whitelisted by RevelationFix.
 * The target method is used for equipment/curio confiscation and for the
 * client-side Doom tooltip, so one injection covers all of them.
 */
@Pseudo
@Mixin(targets = "com.mega.revelationfix.common.config.CommonConfig")
public abstract class CommonConfigMixin {
    @Inject(
            method = "inWhitelist(Lnet/minecraft/world/item/Item;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void apollyonDoomShield$inWhitelist(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (ProtectionState.isProtected(item)) {
            cir.setReturnValue(true);
        }
    }
}

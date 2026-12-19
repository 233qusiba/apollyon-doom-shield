package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.BlessingCompat;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Blessing of Pandora builds its active blessing mask by scanning the raw
 * Curios inventory. Hide inert blessings without touching the separate slot
 * count update performed by the original method.
 */
@Pseudo
@Mixin(targets = "com.blessingofpandora.BlessingBenefits", remap = false)
public abstract class BlessingBenefitsMixin {
    @Inject(
            method = "equippedMask(Lnet/minecraft/world/entity/LivingEntity;Z)I",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterEquippedMask(
            LivingEntity wearer,
            boolean updateSlots,
            CallbackInfoReturnable<Integer> cir
    ) {
        Integer original = cir.getReturnValue();
        if (original != null) {
            cir.setReturnValue(BlessingCompat.filteredEquippedMask(wearer, original));
        }
    }
}

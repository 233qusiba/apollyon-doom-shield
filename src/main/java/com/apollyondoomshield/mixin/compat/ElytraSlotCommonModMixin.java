package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Elytra Slot's canFly() path scans the raw Curios stacks through its platform
 * service instead of using findFirstCurio. Correct its result when the only
 * flyable elytra is an inert one.
 * <p>
 * This targets ElytraSlotCommonMod rather than ForgeElytraPlatform on purpose.
 * Elytra Slot's own mixin plugin initializes the platform service during mixin
 * preparation, so third-party mixins that target ForgeElytraPlatform are
 * rejected with "target was loaded too early" before the game can start.
 */
@Pseudo
@Mixin(targets = "com.illusivesoulworks.elytraslot.ElytraSlotCommonMod", remap = false)
public abstract class ElytraSlotCommonModMixin {
    @Inject(
            method = "canFly(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterCanFly(
            LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!Boolean.TRUE.equals(cir.getReturnValue()) || entity == null) {
            return;
        }

        final boolean[] inertElytra = {false};
        final boolean[] activeElytra = {false};
        CuriosCompatUtil.forEachRawCurio(entity, (identifier, index, stack, handler) -> {
            if (stack.isEmpty() || !stack.canElytraFly(entity)) {
                return false;
            }
            if (InertCurios.shouldDisableFor(entity, stack)) {
                inertElytra[0] = true;
                return false;
            }
            activeElytra[0] = true;
            return true;
        });

        if (inertElytra[0] && !activeElytra[0]) {
            cir.setReturnValue(false);
        }
    }
}

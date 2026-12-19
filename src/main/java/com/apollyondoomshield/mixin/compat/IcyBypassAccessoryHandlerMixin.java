package com.apollyondoomshield.mixin.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Icy L2Hostility Small Extra checks its bypass accessories through
 * getEquippedCurios(); use the filtered Curios lookup instead.
 */
@Pseudo
@Mixin(targets = "com.icyl2extra.event.BypassAccessoryHandler", remap = false)
public abstract class IcyBypassAccessoryHandlerMixin {
    @Inject(
            method = "hasCurioEquipped(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$hasCurioEquipped(
            LivingEntity entity,
            Item item,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (entity == null || entity.level().isClientSide) {
            cir.setReturnValue(false);
            return;
        }
        cir.setReturnValue(CuriosApi.getCuriosHelper().findFirstCurio(entity, item).isPresent());
    }
}

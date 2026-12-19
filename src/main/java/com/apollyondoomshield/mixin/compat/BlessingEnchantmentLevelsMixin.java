package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Blessing of Pandora counts enchantments on worn curios directly. Skip inert
 * curios in that count.
 */
@Pseudo
@Mixin(targets = "com.blessingofpandora.BlessingEnchantmentLevels", remap = false)
public abstract class BlessingEnchantmentLevelsMixin {
    private static final ThreadLocal<LivingEntity> CURRENT_WEARER = new ThreadLocal<>();

    @Inject(
            method = "total(Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$beforeTotal(LivingEntity wearer, CallbackInfo ci) {
        CURRENT_WEARER.set(wearer);
    }

    @Inject(
            method = "total(Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$afterTotal(LivingEntity wearer, CallbackInfo ci) {
        CURRENT_WEARER.remove();
    }

    @Redirect(
            method = "total(Lnet/minecraft/world/entity/LivingEntity;)I",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false,
            require = 0
    )
    private static ItemStack apollyonDoomShield$filterEnchantmentStack(IDynamicStackHandler handler, int index) {
        ItemStack stack = handler.getStackInSlot(index);
        LivingEntity wearer = CURRENT_WEARER.get();
        return wearer != null && InertCurios.shouldDisableFor(wearer, stack) ? ItemStack.EMPTY : stack;
    }
}

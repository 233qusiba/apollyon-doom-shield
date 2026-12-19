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

import java.util.function.Predicate;

/**
 * Blessing of Pandora's WornPandoraSlot scans the real Curios stacks for both
 * direct curios and charms nested inside a Pandora holder. Skip an inert
 * top-level holder entirely, including its nested charms.
 */
@Pseudo
@Mixin(targets = "com.blessingofpandora.WornPandoraSlot", remap = false)
public abstract class WornPandoraSlotMixin {
    private static final ThreadLocal<LivingEntity> CURRENT_WEARER = new ThreadLocal<>();

    @Inject(
            method = "find(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Lcom/blessingofpandora/WornPandoraSlot;",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$beforeFind(LivingEntity wearer, Predicate<ItemStack> matches, CallbackInfo ci) {
        CURRENT_WEARER.set(wearer);
    }

    @Inject(
            method = "find(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Lcom/blessingofpandora/WornPandoraSlot;",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$afterFind(LivingEntity wearer, Predicate<ItemStack> matches, CallbackInfo ci) {
        CURRENT_WEARER.remove();
    }

    @Redirect(
            method = "find(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)Lcom/blessingofpandora/WornPandoraSlot;",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false,
            require = 0
    )
    private static ItemStack apollyonDoomShield$filterOuterStack(IDynamicStackHandler handler, int index) {
        ItemStack stack = handler.getStackInSlot(index);
        LivingEntity wearer = CURRENT_WEARER.get();
        return wearer != null && InertCurios.shouldDisableFor(wearer, stack) ? ItemStack.EMPTY : stack;
    }
}

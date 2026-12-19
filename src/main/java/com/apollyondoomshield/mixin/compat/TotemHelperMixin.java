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
 * L2 Damage Tracker's totem lookup iterates the real Curios stacks directly.
 * Curse of Pandora and Celestial Artifacts both expose L2Totem curios through
 * this path, so inert stacks must be skipped here as well.
 */
@Pseudo
@Mixin(targets = "dev.xkmc.l2damagetracker.contents.curios.TotemHelper", remap = false)
public abstract class TotemHelperMixin {
    private static final ThreadLocal<LivingEntity> CURRENT_ENTITY = new ThreadLocal<>();

    @Inject(
            method = "curioTotemSlots(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/List;)V",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$beforeTotemSlots(LivingEntity entity, java.util.List<?> list, CallbackInfo ci) {
        CURRENT_ENTITY.set(entity);
    }

    @Inject(
            method = "curioTotemSlots(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/List;)V",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$afterTotemSlots(LivingEntity entity, java.util.List<?> list, CallbackInfo ci) {
        CURRENT_ENTITY.remove();
    }

    @Redirect(
            method = "curioTotemSlots(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/List;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false,
            require = 0
    )
    private static ItemStack apollyonDoomShield$filterTotemStack(IDynamicStackHandler handler, int index) {
        ItemStack stack = handler.getStackInSlot(index);
        LivingEntity entity = CURRENT_ENTITY.get();
        return entity != null && InertCurios.shouldDisableFor(entity, stack) ? ItemStack.EMPTY : stack;
    }
}

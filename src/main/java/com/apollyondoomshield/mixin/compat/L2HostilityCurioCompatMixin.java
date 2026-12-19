package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Predicate;

/**
 * L2 Hostility reads Curios directly in several event-driven effects. Make
 * those direct scans ignore retained-but-inert curios too.
 */
@Pseudo
@Mixin(targets = "dev.xkmc.l2hostility.compat.curios.CurioCompat", remap = false)
public abstract class L2HostilityCurioCompatMixin {
    @Inject(
            method = "hasItemImpl(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$hasItemImpl(
            LivingEntity player,
            Item item,
            CallbackInfoReturnable<Boolean> cir
    ) {
        cir.setReturnValue(CuriosCompatUtil.hasActiveCurio(player, item));
    }

    @Inject(
            method = "getItemImpl(Ljava/util/List;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Predicate;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$getItemImpl(
            List<ItemStack> list,
            LivingEntity player,
            Predicate<ItemStack> predicate,
            CallbackInfo ci
    ) {
        CuriosCompatUtil.collectActiveCurios(player, predicate, list);
        ci.cancel();
    }
}

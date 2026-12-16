package com.apollyondoomshield.mixin;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * findEquippedCurio has its own iteration over the Curios inventory rather than
 * going through the inventory's find methods, so it needs the same filtering.
 */
@Mixin(targets = "top.theillusivec4.curios.common.CuriosHelper")
public abstract class CurioFindEquippedFilterMixin {
    @Inject(
            method = "findEquippedCurio(Ljava/util/function/Predicate;Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindEquippedCurio(
            Predicate<ItemStack> predicate,
            LivingEntity entity,
            CallbackInfoReturnable<Optional<ImmutableTriple<String, Integer, ItemStack>>> cir
    ) {
        Optional<ImmutableTriple<String, Integer, ItemStack>> result = cir.getReturnValue();
        if (result != null && result.isPresent()
                && InertCurios.shouldDisableFor(entity, result.get().getRight())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}

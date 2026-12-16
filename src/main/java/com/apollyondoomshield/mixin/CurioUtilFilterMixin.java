package com.apollyondoomshield.mixin;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.Map;

/**
 * Covers Curios' utility hooks that answer vanilla-like questions such as
 * "can this entity walk on powder snow" and "can this entity pacify piglins".
 */
@Mixin(targets = "top.theillusivec4.curios.mixin.CuriosUtilMixinHooks")
public abstract class CurioUtilFilterMixin {
    @Inject(
            method = "lambda$canWalkOnPowderSnow$2(Ljava/util/Map$Entry;Lnet/minecraft/world/entity/LivingEntity;ILnet/minecraft/core/NonNullList;Ltop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Boolean;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterPowderSnow(
            Map.Entry<?, ?> entry,
            LivingEntity entity,
            int index,
            NonNullList<?> renders,
            ICurio curio,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (InertCurios.shouldDisableFor(entity, curio.getStack())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "lambda$canNeutralizePiglins$0(Ljava/util/Map$Entry;Lnet/minecraft/world/entity/LivingEntity;ILnet/minecraft/core/NonNullList;Ltop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Boolean;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterPiglinNeutral(
            Map.Entry<?, ?> entry,
            LivingEntity entity,
            int index,
            NonNullList<?> renders,
            ICurio curio,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (InertCurios.shouldDisableFor(entity, curio.getStack())) {
            cir.setReturnValue(false);
        }
    }
}

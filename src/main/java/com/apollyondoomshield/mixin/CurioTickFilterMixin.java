package com.apollyondoomshield.mixin;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

/**
 * Skips the per-tick and animation callbacks of curios that are being kept
 * but treated as not worn.
 */
@Mixin(targets = "top.theillusivec4.curios.common.event.CuriosEventHandler")
public abstract class CurioTickFilterMixin {
    @Inject(
            method = "lambda$tick$29(Ltop/theillusivec4/curios/api/SlotContext;Ltop/theillusivec4/curios/api/type/capability/ICurio;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$skipCurioTick(SlotContext slotContext, ICurio curio, CallbackInfo ci) {
        if (InertCurios.shouldDisableFor(slotContext.entity(), curio.getStack())) {
            ci.cancel();
        }
    }

    @Inject(
            method = "lambda$tick$30(Ljava/lang/String;ILnet/minecraft/world/entity/LivingEntity;Ltop/theillusivec4/curios/api/type/capability/ICurio;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$skipCurioAnimate(
            String identifier,
            int index,
            LivingEntity entity,
            ICurio curio,
            CallbackInfo ci
    ) {
        if (InertCurios.shouldDisableFor(entity, curio.getStack())) {
            ci.cancel();
        }
    }
}

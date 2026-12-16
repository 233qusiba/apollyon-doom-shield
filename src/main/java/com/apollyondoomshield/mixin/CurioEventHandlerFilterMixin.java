package com.apollyondoomshield.mixin;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.EnderManAngerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.Map;

/**
 * Covers Curios' built-in event callbacks for ender masks and block-break
 * fortune. Looting bonuses are covered by the inventory wrapper mixin.
 */
@Mixin(targets = "top.theillusivec4.curios.common.event.CuriosEventHandler")
public abstract class CurioEventHandlerFilterMixin {
    @Inject(
            method = "lambda$enderManAnger$27(Ljava/util/Map$Entry;Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/core/NonNullList;Lnet/minecraftforge/event/entity/living/EnderManAngerEvent;Ltop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Boolean;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterEnderMask(
            Map.Entry<?, ?> entry,
            Player player,
            int index,
            NonNullList<?> renders,
            EnderManAngerEvent event,
            ICurio curio,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (InertCurios.shouldDisableFor(player, curio.getStack())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "lambda$onBreakBlock$25(Ltop/theillusivec4/curios/api/SlotContext;Ltop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Integer;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$filterBlockFortune(
            SlotContext slotContext,
            ICurio curio,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (InertCurios.shouldDisableFor(slotContext.entity(), curio.getStack())) {
            cir.setReturnValue(0);
        }
    }
}

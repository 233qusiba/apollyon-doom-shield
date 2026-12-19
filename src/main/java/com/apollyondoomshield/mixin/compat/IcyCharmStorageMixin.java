package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.IcyCompat;
import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;

/**
 * Icy L2Hostility Small Extra scans the equipped-curios item handler directly
 * to find its loot-collecting charms. Skip inert charms in that scan.
 */
@Pseudo
@Mixin(targets = "com.icyl2extra.util.CharmStorage", remap = false)
public abstract class IcyCharmStorageMixin {
    @Inject(
            method = "findEquippedCharms(Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$findEquippedCharms(
            LivingEntity entity,
            CallbackInfoReturnable<List<ItemStack>> cir
    ) {
        List<ItemStack> result = new ArrayList<>();
        if (entity == null || entity.level().isClientSide) {
            cir.setReturnValue(result);
            return;
        }
        CuriosApi.getCuriosHelper().getEquippedCurios(entity).ifPresent(slots -> {
            for (int i = 0; i < slots.getSlots(); i++) {
                ItemStack stack = slots.getStackInSlot(i);
                if (IcyCompat.isLootingCharm(stack) && !InertCurios.shouldDisableFor(entity, stack)) {
                    result.add(stack);
                }
            }
        });
        cir.setReturnValue(result);
    }
}

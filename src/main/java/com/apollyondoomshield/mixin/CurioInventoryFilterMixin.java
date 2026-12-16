package com.apollyondoomshield.mixin;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.capability.ICurio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Makes retained-but-inert curios invisible to Curios' normal "find" lookup
 * methods. This is what makes Goety/RevelationFix ability checks and most Curios
 * item checks behave as if those curios were not equipped.
 */
@Mixin(targets = "top.theillusivec4.curios.common.capability.CurioInventoryCapability$CurioInventoryWrapper")
public abstract class CurioInventoryFilterMixin {
    @Inject(
            method = "findFirstCurio(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindFirstCurio(Item item, CallbackInfoReturnable<Optional<SlotResult>> cir) {
        cir.setReturnValue(apollyonDoomShield$filterOptional(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "findFirstCurio(Ljava/util/function/Predicate;)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindFirstCurio(
            Predicate<ItemStack> predicate,
            CallbackInfoReturnable<Optional<SlotResult>> cir
    ) {
        cir.setReturnValue(apollyonDoomShield$filterOptional(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "findCurios(Lnet/minecraft/world/item/Item;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindCurios(Item item, CallbackInfoReturnable<List<SlotResult>> cir) {
        cir.setReturnValue(apollyonDoomShield$filterList(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "findCurios(Ljava/util/function/Predicate;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindCurios(
            Predicate<ItemStack> predicate,
            CallbackInfoReturnable<List<SlotResult>> cir
    ) {
        cir.setReturnValue(apollyonDoomShield$filterList(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "findCurios([Ljava/lang/String;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindCurios(String[] slots, CallbackInfoReturnable<List<SlotResult>> cir) {
        cir.setReturnValue(apollyonDoomShield$filterList(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "findCurio(Ljava/lang/String;I)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFindCurio(
            String identifier,
            int index,
            CallbackInfoReturnable<Optional<SlotResult>> cir
    ) {
        cir.setReturnValue(apollyonDoomShield$filterOptional(this.apollyonDoomShield$getWearer(), cir.getReturnValue()));
    }

    @Inject(
            method = "lambda$getFortuneLevel$6(Ljava/util/Map$Entry;ILnet/minecraft/world/level/storage/loot/LootContext;Ltop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Integer;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterFortuneBonus(
            Map.Entry<?, ?> entry,
            int index,
            LootContext lootContext,
            ICurio curio,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (InertCurios.shouldDisableFor(this.apollyonDoomShield$getWearer(), curio.getStack())) {
            cir.setReturnValue(0);
        }
    }

    @Inject(
            method = "lambda$getLootingLevel$7(Ljava/util/Map$Entry;ILnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/LivingEntity;ILtop/theillusivec4/curios/api/type/capability/ICurio;)Ljava/lang/Integer;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void apollyonDoomShield$filterLootingBonus(
            Map.Entry<?, ?> entry,
            int slotIndex,
            DamageSource damageSource,
            LivingEntity entity,
            int lootingLevel,
            ICurio curio,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (InertCurios.shouldDisableFor(this.apollyonDoomShield$getWearer(), curio.getStack())) {
            cir.setReturnValue(0);
        }
    }

    private LivingEntity apollyonDoomShield$getWearer() {
        return ((ICuriosItemHandler) (Object) this).getWearer();
    }

    private Optional<SlotResult> apollyonDoomShield$filterOptional(
            LivingEntity wearer,
            Optional<SlotResult> result
    ) {
        if (result == null || !result.isPresent()) {
            return result;
        }
        SlotResult slotResult = result.get();
        if (InertCurios.shouldDisableFor(wearer, slotResult.stack())) {
            return Optional.empty();
        }
        return result;
    }

    private List<SlotResult> apollyonDoomShield$filterList(LivingEntity wearer, List<SlotResult> results) {
        if (results == null || results.isEmpty()) {
            return results;
        }
        List<SlotResult> filtered = null;
        for (int i = 0; i < results.size(); i++) {
            SlotResult slotResult = results.get(i);
            if (InertCurios.shouldDisableFor(wearer, slotResult.stack())) {
                if (filtered == null) {
                    filtered = new ArrayList<>(results.size() - 1);
                    filtered.addAll(results.subList(0, i));
                }
            } else if (filtered != null) {
                filtered.add(slotResult);
            }
        }
        return filtered == null ? results : filtered;
    }
}

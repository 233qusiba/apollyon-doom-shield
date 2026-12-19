package com.apollyondoomshield.compat;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Small Curios API helpers shared by the compatibility mixins. They all work
 * from the real inventory slots and only hide items that are currently inert.
 */
public final class CuriosCompatUtil {
    @FunctionalInterface
    public interface RawCurioVisitor {
        /**
         * @return true to stop iterating
         */
        boolean visit(String identifier, int index, ItemStack stack, ICurioStacksHandler handler);
    }

    private CuriosCompatUtil() {
    }

    public static Optional<ICuriosItemHandler> getInventory(LivingEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }
        try {
            return CuriosApi.getCuriosInventory(entity).resolve();
        } catch (Throwable ignored) {
            return Optional.empty();
        }
    }

    public static void forEachRawCurio(LivingEntity entity, RawCurioVisitor visitor) {
        Optional<ICuriosItemHandler> optional = getInventory(entity);
        if (optional.isEmpty()) {
            return;
        }
        for (Map.Entry<String, ICurioStacksHandler> entry : optional.get().getCurios().entrySet()) {
            ICurioStacksHandler handler = entry.getValue();
            IDynamicStackHandler stacks = handler.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                if (visitor.visit(entry.getKey(), i, stacks.getStackInSlot(i), handler)) {
                    return;
                }
            }
        }
    }

    public static boolean hasActiveCurio(LivingEntity entity, Item item) {
        if (item == null) {
            return false;
        }
        final boolean[] found = {false};
        forEachRawCurio(entity, (identifier, index, stack, handler) -> {
            if (!stack.isEmpty() && stack.is(item) && !InertCurios.shouldDisableFor(entity, stack)) {
                found[0] = true;
                return true;
            }
            return false;
        });
        return found[0];
    }

    public static boolean hasInertCurio(LivingEntity entity, Item item) {
        if (item == null) {
            return false;
        }
        final boolean[] found = {false};
        forEachRawCurio(entity, (identifier, index, stack, handler) -> {
            if (!stack.isEmpty() && stack.is(item) && InertCurios.shouldDisableFor(entity, stack)) {
                found[0] = true;
                return true;
            }
            return false;
        });
        return found[0];
    }

    public static void collectActiveCurios(LivingEntity entity, Predicate<ItemStack> predicate, List<ItemStack> out) {
        forEachRawCurio(entity, (identifier, index, stack, handler) -> {
            if (!stack.isEmpty() && predicate.test(stack) && !InertCurios.shouldDisableFor(entity, stack)) {
                out.add(stack);
            }
            return false;
        });
    }

    public static Optional<Item> item(String namespace, String path) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(namespace, path));
        return Optional.ofNullable(item);
    }

    public static boolean isNamespace(ItemStack stack, String namespace) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return id != null && namespace.equals(id.getNamespace());
    }

    public static Multimap<Attribute, AttributeModifier> rawAttributeModifiers(SlotContext context, ItemStack stack) {
        UUID uuid = CuriosApi.getSlotUuid(context);
        return InertCurios.withFilterBypassed(() -> CuriosApi.getAttributeModifiers(context, uuid, stack));
    }

    public static Multimap<Attribute, AttributeModifier> withoutSlotAttributes(
            Multimap<Attribute, AttributeModifier> source
    ) {
        Multimap<Attribute, AttributeModifier> result = LinkedHashMultimap.create();
        for (Map.Entry<Attribute, AttributeModifier> entry : source.entries()) {
            if (!(entry.getKey() instanceof SlotAttribute)) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    public static void removeNonSlotCurioAttributes(Player player, SlotContext context, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return;
        }
        Multimap<Attribute, AttributeModifier> modifiers =
                withoutSlotAttributes(rawAttributeModifiers(context, stack));
        if (!modifiers.isEmpty()) {
            player.getAttributes().removeAttributeModifiers(modifiers);
        }
    }

    public static void restoreNonSlotCurioAttributes(Player player, SlotContext context, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) {
            return;
        }
        Multimap<Attribute, AttributeModifier> modifiers =
                withoutSlotAttributes(rawAttributeModifiers(context, stack));
        if (!modifiers.isEmpty()) {
            player.getAttributes().addTransientAttributeModifiers(modifiers);
        }
    }

    public static void callCurioUnequip(SlotContext context, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CuriosApi.getCurio(stack).resolve().ifPresent(curio -> curio.onUnequip(context, ItemStack.EMPTY));
    }

    public static void callCurioEquip(SlotContext context, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        CuriosApi.getCurio(stack).resolve().ifPresent(curio -> curio.onEquip(context, ItemStack.EMPTY));
    }

    /**
     * These two mods attach some of their effects outside Curios' attribute
     * modifier event, so they need their own equip/unequip callbacks when the
     * inert state changes around an item that is still in its slot.
     */
    public static boolean needsEquipCallbacks(ItemStack stack) {
        return isNamespace(stack, "artifacts") || isNamespace(stack, "l2artifacts");
    }
}

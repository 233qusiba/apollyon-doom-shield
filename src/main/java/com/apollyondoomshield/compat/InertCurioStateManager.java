package com.apollyondoomshield.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Curios only rebuilds an item's attribute modifiers when its stack changes.
 * When the inert state changes (Doom starts/ends, the toggle changes, or a
 * protected item is added/removed) the stack itself normally does not change,
 * so this manager applies and removes the Curios attribute modifiers itself.
 * <p>
 * Slot attributes ({@code SlotAttribute}) are intentionally left alone, as are
 * the direct slot modifiers stored on Curios stack handlers. Only the ordinary
 * attributes are removed while an item is inert.
 */
public final class InertCurioStateManager {
    private static final Map<Player, Map<SlotKey, TrackedStack>> STATES = new WeakHashMap<>();

    private InertCurioStateManager() {
    }

    public static void tickServer(ServerPlayer player) {
        Map<SlotKey, TrackedStack> tracked = STATES.get(player);
        if (tracked == null) {
            tracked = new HashMap<>();
        }
        final Map<SlotKey, TrackedStack> state = tracked;
        final Set<SlotKey> seen = new HashSet<>();
        final boolean[] changed = {false};

        CuriosCompatUtil.forEachRawCurio(player, (identifier, index, stack, handler) -> {
            SlotKey key = new SlotKey(identifier, index);
            seen.add(key);
            TrackedStack previous = state.get(key);
            boolean inert = !stack.isEmpty() && InertCurios.shouldDisableFor(player, stack);

            if (inert) {
                if (previous == null || !ItemStack.matches(previous.stack, stack)) {
                    SlotContext context = context(identifier, index, player, handler);
                    CuriosCompatUtil.removeNonSlotCurioAttributes(player, context, stack);
                    if (CuriosCompatUtil.needsEquipCallbacks(stack)) {
                        CuriosCompatUtil.callCurioUnequip(context, stack);
                    }
                    state.put(key, new TrackedStack(stack.copy()));
                    changed[0] = true;
                }
            } else if (previous != null) {
                if (ItemStack.matches(previous.stack, stack)) {
                    SlotContext context = context(identifier, index, player, handler);
                    CuriosCompatUtil.restoreNonSlotCurioAttributes(player, context, stack);
                    if (CuriosCompatUtil.needsEquipCallbacks(stack)) {
                        CuriosCompatUtil.callCurioEquip(context, stack);
                    }
                }
                state.remove(key);
                changed[0] = true;
            }
            return false;
        });

        if (state.keySet().removeIf(key -> !seen.contains(key))) {
            changed[0] = true;
        }
        if (changed[0]) {
            TltCompat.forgetCarrying(player);
        }
        CursePandoraCompat.tick(player);
        if (state.isEmpty()) {
            STATES.remove(player);
        } else {
            STATES.put(player, state);
        }
    }

    private static SlotContext context(
            String identifier,
            int index,
            Player player,
            ICurioStacksHandler handler
    ) {
        boolean visible = handler.getRenders().size() > index && handler.getRenders().get(index);
        return new SlotContext(identifier, player, index, false, visible);
    }

    public static void clear(Player player) {
        if (player != null) {
            STATES.remove(player);
            CursePandoraCompat.clear(player);
        }
    }

    public static void clearAll() {
        STATES.clear();
        CursePandoraCompat.clearAll();
    }

    private record SlotKey(String identifier, int index) {
    }

    private record TrackedStack(ItemStack stack) {
    }
}

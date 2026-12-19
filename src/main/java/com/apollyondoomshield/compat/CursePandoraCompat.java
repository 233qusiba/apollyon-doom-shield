package com.apollyondoomshield.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Curse of Pandora adds some Curios slots through short-lived ticking tokens.
 * Because inert curios no longer tick, those tokens would normally expire and
 * remove their slot modifiers. Keep the modifiers while the corresponding item
 * is still retained-but-inert, and remove them once the item is really gone.
 */
public final class CursePandoraCompat {
    private static final Map<Player, Map<Object, Item>> DEFERRED = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> BYPASS = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private CursePandoraCompat() {
    }

    /**
     * @return true when the caller should cancel the token's removal
     */
    public static boolean deferRemoval(Player player, Object slotAdder) {
        if (player == null || player.level().isClientSide || BYPASS.get()) {
            return false;
        }
        String name = adderName(slotAdder);
        if (name == null) {
            return false;
        }
        Item item = itemForAdderName(name);
        if (item == null || !CuriosCompatUtil.hasInertCurio(player, item)) {
            return false;
        }
        DEFERRED.computeIfAbsent(player, key -> new IdentityHashMap<>()).put(slotAdder, item);
        return true;
    }

    public static void tick(Player player) {
        if (player == null || player.level().isClientSide) {
            return;
        }
        Map<Object, Item> deferred = DEFERRED.get(player);
        if (deferred == null || deferred.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Object, Item>> iterator = deferred.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Object, Item> entry = iterator.next();
            if (CuriosCompatUtil.hasInertCurio(player, entry.getValue())) {
                continue;
            }
            if (!CuriosCompatUtil.hasActiveCurio(player, entry.getValue())) {
                remove(entry.getKey(), player);
            }
            iterator.remove();
        }
        if (deferred.isEmpty()) {
            DEFERRED.remove(player);
        }
    }

    private static void remove(Object slotAdder, Player player) {
        boolean previous = BYPASS.get();
        BYPASS.set(Boolean.TRUE);
        try {
            slotAdder.getClass().getMethod("removeImpl", Player.class).invoke(slotAdder, player);
        } catch (Throwable ignored) {
        } finally {
            BYPASS.set(previous);
        }
    }

    private static String adderName(Object slotAdder) {
        try {
            return (String) slotAdder.getClass().getMethod("name").invoke(slotAdder);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Item itemForAdderName(String name) {
        String path = name.endsWith("_bonus") ? name.substring(0, name.length() - "_bonus".length()) : name;
        return CuriosCompatUtil.item("curseofpandora", path).orElse(null);
    }

    public static void clear(Player player) {
        if (player != null) {
            DEFERRED.remove(player);
        }
    }

    public static void clearAll() {
        DEFERRED.clear();
    }
}

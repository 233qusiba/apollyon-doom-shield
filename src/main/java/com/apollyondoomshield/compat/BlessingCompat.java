package com.apollyondoomshield.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;

/**
 * Reflection based access to Blessing of Pandora's own blessing lookup. The
 * mod is an optional runtime dependency, so no direct class references are
 * used here.
 */
public final class BlessingCompat {
    private static final Method USABLE_BLESSING =
            declaredMethod("com.blessingofpandora.BlessingNbt", "getUsableBlessing",
                    ItemStack.class, LivingEntity.class);
    private static final Method SHARED_MASK =
            publicMethod("com.blessingofpandora.compat.love.LoveSharing", "blessingMask",
                    LivingEntity.class);

    private BlessingCompat() {
    }

    private static Method declaredMethod(String className, String name, Class<?>... args) {
        try {
            Class<?> type = Class.forName(className, false, BlessingCompat.class.getClassLoader());
            Method method = type.getDeclaredMethod(name, args);
            method.setAccessible(true);
            return method;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method publicMethod(String className, String name, Class<?>... args) {
        try {
            Class<?> type = Class.forName(className, false, BlessingCompat.class.getClassLoader());
            return type.getMethod(name, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Recomputes the active blessing bit mask while skipping inert curios.
     * Returns the original mask unchanged when there is nothing inert or when
     * the optional mod's lookup cannot be resolved.
     */
    public static int filteredEquippedMask(LivingEntity wearer, int originalMask) {
        if (!(wearer instanceof Player) || !wearer.isAlive()
                || USABLE_BLESSING == null || SHARED_MASK == null) {
            return originalMask;
        }

        final int shared;
        try {
            shared = (Integer) SHARED_MASK.invoke(null, wearer);
        } catch (Throwable ignored) {
            return originalMask;
        }

        final int[] mask = {shared};
        final boolean[] inertSeen = {false};
        final boolean[] failed = {false};

        CuriosCompatUtil.forEachRawCurio(wearer, (identifier, index, stack, handler) -> {
            if (stack.isEmpty()) {
                return false;
            }
            if (InertCurios.shouldDisableFor(wearer, stack)) {
                inertSeen[0] = true;
                return false;
            }
            try {
                Object definition = USABLE_BLESSING.invoke(null, stack, wearer);
                if (definition instanceof Enum<?> enumValue) {
                    mask[0] |= 1 << enumValue.ordinal();
                }
            } catch (Throwable ignored) {
                failed[0] = true;
                return true;
            }
            return false;
        });

        return failed[0] || !inertSeen[0] ? originalMask : mask[0];
    }
}

package com.apollyondoomshield.compat;

import net.minecraft.world.item.ItemStack;

/**
 * Class-name based compatibility for Icy L2Hostility Small Extra without a
 * compile-time dependency on its optional target mods.
 */
public final class IcyCompat {
    private static final Class<?> LOOTING_CHARM = resolve("dev.xkmc.l2hostility.content.item.curio.misc.LootingCharm");

    private IcyCompat() {
    }

    private static Class<?> resolve(String name) {
        try {
            return Class.forName(name, false, IcyCompat.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isLootingCharm(ItemStack stack) {
        return stack != null && !stack.isEmpty()
                && LOOTING_CHARM != null && LOOTING_CHARM.isInstance(stack.getItem());
    }
}

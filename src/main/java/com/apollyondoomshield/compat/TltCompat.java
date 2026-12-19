package com.apollyondoomshield.compat;

import net.minecraft.server.level.ServerPlayer;

import java.lang.reflect.Method;

/**
 * Optional hooks into The Long Travail's cached "carrying" lookup.
 */
public final class TltCompat {
    private static final Method FORGET = resolveForget();

    private TltCompat() {
    }

    private static Method resolveForget() {
        try {
            Class<?> api = Class.forName(
                    "com.thelongtravail.api.CarryingApi",
                    false,
                    TltCompat.class.getClassLoader()
            );
            return api.getMethod("forget", ServerPlayer.class);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void forgetCarrying(ServerPlayer player) {
        if (FORGET == null || player == null) {
            return;
        }
        try {
            FORGET.invoke(null, player);
        } catch (Throwable ignored) {
        }
    }
}

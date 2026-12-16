package com.apollyondoomshield.compat;

import com.apollyondoomshield.ApollyonDoomShield;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Reflection access to the small amount of RevelationFix state this add-on needs.
 * Reflection keeps the build independent from the target mod's inner jar while
 * still using the target mod's own whitelist and Doom-state checks.
 */
public final class RevelationCompat {
    private static final AtomicBoolean WARNED = new AtomicBoolean();
    private static final Method IN_WHITELIST;
    private static final Method IS_IN_DOOM;

    static {
        Method inWhitelist = null;
        Method isInDoom = null;
        try {
            Class<?> config = loadClass("com.mega.revelationfix.common.config.CommonConfig");
            inWhitelist = config.getMethod("inWhitelist", Item.class);
        } catch (Throwable throwable) {
            warn("Unable to locate RevelationFix's item whitelist check", throwable);
        }
        try {
            Class<?> executor = loadClass("com.mega.revelationfix.common.apollyon.common.PlayerTickrateExecutor");
            isInDoom = executor.getMethod("isInDoom", Player.class);
        } catch (Throwable throwable) {
            warn("Unable to locate RevelationFix's Doom state check", throwable);
        }
        IN_WHITELIST = inWhitelist;
        IS_IN_DOOM = isInDoom;
    }

    private RevelationCompat() {
    }

    private static Class<?> loadClass(String name) throws ClassNotFoundException {
        ClassLoader ownLoader = RevelationCompat.class.getClassLoader();
        try {
            return Class.forName(name, false, ownLoader);
        } catch (ClassNotFoundException notFound) {
            ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
            if (contextLoader != null && contextLoader != ownLoader) {
                return Class.forName(name, false, contextLoader);
            }
            throw notFound;
        }
    }

    public static boolean isWhitelisted(Item item) {
        if (item == null || IN_WHITELIST == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(IN_WHITELIST.invoke(null, item));
        } catch (Throwable throwable) {
            warn("RevelationFix whitelist check failed", throwable);
            return false;
        }
    }

    public static boolean isInDoom(Player player) {
        if (player == null || IS_IN_DOOM == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(IS_IN_DOOM.invoke(null, player));
        } catch (Throwable throwable) {
            warn("RevelationFix Doom state check failed", throwable);
            return false;
        }
    }

    private static void warn(String message, Throwable throwable) {
        if (WARNED.compareAndSet(false, true)) {
            ApollyonDoomShield.LOGGER.warn("{} (the inert-curio feature will be inactive)", message, throwable);
        }
    }
}

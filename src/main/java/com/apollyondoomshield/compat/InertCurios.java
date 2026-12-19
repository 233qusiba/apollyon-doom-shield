package com.apollyondoomshield.compat;

import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/**
 * Decides whether a curio that is currently worn should behave as if it were
 * not worn during the Apollyon Doom phase.
 */
public final class InertCurios {
    private static final ThreadLocal<Boolean> CHECKING_DOOM = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Map<Player, DoomState>> DOOM_CACHE =
            ThreadLocal.withInitial(WeakHashMap::new);
    private static final ThreadLocal<Integer> FILTER_BYPASS_DEPTH = ThreadLocal.withInitial(() -> 0);

    private InertCurios() {
    }

    public static boolean shouldDisableFor(LivingEntity entity, ItemStack stack) {
        if (!ProtectionState.isInertCurios() || CHECKING_DOOM.get()) {
            return false;
        }
        if (!(entity instanceof Player player) || stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (ProtectionState.isProtected(item)) {
            return false;
        }
        if (!isInDoom(player)) {
            return false;
        }
        return !RevelationCompat.isWhitelisted(item);
    }

    /**
     * Allows internal compatibility code to read an item's unfiltered Curios
     * attribute modifiers while the normal inert filter is active.
     */
    public static <T> T withFilterBypassed(Supplier<T> supplier) {
        int depth = FILTER_BYPASS_DEPTH.get();
        FILTER_BYPASS_DEPTH.set(depth + 1);
        try {
            return supplier.get();
        } finally {
            if (depth == 0) {
                FILTER_BYPASS_DEPTH.remove();
            } else {
                FILTER_BYPASS_DEPTH.set(depth);
            }
        }
    }

    public static boolean isFilterBypassed() {
        return FILTER_BYPASS_DEPTH.get() > 0;
    }

    private static boolean isInDoom(Player player) {
        ResourceKey<Level> dimension = player.level().dimension();
        long gameTime = player.level().getGameTime();
        Map<Player, DoomState> cache = DOOM_CACHE.get();
        DoomState cached = cache.get(player);
        if (cached != null && cached.dimension.equals(dimension) && cached.gameTime == gameTime) {
            return cached.inDoom;
        }

        boolean previous = CHECKING_DOOM.get();
        CHECKING_DOOM.set(Boolean.TRUE);
        boolean inDoom;
        try {
            // RevelationFix's check asks Goety whether the player wears its Doom-immune halo.
            // That lookup must not recursively pass through this filter again.
            inDoom = RevelationCompat.isInDoom(player);
        } finally {
            CHECKING_DOOM.set(previous);
        }
        cache.put(player, new DoomState(dimension, gameTime, inDoom));
        return inDoom;
    }

    private static final class DoomState {
        private final ResourceKey<Level> dimension;
        private final long gameTime;
        private final boolean inDoom;

        private DoomState(ResourceKey<Level> dimension, long gameTime, boolean inDoom) {
            this.dimension = dimension;
            this.gameTime = gameTime;
            this.inDoom = inDoom;
        }
    }
}

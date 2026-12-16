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

/**
 * Decides whether a curio that is currently worn should behave as if it were
 * not worn during the Apollyon Doom phase.
 */
public final class InertCurios {
    private static final ThreadLocal<Boolean> CHECKING_DOOM = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Map<Player, DoomState>> DOOM_CACHE =
            ThreadLocal.withInitial(WeakHashMap::new);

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

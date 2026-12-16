package com.apollyondoomshield.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Runtime snapshot of the current world's protection list.
 * The server is authoritative; the client receives the same list through
 * {@code SyncProtectionMessage}. In singleplayer both sides share the JVM.
 */
public final class ProtectionState {
    private static volatile Set<ResourceLocation> protectedIds = Collections.emptySet();
    private static volatile Set<Item> protectedItems = Collections.emptySet();
    private static volatile boolean inertCurios;
    private static final AtomicLong VERSION = new AtomicLong();

    private ProtectionState() {
    }

    public static Set<ResourceLocation> getIds() {
        return protectedIds;
    }

    public static boolean containsId(ResourceLocation id) {
        return id != null && protectedIds.contains(id);
    }

    public static boolean isProtected(Item item) {
        return item != null && protectedItems.contains(item);
    }

    public static long getVersion() {
        return VERSION.get();
    }

    public static boolean isInertCurios() {
        return inertCurios;
    }

    public static void set(Collection<ResourceLocation> ids, boolean inertCurios) {
        Set<ResourceLocation> idCopy = ids.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
        Set<Item> items = new HashSet<>();
        for (ResourceLocation id : idCopy) {
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item != null) {
                items.add(item);
            }
        }
        protectedItems = Set.copyOf(items);
        protectedIds = idCopy;
        ProtectionState.inertCurios = inertCurios;
        VERSION.incrementAndGet();
    }

    public static void clear() {
        protectedIds = Collections.emptySet();
        protectedItems = Collections.emptySet();
        inertCurios = false;
        VERSION.incrementAndGet();
    }
}

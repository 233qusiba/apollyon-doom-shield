package com.apollyondoomshield.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Per-world persisted set of item IDs that are protected from Apollyon.
 */
public final class ProtectionData extends SavedData {
    public static final String FILE_NAME = "apollyon_doom_shield";
    private static final String TAG_ITEMS = "ProtectedItems";
    private static final String TAG_INERT_CURIOS = "InertCurios";

    private final Set<ResourceLocation> ids = new LinkedHashSet<>();
    private boolean inertCurios;

    public Set<ResourceLocation> getIds() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(ids));
    }

    public void setProtected(ResourceLocation id, boolean protect) {
        if (id == null) {
            return;
        }
        boolean changed = protect ? ids.add(id) : ids.remove(id);
        if (changed) {
            setDirty();
        }
    }

    public boolean isInertCurios() {
        return inertCurios;
    }

    public void setInertCurios(boolean inertCurios) {
        if (this.inertCurios != inertCurios) {
            this.inertCurios = inertCurios;
            setDirty();
        }
    }

    public static ProtectionData get(MinecraftServer server) {
        return server.overworld()
                .getDataStorage()
                .computeIfAbsent(ProtectionData::load, ProtectionData::new, FILE_NAME);
    }

    public static ProtectionData load(CompoundTag tag) {
        ProtectionData data = new ProtectionData();
        ListTag list = tag.getList(TAG_ITEMS, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                data.ids.add(id);
            }
        }
        data.inertCurios = tag.getBoolean(TAG_INERT_CURIOS);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        ids.stream()
                .map(ResourceLocation::toString)
                .sorted()
                .forEach(id -> list.add(StringTag.valueOf(id)));
        tag.put(TAG_ITEMS, list);
        tag.putBoolean(TAG_INERT_CURIOS, inertCurios);
        return tag;
    }
}

package dev.everysnow;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Saved with the world so snow weather survives a restart. */
public class SnowData extends SavedData {
    public boolean active;
    public int previousHeight = 1;

    public static SnowData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(SnowData::load, SnowData::new, "everysnow");
    }

    private static SnowData load(CompoundTag tag) {
        SnowData data = new SnowData();
        data.active = tag.getBoolean("active");
        data.previousHeight = tag.getInt("previousHeight");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("active", active);
        tag.putInt("previousHeight", previousHeight);
        return tag;
    }
}

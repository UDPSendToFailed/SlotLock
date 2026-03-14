package com.udpsendtofailed.slotlock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public final class SlotLockManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("SlotLock");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("slotlock.json");
    private static final Type SET_TYPE = new TypeToken<HashSet<Integer>>() {}.getType();

    private static final SlotLockManager INSTANCE = new SlotLockManager();

    private final Set<Integer> lockedSlots = new HashSet<>();

    private SlotLockManager() {}

    public static SlotLockManager getInstance() {
        return INSTANCE;
    }

    public boolean isLocked(int slotIndex) {
        return lockedSlots.contains(slotIndex);
    }

    public void toggle(int slotIndex) {
        if (!lockedSlots.remove(slotIndex)) {
            lockedSlots.add(slotIndex);
        }
        save();
    }

    public void load() {
        if (!Files.exists(CONFIG_PATH)) return;
        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Set<Integer> loaded = GSON.fromJson(reader, SET_TYPE);
            if (loaded != null) {
                lockedSlots.clear();
                lockedSlots.addAll(loaded);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load locked slots", e);
        }
    }

    private void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(lockedSlots, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to save locked slots", e);
        }
    }
}

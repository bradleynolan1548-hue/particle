package com.particlecontrol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class PCConfig {
    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 5.0f;
    public static final float DEFAULT_SCALE = 0.5f;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("particlecontrol.json");
    private static PCConfig instance;

    /** Master switch. false = every particle is hidden. */
    public boolean allParticles = true;
    /** Per-particle on/off. Missing = on. */
    public Map<String, Boolean> enabled = new HashMap<>();
    /** Per-particle size multiplier. Missing = 0.5. */
    public Map<String, Float> sizes = new HashMap<>();

    public static PCConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static PCConfig load() {
        if (Files.exists(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                PCConfig loaded = GSON.fromJson(reader, PCConfig.class);
                if (loaded != null) {
                    if (loaded.enabled == null) loaded.enabled = new HashMap<>();
                    if (loaded.sizes == null) loaded.sizes = new HashMap<>();
                    return loaded;
                }
            } catch (Exception e) {
                System.err.println("[ParticleControl] Could not read config, using defaults: " + e);
            }
        }
        return new PCConfig();
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            System.err.println("[ParticleControl] Could not save config: " + e);
        }
    }

    public boolean isEnabled(String id) {
        Boolean value = enabled.get(id);
        return value == null || value;
    }

    public void setEnabled(String id, boolean value) {
        enabled.put(id, value);
    }

    public float getScale(String id) {
        Float value = sizes.get(id);
        if (value == null) return DEFAULT_SCALE;
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
    }

    public void setScale(String id, float value) {
        sizes.put(id, Math.max(MIN_SCALE, Math.min(MAX_SCALE, value)));
    }

    public void resetAll() {
        allParticles = true;
        enabled.clear();
        sizes.clear();
    }
}

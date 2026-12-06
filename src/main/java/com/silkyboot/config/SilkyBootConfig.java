package com.silkyboot.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SilkyBootConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("SilkyBoot");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("silkyboot.json");

    public boolean enabled = true;
    public int maxBackgroundThreads = defaultBackgroundThreads();
    public int workerThreadPriority = 2;
    public int ioThreadPriority = 2;
    public int bootMainThreadPriority = 4;
    public int inGameMainThreadPriority = Thread.NORM_PRIORITY;
    public int bootTunerDurationSeconds = 45;
    public int pollIntervalMs = 100;
    public boolean logSummary = true;

    private static int defaultBackgroundThreads() {
        int cores = Runtime.getRuntime().availableProcessors();
        if (cores <= 2) {
            return 1;
        }
        return Math.max(1, cores / 2);
    }

    public void clamp() {
        int maxCores = Math.max(1, Runtime.getRuntime().availableProcessors());
        maxBackgroundThreads = Math.max(1, Math.min(maxBackgroundThreads, maxCores));
        workerThreadPriority = clampPriority(workerThreadPriority);
        ioThreadPriority = clampPriority(ioThreadPriority);
        bootMainThreadPriority = clampPriority(bootMainThreadPriority);
        inGameMainThreadPriority = clampPriority(inGameMainThreadPriority);
        bootTunerDurationSeconds = Math.max(5, Math.min(bootTunerDurationSeconds, 300));
        pollIntervalMs = Math.max(25, Math.min(pollIntervalMs, 1000));
    }

    private static int clampPriority(int value) {
        return Math.max(Thread.MIN_PRIORITY, Math.min(Thread.MAX_PRIORITY, value));
    }

    public static SilkyBootConfig loadOrCreate() {
        SilkyBootConfig config = new SilkyBootConfig();
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                SilkyBootConfig loaded = GSON.fromJson(reader, SilkyBootConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read silkyboot.json, using defaults", e);
            }
        }
        config.clamp();
        save(config);
        return config;
    }

    private static void save(SilkyBootConfig config) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write silkyboot.json", e);
        }
    }
}

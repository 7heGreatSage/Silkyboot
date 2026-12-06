package com.silkyboot;

import com.silkyboot.config.SilkyBootConfig;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SilkyBootPreLaunch implements PreLaunchEntrypoint {
    private static final Logger LOGGER = LoggerFactory.getLogger("SilkyBoot");
    private static SilkyBootConfig config;
    private static ThreadPriorityTuner tuner;

    @Override
    public void onPreLaunch() {
        config = SilkyBootConfig.loadOrCreate();
        if (!config.enabled) {
            LOGGER.info("SilkyBoot is disabled in silkyboot.json.");
            return;
        }

        if (System.getProperty("max.bg.threads") == null) {
            System.setProperty("max.bg.threads", String.valueOf(config.maxBackgroundThreads));
        }

        try {
            Thread.currentThread().setPriority(config.bootMainThreadPriority);
        } catch (SecurityException ignored) {
        }

        tuner = new ThreadPriorityTuner(config);
        tuner.start();

        if (config.logSummary) {
            LOGGER.info(
                    "SilkyBoot active: max.bg.threads={}, workerPriority={}, ioPriority={}, bootMainPriority={}",
                    System.getProperty("max.bg.threads"),
                    config.workerThreadPriority,
                    config.ioThreadPriority,
                    config.bootMainThreadPriority
            );
        }
    }

    public static SilkyBootConfig getConfig() {
        return config;
    }

    public static ThreadPriorityTuner getTuner() {
        return tuner;
    }
}

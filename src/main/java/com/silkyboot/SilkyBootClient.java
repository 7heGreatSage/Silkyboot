package com.silkyboot;

import com.silkyboot.config.SilkyBootConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SilkyBootClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("SilkyBoot");

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            SilkyBootConfig config = SilkyBootPreLaunch.getConfig();
            if (config != null && config.enabled) {
                try {
                    Thread.currentThread().setPriority(config.inGameMainThreadPriority);
                } catch (SecurityException ignored) {
                }
                ThreadPriorityTuner tuner = SilkyBootPreLaunch.getTuner();
                if (tuner != null) {
                    tuner.markClientStarted();
                }
                if (config.logSummary) {
                    LOGGER.info(
                            "SilkyBoot restored Render thread priority to {} after startup.",
                            config.inGameMainThreadPriority
                    );
                }
            }
        });
    }
}

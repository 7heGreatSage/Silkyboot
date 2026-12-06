package com.silkyboot;

import com.silkyboot.config.SilkyBootConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public final class ThreadPriorityTuner implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger("SilkyBoot");

    private final SilkyBootConfig config;
    private final long startTimeMs;
    private volatile long clientStartedAtMs = -1L;
    private volatile boolean stopped = false;

    public ThreadPriorityTuner(SilkyBootConfig config) {
        this.config = config;
        this.startTimeMs = System.currentTimeMillis();
    }

    public void start() {
        Thread tunerThread = new Thread(this, "SilkyBoot-Tuner");
        tunerThread.setDaemon(true);
        tunerThread.setPriority(Thread.MIN_PRIORITY);
        tunerThread.start();
    }

    public void markClientStarted() {
        if (this.clientStartedAtMs < 0L) {
            this.clientStartedAtMs = System.currentTimeMillis();
        }
    }

    public void stop() {
        this.stopped = true;
    }

    @Override
    public void run() {
        ThreadGroup rootGroup = findRootThreadGroup();
        Set<Long> tunedThreadIds = new HashSet<>();
        Thread[] buffer = new Thread[128];

        while (!stopped) {
            long now = System.currentTimeMillis();
            if (now - startTimeMs >= config.bootTunerDurationSeconds * 1000L) {
                break;
            }
            if (clientStartedAtMs > 0L && (now - clientStartedAtMs) >= 5000L) {
                break;
            }

            int activeEstimate = rootGroup.activeCount();
            if (activeEstimate + 32 > buffer.length) {
                buffer = new Thread[activeEstimate + 64];
            }

            int count = rootGroup.enumerate(buffer, true);
            for (int i = 0; i < count; i++) {
                Thread t = buffer[i];
                buffer[i] = null;
                if (t == null || !t.isAlive()) {
                    continue;
                }
                long id = t.threadId();
                if (tunedThreadIds.contains(id)) {
                    continue;
                }

                String name = t.getName();
                int targetPriority = resolveTargetPriority(name);
                if (targetPriority > 0) {
                    if (t.getPriority() != targetPriority) {
                        try {
                            t.setPriority(targetPriority);
                        } catch (SecurityException ignored) {
                        }
                    }
                    tunedThreadIds.add(id);
                }
            }

            try {
                Thread.sleep(config.pollIntervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        if (config.logSummary) {
            LOGGER.info("SilkyBoot boot tuner finished (adjusted {} worker threads).", tunedThreadIds.size());
        }
    }

    private int resolveTargetPriority(String name) {
        if (name == null) {
            return -1;
        }
        if (name.startsWith("Worker-Main-")
                || name.startsWith("Worker-Bootstrap-")
                || name.startsWith("Datafixer")) {
            return config.workerThreadPriority;
        }
        if (name.startsWith("IO-Worker-")
                || name.startsWith("Download-")
                || name.startsWith("Server-Worker-")) {
            return config.ioThreadPriority;
        }
        return -1;
    }

    private static ThreadGroup findRootThreadGroup() {
        ThreadGroup group = Thread.currentThread().getThreadGroup();
        while (group.getParent() != null) {
            group = group.getParent();
        }
        return group;
    }
}

package com.smoothresources.smoothdowndetector.hytale;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.util.Config;
import com.smoothresources.smoothdowndetector.core.keepalive.KeepaliveSender;
import com.smoothresources.smoothdowndetector.hytale.config.SmoothDownDetectorConfig;
import okhttp3.OkHttpClient;
import org.jetbrains.annotations.NotNull;

public final class SmoothDownDetector extends JavaPlugin {

    private final Config<SmoothDownDetectorConfig> config;
    private boolean stopKeepaliveThread;

    public SmoothDownDetector(@NotNull JavaPluginInit init) {
        super(init);
        this.stopKeepaliveThread = false;
        this.config = withConfig(SmoothDownDetectorConfig.CODEC);
    }

    @Override
    protected void setup() {
        config.save();
    }

    @Override
    protected void start() {
        SmoothDownDetectorConfig detectorConfig = config.get();

        Thread keepaliveThread = new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            String keepaliveURL = detectorConfig.getKeepaliveURL();
            String keepaliveServerId = detectorConfig.getServerId();
            int keepaliveInterval = detectorConfig.getInterval() * 1000;

            while (true) {
                if (stopKeepaliveThread) {
                    System.out.println("Stop sending keepalive");
                    break;
                }

                Universe universe = Universe.get();
                World defaultWorld = universe.getDefaultWorld();
                if (defaultWorld != null) {
                    KeepaliveSender.sendKeepalive(client, keepaliveURL, keepaliveServerId, null);
                }

                try {
                    Thread.sleep(keepaliveInterval);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });
        keepaliveThread.start();
    }

    @Override
    protected void shutdown() {
        System.out.println("Shutdown");
        stopKeepaliveThread = true;
    }
}
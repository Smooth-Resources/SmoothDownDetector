package com.smoothresources.smoothdowndetector.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.core.keepalive.KeepaliveSender;
import com.smoothresources.smoothdowndetector.velocity.command.SmoothDownDetectorCommand;
import com.smoothresources.smoothdowndetector.velocity.log.WrappedLogger;
import okhttp3.OkHttpClient;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.time.Duration;

@Plugin(
        id = "smoothdowndetector",
        name = "SmoothDownDetector",
        version = "1.0-SNAPSHOT"
)
public class SmoothDownDetector {

    @Inject
    private Logger logger;
    @Inject @DataDirectory
    private Path path;
    @Inject
    private ProxyServer proxyServer;
    private static YAMLFile config;
    private static YAMLFile messages;


    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        config = new YAMLFile(this, "config", ".yml", path);
        messages = new YAMLFile(this, "messages", ".yml", path);

        proxyServer.getCommandManager().register("smoothdowndetector-velocity", new SmoothDownDetectorCommand(), "sdd-v");

        OkHttpClient client = new OkHttpClient();
        int keepaliveInterval = config.get("keepalive", "interval").getInt(2);

        proxyServer.getScheduler().buildTask(this, () -> {
            String keepaliveURL = config.get("keepalive", "url").getString();
            String keepaliveServerId = config.get("keepalive", "server-id").getString();

            java.util.logging.Logger javaLogger = new WrappedLogger(logger);
            KeepaliveSender.sendKeepalive(client, keepaliveURL, keepaliveServerId, javaLogger);
        }).repeat(Duration.ofSeconds(keepaliveInterval)).schedule();
    }

    public static YAMLFile getConfigFile() {
        return config;
    }

    public static YAMLFile getMessagesFile() {
        return messages;
    }
}

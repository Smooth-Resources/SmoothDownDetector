package net.smoothplugins.smoothdowndetector.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;
import net.smoothplugins.smoothdowndetector.core.keepalive.KeepaliveSender;
import net.smoothplugins.smoothdowndetector.velocity.command.SmoothDownDetectorCommand;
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

        proxyServer.getCommandManager().register("smooth-down-detector-velocity", new SmoothDownDetectorCommand(), "sdd-v");
        //getCommand("smooth-down-detector-paper").setExecutor(new SmoothDownDetectorCommand());

        OkHttpClient client = new OkHttpClient();
        String keepaliveURL = config.get("keepalive", "url").getString();
        String keepaliveServerId = config.get("keepalive", "server-id").getString();
        int keepaliveInterval = config.get("keepalive", "interval").getInt(2);

        proxyServer.getScheduler().buildTask(this, () -> {
            KeepaliveSender.sendKeepalive(client, keepaliveURL, keepaliveServerId);
        }).repeat(Duration.ofSeconds(keepaliveInterval)).schedule();
    }

    public static YAMLFile getConfigFile() {
        return config;
    }

    public static YAMLFile getMessagesFile() {
        return messages;
    }
}

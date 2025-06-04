package com.smoothresources.smoothdowndetector.bungeecord;

import net.md_5.bungee.api.plugin.Plugin;
import com.smoothresources.smoothdowndetector.bungeecord.command.SmoothDownDetectorCommand;
import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.core.keepalive.KeepaliveSender;
import okhttp3.OkHttpClient;
import org.spongepowered.configurate.ConfigurateException;

import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

public final class SmoothDownDetector extends Plugin {

    private static YAMLFile config;
    private static YAMLFile messages;

    @Override
    public void onEnable() {
        // Plugin startup logic
        Path path = this.getDataFolder().toPath();
        config = new YAMLFile(this, "config", ".yml", path);
        messages = new YAMLFile(this, "messages", ".yml", path);

        getProxy().getPluginManager().registerCommand(this, new SmoothDownDetectorCommand("smoothdowndetector-bungeecord", "sdd-b"));

        OkHttpClient client = new OkHttpClient();
        System.out.println("OkHTTP Package: " + ConfigurateException.class);
        System.out.println("OkHTTP Package: " + ConfigurateException.class.getPackageName());
        int keepaliveInterval = config.get("keepalive", "interval").getInt(2);

        getProxy().getScheduler().schedule(this, () -> {
            String keepaliveURL = config.get("keepalive", "url").getString();
            String keepaliveServerId = config.get("keepalive", "server-id").getString();
            KeepaliveSender.sendKeepalive(client, keepaliveURL, keepaliveServerId, getLogger());
        }, 0, keepaliveInterval, TimeUnit.SECONDS);
    }

    public static YAMLFile getConfigFile() {
        return config;
    }

    public static YAMLFile getMessagesFile() {
        return messages;
    }
}

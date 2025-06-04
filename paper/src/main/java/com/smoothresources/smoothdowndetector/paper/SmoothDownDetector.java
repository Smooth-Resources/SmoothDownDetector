package com.smoothresources.smoothdowndetector.paper;

import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.core.keepalive.KeepaliveSender;
import com.smoothresources.smoothdowndetector.paper.command.SmoothDownDetectorCommand;
import okhttp3.OkHttpClient;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;

public final class SmoothDownDetector extends JavaPlugin {

    private static YAMLFile config;
    private static YAMLFile messages;

    @Override
    public void onEnable() {
        // Plugin startup logic
        Path path = this.getDataFolder().toPath();
        config = new YAMLFile(this, "config", ".yml", path);
        messages = new YAMLFile(this, "messages", ".yml", path);

        getCommand("smoothdowndetector-paper").setExecutor(new SmoothDownDetectorCommand());

        OkHttpClient client = new OkHttpClient();
        String keepaliveURL = config.get("keepalive", "url").getString();
        String keepaliveServerId = config.get("keepalive", "server-id").getString();
        int keepaliveInterval = config.get("keepalive", "interval").getInt(2);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            KeepaliveSender.sendKeepalive(client, keepaliveURL, keepaliveServerId, getLogger());
        }, 0, 20L * keepaliveInterval);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    public static YAMLFile getConfigFile() {
        return config;
    }

    public static YAMLFile getMessagesFile() {
        return messages;
    }
}

package com.smoothresources.smoothdowndetector.keepalive.discord;

import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import org.spongepowered.configurate.ConfigurationNode;

import java.awt.*;
import java.io.IOException;

public class DiscordWebhookSender {

    public static void sendServerDownNotification(YAMLFile config, ConfigurationNode serverNode) throws IOException {
        String url = config.get("discord-webhook", "url").getString();
        String username = config.get("discord-webhook", "username").getString();
        String title = config.get("discord-webhook", "title").getString();
        int red = config.get("discord-webhook", "color", "red").getInt();
        int green = config.get("discord-webhook", "color", "green").getInt();
        int blue = config.get("discord-webhook", "color", "blue").getInt();
        String serverDisplayName = serverNode.node("webhook-display-name").getString("");
        String serverFieldName = config.get("discord-webhook", "fields", "server", "name").getString("");
        String serverFieldValue = config.get("discord-webhook", "fields", "server", "value").getString("");
        String serverFieldContent = config.get("discord-webhook", "description").getString("");

        serverFieldValue = serverFieldValue.replace("%serverDisplayName%", serverDisplayName);
        serverFieldContent = serverFieldContent.replace("%serverDisplayName%", serverDisplayName);

        DiscordWebhook webHook = new DiscordWebhook(url);
        webHook.setUsername(username);
        webHook.setTts(false);
        webHook.addEmbed(new DiscordWebhook.EmbedObject()
                .setTitle(title)
                .setColor(new Color(
                        red,
                        green,
                        blue
                ))
                .addField(serverFieldName, serverFieldValue, true)
                .setDescription(serverFieldContent)
        );

        webHook.execute();
    }
}
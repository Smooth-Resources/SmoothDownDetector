package com.smoothresources.smoothdowndetector.keepalive;

import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.core.pterodactyl.PterodactylSender;
import com.smoothresources.smoothdowndetector.keepalive.discord.DiscordWebhookSender;
import okhttp3.OkHttpClient;
import org.spongepowered.configurate.ConfigurationNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;

@Service
public class KeepaliveService {

    private final HashMap<String, LocalDateTime> lastKeepalive = new HashMap<>();
    private final OkHttpClient client = new OkHttpClient();

    public void keepalive(String keepaliveServerId) {
        YAMLFile config = SmoothDownDetectorApp.getConfig();

        if (config.get("debug").getBoolean()) {
            System.out.println("Validating keepalive from server: " + keepaliveServerId);
        }

        List<String> keepaliveServerIds = config.get("servers").childrenMap().keySet()
                .stream()
                .map(section -> config.get("servers", section, "keepalive-server-id").getString())
                .toList();

        if (!keepaliveServerIds.contains(keepaliveServerId)) {
            if (config.get("debug").getBoolean()) {
                System.out.println("Keepalive from UNKNOWN server: " + keepaliveServerId);
            }
            return;
        }

        if (config.get("debug").getBoolean()) {
            System.out.println("Keepalive from KNOWN server: " + keepaliveServerId);
        }

        lastKeepalive.put(keepaliveServerId, LocalDateTime.now());
    }

    @Scheduled(fixedDelay = 2000, initialDelay = 5000) // 2 seconds fixed rate, 5 seconds initial delay
    private void checkServers() {
        YAMLFile config = SmoothDownDetectorApp.getConfig();

        if (config.get("debug").getBoolean()) {
            System.out.println("Checking servers...");
        }

        ConfigurationNode serversNode = config.getConfigurationNode().node("servers");
        serversNode.childrenMap().forEach((sectionId, serverNode) -> {
            String keepaliveServerId = serverNode.node("keepalive-server-id").getString();
            LocalDateTime lastKeepaliveTime = lastKeepalive.get(keepaliveServerId);

            if (lastKeepaliveTime == null) {
                if (config.get("debug").getBoolean()) {
                    System.out.println("Server: " + keepaliveServerId + " has no keepalive yet. Setting it to now.");
                }

                lastKeepalive.put(keepaliveServerId, LocalDateTime.now());
                return;
            }

            if (config.get("debug").getBoolean()) {
                System.out.println("Checking server: " + keepaliveServerId + " with last keepalive: " + lastKeepaliveTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }

            int keepaliveTimeout = serverNode.node("keepalive-timeout").getInt();
            lastKeepaliveTime = lastKeepaliveTime.plusSeconds(keepaliveTimeout);

            if (config.get("debug").getBoolean()) {
                System.out.println(ChronoUnit.SECONDS.between(LocalDateTime.now(), lastKeepaliveTime) + " seconds left");
            }

            if (!lastKeepaliveTime.isBefore(LocalDateTime.now())) {
                if (config.get("debug").getBoolean()) {
                    System.out.println("Server is up");
                }

                return;
            }

            if (config.get("debug").getBoolean()) {
                System.out.println("Server is down");
            }

            int keepaliveRestartDelay = serverNode.node("keepalive-restart-delay").getInt();
            lastKeepaliveTime = lastKeepaliveTime.plusSeconds(keepaliveRestartDelay);
            lastKeepalive.put(keepaliveServerId, lastKeepaliveTime);
            handleServerDown(serverNode);
        });
    }

    private void handleServerDown(ConfigurationNode serverNode) {
        new Thread(() -> {
           try {
               YAMLFile config = SmoothDownDetectorApp.getConfig();

               String pterodactylApiKey = config.get("pterodactyl", "api-key").getString();
               String pterodactylPowerEndpointUrl = config.get("pterodactyl", "power-endpoint-url").getString();

               if (config.get("debug").getBoolean()) {
                   System.out.println("Killing server");
               }

               PterodactylSender.killServer(client, pterodactylPowerEndpointUrl,
                       serverNode.node("pterodactyl-server-id").getString(), pterodactylApiKey);

                Thread.sleep(5000); // 5 seconds delay before starting the server again

               if (config.get("debug").getBoolean()) {
                   System.out.println("Starting server");
               }

               PterodactylSender.startServer(client, pterodactylPowerEndpointUrl,
                       serverNode.node("pterodactyl-server-id").getString(), pterodactylApiKey);

               if (config.get("debug").getBoolean()) {
                   System.out.println("Sending webhook");
               }

               if (serverNode.node("send-webhook").getBoolean()) {
                     DiscordWebhookSender.sendServerDownNotification(config, serverNode);
               }
           } catch (Exception e) {
               e.printStackTrace();
           }
        }).start();
    }
}

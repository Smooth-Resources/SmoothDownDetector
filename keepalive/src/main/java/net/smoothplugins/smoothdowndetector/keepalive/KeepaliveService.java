package net.smoothplugins.smoothdowndetector.keepalive;

import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;
import net.smoothplugins.smoothdowndetector.core.pterodactyl.PterodactylSender;
import okhttp3.OkHttpClient;
import org.spongepowered.configurate.ConfigurationNode;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;

@Service
public class KeepaliveService {

    private final HashMap<String, LocalDateTime> lastKeepalive = new HashMap<>();
    private final OkHttpClient client = new OkHttpClient();

    public void keepalive(String keepaliveServerId) {
        YAMLFile config = SmoothDownDetectorApp.getConfig();
        if (config.get("servers." + keepaliveServerId) == null) {
            System.out.println("Keepalive from unknown server: " + keepaliveServerId);
            return;
        }

        lastKeepalive.put(keepaliveServerId, LocalDateTime.now());
    }

    @Scheduled(fixedDelay = 2000, initialDelay = 5000) // 2 seconds fixed rate, 5 seconds initial delay
    private void checkServers() {
        YAMLFile config = SmoothDownDetectorApp.getConfig();
        ConfigurationNode serversNode = config.getConfigurationNode().node("servers");
        serversNode.childrenMap().forEach((sectionId, serverNode) -> {
            String keepaliveServerId = serverNode.node("keepalive-server-id").getString();
            LocalDateTime lastKeepaliveTime = lastKeepalive.get(keepaliveServerId);

            if (lastKeepaliveTime == null) {
                lastKeepalive.put(keepaliveServerId, LocalDateTime.now());
                return;
            }

            int keepaliveTimeout = serverNode.node("keepalive-timeout").getInt();
            lastKeepaliveTime = lastKeepaliveTime.plusSeconds(keepaliveTimeout);

            if (!lastKeepaliveTime.isBefore(LocalDateTime.now())) return;

            int keepaliveRestartDelay = serverNode.node("keepalive-restart-delay").getInt();
            lastKeepaliveTime = lastKeepaliveTime.plusSeconds(keepaliveRestartDelay);
            lastKeepalive.put(keepaliveServerId, lastKeepaliveTime);
        });
    }

    private void handleServerDown(ConfigurationNode serverNode) {
        YAMLFile config = SmoothDownDetectorApp.getConfig();

        String pterodactylApiKey = config.get("pterodactyl", "api-key").getString();
        String pterodactylPowerEndpointUrl = config.get("pterodactyl", "power-endpoint-url").getString();

        PterodactylSender.killServer(client, pterodactylPowerEndpointUrl,
                serverNode.node("pterodactyl-server-id").getString(), pterodactylApiKey);

        PterodactylSender.startServer(client, pterodactylPowerEndpointUrl,
                serverNode.node("pterodactyl-server-id").getString(), pterodactylApiKey);

        // TODO: Send notification to Discord
    }
}

package net.smoothplugins.smoothdowndetector.keepalive;

import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

import java.nio.file.Path;

@SpringBootApplication
public class SmoothDownDetectorApp {

    private static YAMLFile config;

    @EventListener(ApplicationReadyEvent.class)
    public void loadConfiguration() {
        Path path = Path.of("./SmoothDownDetector");
        config = new YAMLFile(this, "config", ".yml", path);
    }

    public static void main(String[] args) {
        SpringApplication.run(SmoothDownDetectorApp.class, args);
    }

    public static YAMLFile getConfig() {
        return config;
    }
}

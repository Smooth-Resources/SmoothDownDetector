package com.smoothresources.smoothdowndetector.keepalive;

import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;

@SpringBootApplication
public class SmoothDownDetectorApp {

    private static YAMLFile config;

    public static void main(String[] args) {
        SpringApplication.run(SmoothDownDetectorApp.class, args);
        System.out.println("SmoothDownDetector is running!");
    }

    public static YAMLFile getConfig() {
        if (config == null) {
            Path path = Path.of("./SmoothDownDetector");
            config = new YAMLFile(new SmoothDownDetectorApp(), "config", ".yml", path);
        }

        return config;
    }
}

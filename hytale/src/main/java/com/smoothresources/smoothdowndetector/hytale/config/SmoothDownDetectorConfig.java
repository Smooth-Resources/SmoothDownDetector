package com.smoothresources.smoothdowndetector.hytale.config;


import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class SmoothDownDetectorConfig {

    public static final BuilderCodec<SmoothDownDetectorConfig> CODEC = BuilderCodec.builder(SmoothDownDetectorConfig.class, SmoothDownDetectorConfig::new)
            .append(
                    new KeyedCodec<>("KeepaliveURL", Codec.STRING),
                    (config, configValue, extraInfo) -> config.keepaliveURL = configValue,
                    (config, extraInfo) -> config.keepaliveURL
            ).add()
            .append(
                    new KeyedCodec<>("ServerId", Codec.STRING),
                    (config, configValue, extraInfo) -> config.serverId = configValue,
                    (config, extraInfo) -> config.serverId
            ).add()
            .append(
                    new KeyedCodec<>("Interval", Codec.INTEGER),
                    (config, configValue, extraInfo) -> config.interval = configValue,
                    (config, extraInfo) -> config.interval
            ).add()
            .build();

    private String keepaliveURL = "https://keepalive.server.com:8080/keepalive";
    private String serverId = "survival";
    private int interval = 5;

    public String getKeepaliveURL() {
        return keepaliveURL;
    }

    public String getServerId() {
        return serverId;
    }

    public int getInterval() {
        return interval;
    }
}

package net.smoothplugins.smoothdowndetector.core.smoothdowndetector.keepalive.smoothdowndetector.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Plugin;
import org.slf4j.Logger;

@Plugin(
        id = "smoothdowndetector",
        name = "SmoothDownDetector",
        version = "1.0-SNAPSHOT"
)
public class SmoothDownDetector {

    @Inject
    private Logger logger;

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
    }
}

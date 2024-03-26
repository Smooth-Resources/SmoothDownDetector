package net.smoothplugins.smoothdowndetector.keepalive.controller;

import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;
import net.smoothplugins.smoothdowndetector.keepalive.KeepaliveService;
import net.smoothplugins.smoothdowndetector.keepalive.SmoothDownDetectorApp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KeepaliveController {

    @Autowired
    private KeepaliveService keepAliveService;

    @PostMapping("/keepalive")
    @ResponseStatus(value = HttpStatus.OK)
    public void keepAlive(@RequestBody String keepaliveServerId) {
        YAMLFile config = SmoothDownDetectorApp.getConfig();

        if (config.get("debug").getBoolean()) {
            System.out.println("Received keepalive from server: " + keepaliveServerId);
        }

        keepAliveService.keepalive(keepaliveServerId);
    }
}

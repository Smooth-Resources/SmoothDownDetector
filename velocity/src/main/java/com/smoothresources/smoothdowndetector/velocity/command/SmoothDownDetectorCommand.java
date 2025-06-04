package com.smoothresources.smoothdowndetector.velocity.command;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.velocity.SmoothDownDetector;

import java.util.List;

public class SmoothDownDetectorCommand implements SimpleCommand {

    @Override
    public void execute(Invocation invocation) {
        CommandSource sender = invocation.source();
        String[] args = invocation.arguments();

        YAMLFile config = SmoothDownDetector.getConfigFile();
        YAMLFile messages = SmoothDownDetector.getMessagesFile();

        if (!sender.hasPermission("smoothdowndetector.command")) {
            sender.sendMessage(getComponent(messages, "global", "no-permission"));
            return;
        }

        if (args.length == 0) {
            sender.sendMessage(getComponent(messages, "command", "smooth-down-detector", "usage"));
            return;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                config.reload();
                messages.reload();
                sender.sendMessage(getComponent(messages, "command", "smooth-down-detector", "reload", "success"));
            }

            default -> {
                sender.sendMessage(getComponent(messages, "command", "smooth-down-detector", "usage"));
            }
        }

        return;
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();

        if (args.length == 0 || args.length == 1) {
            return List.of("reload");
        }

        return List.of();
    }

    private Component getComponent(YAMLFile messages, String... path) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(messages.get(path).getString("Path not found (" + String.join(", ", path) + ")"));
    }
}

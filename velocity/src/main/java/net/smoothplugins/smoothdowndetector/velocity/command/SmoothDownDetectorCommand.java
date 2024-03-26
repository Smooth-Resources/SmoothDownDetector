package net.smoothplugins.smoothdowndetector.velocity.command;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import net.kyori.adventure.text.Component;
import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;
import net.smoothplugins.smoothdowndetector.velocity.SmoothDownDetector;

import java.util.List;

public class SmoothDownDetectorCommand implements SimpleCommand {

    @Override
    public void execute(Invocation invocation) {
        CommandSource sender = invocation.source();
        String[] args = invocation.arguments();

        YAMLFile config = SmoothDownDetector.getConfigFile();
        YAMLFile messages = SmoothDownDetector.getMessagesFile();

        if (!sender.hasPermission("smoothdowndetector.command")) {
            sender.sendMessage(Component.text(messages.get("global", "no-permission").getString("Path not found (global, no-permission)")));
            return;
        }

        if (args.length == 0) {
            sender.sendMessage(Component.text(messages.get("command", "smooth-down-detector", "usage").getString("Path not found (command, smooth-down-detector, usage)")));
            return;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                config.reload();
                messages.reload();
                sender.sendMessage(Component.text(messages.get("command", "smooth-down-detector", "reload", "success").getString("Path not found (command, smooth-down-detector, reload, success)")));
            }

            default -> {
                sender.sendMessage(Component.text(messages.get("command", "smooth-down-detector", "usage").getString("Path not found (command, smooth-down-detector, usage)")));
            }
        }
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        String[] args = invocation.arguments();

        if (args.length == 1) {
            return List.of("reload");
        }

        return null;
    }
}

package net.smoothplugins.smoothdowndetector.bungeecord.command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;
import net.smoothplugins.smoothdowndetector.bungeecord.SmoothDownDetector;
import net.smoothplugins.smoothdowndetector.core.config.YAMLFile;

import java.util.List;

public class SmoothDownDetectorCommand extends Command implements TabExecutor {

    public SmoothDownDetectorCommand(String name, String... aliases) {
        super(name, null, aliases);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        YAMLFile config = SmoothDownDetector.getConfigFile();
        YAMLFile messages = SmoothDownDetector.getMessagesFile();

        if (!sender.hasPermission("smoothdowndetector.command")) {
            sender.sendMessage(new TextComponent(messages.get("global", "no-permission").getString("Path not found (global, no-permission)")));
            return;
        }

        if (args.length == 0) {
            sender.sendMessage(new TextComponent(messages.get("command", "smooth-down-detector", "usage").getString("Path not found (command, smooth-down-detector, usage)")));
            return;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                config.reload();
                messages.reload();
                sender.sendMessage(new TextComponent(messages.get("command", "smooth-down-detector", "reload", "success").getString("Path not found (command, smooth-down-detector, reload, success)")));
            }

            default -> {
                sender.sendMessage(new TextComponent(messages.get("command", "smooth-down-detector", "usage").getString("Path not found (command, smooth-down-detector, usage)")));
            }
        }

        return;
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return List.of("reload");
        }

        return null;
    }
}

package com.smoothresources.smoothdowndetector.bungeecord.command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;
import com.smoothresources.smoothdowndetector.bungeecord.SmoothDownDetector;
import com.smoothresources.smoothdowndetector.core.config.YAMLFile;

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
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return List.of("reload");
        }

        return null;
    }

    private BaseComponent[] getComponent(YAMLFile messages, String... path) {
        ComponentBuilder builder = new ComponentBuilder();
        builder.append(messages.get(path).getString("Path not found (" + String.join(", ", path) + ")").replace("&", "§"));
        return builder.create();
    }
}

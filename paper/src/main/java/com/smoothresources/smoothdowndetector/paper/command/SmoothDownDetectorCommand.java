package com.smoothresources.smoothdowndetector.paper.command;

import com.smoothresources.smoothdowndetector.core.config.YAMLFile;
import com.smoothresources.smoothdowndetector.paper.SmoothDownDetector;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SmoothDownDetectorCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        YAMLFile config = SmoothDownDetector.getConfigFile();
        YAMLFile messages = SmoothDownDetector.getMessagesFile();

        if (!sender.hasPermission("smoothdowndetector.command")) {
            sender.sendMessage(getComponent(messages, "global", "no-permission"));
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(getComponent(messages, "command", "smooth-down-detector", "usage"));
            return true;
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

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return List.of("reload");
        }

        return null;
    }

    private Component getComponent(YAMLFile messages, String... path) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(messages.get(path).getString("Path not found (" + String.join(", ", path) + ")"));
    }
}

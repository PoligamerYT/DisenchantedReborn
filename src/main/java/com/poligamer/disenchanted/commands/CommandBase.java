package com.poligamer.disenchanted.commands;

import org.bukkit.command.CommandSender;
import java.util.List;

public interface CommandBase {
    void onCommand(CommandSender sender, String[] args);

    default boolean hasPermissionNode() {
        return (getPermissionNode() != null && !getPermissionNode().isEmpty());
    }

    String getCommandName();

    String getPermissionNode();

    default List<String> getTabCompletions(CommandSender sender, String[] args) {
        return List.of(); // Default: No tab completions
    }
}

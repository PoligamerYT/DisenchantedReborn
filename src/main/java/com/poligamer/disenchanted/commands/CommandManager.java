package com.poligamer.disenchanted.commands;

import com.poligamer.disenchanted.common.DisenchantMenu;
import com.poligamer.disenchanted.common.Utilities;
import com.poligamer.disenchanted.enums.OpenMenuType;
import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import java.util.*;

public class CommandManager implements TabExecutor {

    private DisenchantMenu disenchantMenu;
    private LanguageHandler languageHandler;
    private ConfigHandler configHandler;
    private final Set<CommandBase> commands;

    public CommandManager(DisenchantMenu disenchantMenu, LanguageHandler languageHandler, ConfigHandler configHandler) {
        this.commands = new HashSet<>();
        this.disenchantMenu = disenchantMenu;
        this.languageHandler = languageHandler;
        this.configHandler = configHandler;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(this.languageHandler.getMessage("must-be-player", true));
                return true;
            }

            Player player = (Player) sender;

            if (!player.hasPermission("disenchanted.disenchant.remote")) {
                player.sendMessage(this.languageHandler.getMessage("no-permission", true));
                return true;
            }

            ItemStack item = player.getInventory().getItemInMainHand();

            if (item.getType() != Material.AIR) {
                if (item.hasItemMeta() && item.getItemMeta() instanceof EnchantmentStorageMeta) {
                    if(!Utilities.hasMultipleEnchants(item)){
                        return true;
                    }

                    if(!this.configHandler.getConfig().getBoolean("can-disenchant-books")){
                        return true;
                    }
                }

                player.openInventory(this.disenchantMenu.open(item, player, OpenMenuType.Command, null));
            }

            return true;
        }

        CommandBase command = getCommand(args[0]);

        if (command == null) {
            sender.sendMessage(this.languageHandler.getMessage("invalid-command", true));
            return true;
        }

        String permission = command.getPermissionNode();

        if (command.hasPermissionNode() && !sender.hasPermission(permission)) {
            sender.sendMessage(this.languageHandler.getMessage("no-permission", true));
            return true;
        }

        command.onCommand(sender, args);
        return true;
    }

    public void registerCommand(CommandBase commandBase) {
        this.commands.add(commandBase);
    }

    private CommandBase getCommand(String command) {
        for (CommandBase commandBase : this.commands) {
            if (commandBase.getCommandName().equalsIgnoreCase(command)) {
                return commandBase;
            }
        }
        return null;
    }

    @Override
    public List<String> onTabComplete(CommandSender commandSender, Command command, String s, String[] strings) {
        if (strings.length == 0) {
            return Collections.emptyList();
        }

        if(strings.length == 1){
            List<String> list = new ArrayList<>();

            for (CommandBase commandBase : this.commands) {
                list.add(commandBase.getCommandName());
            }

            return list;
        }

        CommandBase commandBase = getCommand(strings[0]);
        if (commandBase != null) {
            return commandBase.getTabCompletions(commandSender, strings);
        }

        return Collections.emptyList();
    }
}

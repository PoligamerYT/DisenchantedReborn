package com.poligamer.disenchanted.commands.subcommands;

import com.poligamer.disenchanted.commands.CommandBase;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import org.bukkit.command.CommandSender;

public class HelpCommand implements CommandBase {
    private LanguageHandler languageHandler;

    public HelpCommand(LanguageHandler languageHandler) {
        this.languageHandler = languageHandler;
    }

    public void onCommand(CommandSender sender, String[] args) {
        if (sender.hasPermission("disenchanted.admin")){
            sender.sendMessage(this.languageHandler.getMessage("help-reload", false));
            sender.sendMessage(this.languageHandler.getMessage("help-commonname", false));
        }

        sender.sendMessage(this.languageHandler.getMessage("help-disenchant", false));
        sender.sendMessage(this.languageHandler.getMessage("help-help", false));
    }

    public String getCommandName() {
        return "help";
    }

    public String getPermissionNode() {
        return "";
    }
}

package com.poligamer.disenchanted;

import com.poligamer.disenchanted.commands.CommandManager;
import com.poligamer.disenchanted.commands.subcommands.HelpCommand;
import com.poligamer.disenchanted.commands.subcommands.CommonNameCommand;
import com.poligamer.disenchanted.commands.subcommands.ReloadCommand;
import com.poligamer.disenchanted.common.DisenchantMenu;
import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.EconomyHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import com.poligamer.disenchanted.listeners.InteractListeners;
import com.poligamer.disenchanted.listeners.InventoryListeners;
import com.poligamer.disenchanted.listeners.UpdateListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class Disenchanted extends JavaPlugin {
    public ConfigHandler configHandler;
    public LanguageHandler languageHandler;
    public EconomyHandler economyHandler;

    public void onEnable() {
        this.configHandler = new ConfigHandler(this);
        this.languageHandler = new LanguageHandler(this);
        this.economyHandler = new EconomyHandler(configHandler, languageHandler, this);
        DisenchantMenu disenchantMenu = new DisenchantMenu(configHandler, economyHandler, languageHandler, this);
    
        getServer().getPluginManager().registerEvents(new InteractListeners(disenchantMenu, configHandler, languageHandler), this);
        getServer().getPluginManager().registerEvents(new InventoryListeners(this.configHandler, economyHandler, languageHandler, this), this);
        getServer().getPluginManager().registerEvents(new UpdateListener(this, configHandler, languageHandler), this);
    
        CommandManager commandManager = new CommandManager(disenchantMenu, languageHandler, configHandler);
        commandManager.registerCommand(new HelpCommand(languageHandler));
        commandManager.registerCommand(new ReloadCommand(configHandler, languageHandler));
        commandManager.registerCommand(new CommonNameCommand(languageHandler));

        getCommand("disenchanted").setExecutor(commandManager);
    
        configHandler.loadConfig();
        languageHandler.loadLang();
    
        if (!economyHandler.setupEconomy()) {
            getLogger().info("No Vault Found. Resorting To XP Purchases!");
            configHandler.getConfig().set("use-economy", Boolean.valueOf(false));
            configHandler.saveConfig();
            configHandler.loadConfig();
    } 
  }
}
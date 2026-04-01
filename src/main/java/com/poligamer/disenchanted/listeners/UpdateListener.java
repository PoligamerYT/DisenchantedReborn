package com.poligamer.disenchanted.listeners;

import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

public class UpdateListener implements Listener {
    private Plugin plugin;
    private ConfigHandler configHandler;
    private LanguageHandler languageHandler;
    private final String apiURL = "https://api.spigotmc.org/legacy/update.php?resource=99988/";
    private final String resourceURL = "https://www.spigotmc.org/resources/disenchanted-reborn.99988/";
  
    public UpdateListener(Plugin plugin, ConfigHandler configHandler, LanguageHandler languageHandler) {
        this.plugin = plugin;
        this.configHandler = configHandler;
        this.languageHandler = languageHandler;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!this.configHandler.getConfig().getBoolean("updater-enabled")) {
            return;
        }
    
        Player player = event.getPlayer();
    
        if (player.hasPermission("disenchanted.update")) {
            Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
                try {
                    HttpsURLConnection connection = (HttpsURLConnection) (new URL(apiURL)).openConnection();

                    String version = (new BufferedReader(new InputStreamReader(connection.getInputStream()))).readLine();

                    if (!this.plugin.getDescription().getVersion().equalsIgnoreCase(version)) {
                        player.sendMessage(this.languageHandler.getMessage("update-message", true).replace("{url}", resourceURL));
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    }

}
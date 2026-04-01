package com.poligamer.disenchanted.handlers;

import com.poligamer.disenchanted.common.Utilities;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyHandler
{
    private ConfigHandler configHandler;
    private LanguageHandler languageHandler;
    private Plugin plugin;
    public Economy economy = null;
  
    public EconomyHandler(ConfigHandler configHandler, LanguageHandler languageHandler, Plugin plugin) {
        this.configHandler = configHandler;
        this.languageHandler = languageHandler;
        this.plugin = plugin;
    }
  
    public boolean setupEconomy() {
        if (this.plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
    
        RegisteredServiceProvider<Economy> rsp = this.plugin.getServer().getServicesManager().getRegistration(Economy.class);
    
        if (rsp == null) {
            return false;
        }
    
        this.economy = rsp.getProvider();
        return true;
    }
  
    public void handlePurchase(Enchantment enchantment, ItemStack item, Player player, ItemStack book, ItemMeta meta) {
        int cost = getEnchantmentCost(enchantment, (item.getEnchantments().get(enchantment)).intValue());
    
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.languageHandler.getMessage("no-inv-space", true));
      
            return;
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            if (this.plugin.getConfig().getBoolean("use-economy")) {
                if (!this.economy.has(player, cost)) {
                    player.sendMessage(this.languageHandler.getMessage("cant-afford", true));
          
                    return;
                }

                if (this.configHandler.getConfig().getBoolean("require-book-and-quill")) {
                    ItemStack writableBook = new ItemStack(Material.WRITABLE_BOOK, 1);
          
                    if (!player.getInventory().containsAtLeast(writableBook, 1)) {
                        player.sendMessage(this.languageHandler.getMessage("writable-book-required", true));
            
                        return;
                    }

                    player.getInventory().removeItem(new ItemStack(Material.WRITABLE_BOOK, 1));
                }
        
                this.economy.withdrawPlayer(player, cost);
            } else {
                if (player.getLevel() < cost) {
                    player.sendMessage(this.languageHandler.getMessage("cant-afford", true));
          
                    return;
                }

                if (this.configHandler.getConfig().getBoolean("require-book-and-quill")) {
                    ItemStack writableBook = new ItemStack(Material.WRITABLE_BOOK, 1);
          
                    if (!player.getInventory().containsAtLeast(writableBook, 1)) {
                        player.sendMessage(this.languageHandler.getMessage("writable-book-required", true));
            
                        return;
                    }

                    player.getInventory().removeItem(new ItemStack(Material.WRITABLE_BOOK, 1));
                }
        
                player.setLevel(player.getLevel() - cost);
            }
        }
    
        book.setItemMeta(meta);
    
        player.getInventory().addItem(book);

        ItemMeta meta_ = player.getInventory().getItemInMainHand().getItemMeta();

        Utilities.removeEnchantment(meta_, enchantment);

        player.getInventory().getItemInMainHand().setItemMeta(meta_);

        player.sendMessage(this.languageHandler.getMessage("purchase-successful", true));
        player.closeInventory();
    }
  
    public int getEnchantmentCost(Enchantment enchantment, int level) {
        FileConfiguration config = this.plugin.getConfig();
        ConfigurationSection enchants = config.getConfigurationSection("enchantments");
        ConfigurationSection costs = config.getConfigurationSection("default-costs");
    
        assert enchants != null : " Config Section \"enchantments\" is missing!";
        assert costs != null : " Config Section \"default-costs\" is missing!";
    
        if (enchants.contains(Utilities.getCommonName(enchantment).toLowerCase() + "." + level)) {
            return enchants.getInt(Utilities.getCommonName(enchantment).toLowerCase() + "." + level);
        }
    
        if (costs.contains(String.valueOf(level))) {
            return costs.getInt(String.valueOf(level));
        }
    
        return config.getInt("default-cost");
    }

    public int getEnchantmentCost(String enchantment, int level) {
        FileConfiguration config = this.plugin.getConfig();
        ConfigurationSection enchants = config.getConfigurationSection("enchantments");
        ConfigurationSection costs = config.getConfigurationSection("default-costs");
    
        assert enchants != null : " Config Section \"enchantments\" is missing!";
        assert costs != null : " Config Section \"default-costs\" is missing!";
    
        if (enchants.contains(enchantment + "." + level)) {
            return enchants.getInt(enchantment + "." + level);
        }
    
        if (costs.contains(String.valueOf(level))) {
            return costs.getInt(String.valueOf(level));
        }
    
        return config.getInt("default-cost");
    }
}
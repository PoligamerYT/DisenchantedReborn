package com.poligamer.disenchanted.common;

import com.poligamer.disenchanted.Disenchanted;
import com.poligamer.disenchanted.compatibilities.ExcellentEnchants;
import com.poligamer.disenchanted.enums.OpenMenuType;
import com.poligamer.disenchanted.events.OnOpenDisenchantMenu;
import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.EconomyHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class DisenchantMenu {

    private ConfigHandler configHandler;
    private EconomyHandler economyHandler;
    private LanguageHandler languageHandler;
    private Disenchanted plugin;

    public DisenchantMenu(ConfigHandler configHandler, EconomyHandler economyHandler, LanguageHandler languageHandler, Disenchanted plugin) {
        this.configHandler = configHandler;
        this.economyHandler = economyHandler;
        this.languageHandler = languageHandler;
        this.plugin = plugin;
    }

    public Inventory open(ItemStack item, Player player, OpenMenuType openMenuType, Block enchantingTable) {
        Inventory inventory = Bukkit.createInventory(player, 18, this.languageHandler.getMessage("menu-title", false));
        FileConfiguration config = this.configHandler.getConfig();
        boolean useEconomy = config.getBoolean("use-economy");
        String symbol = useEconomy ? this.languageHandler.getMessage("economy-symbol", false) : this.languageHandler.getMessage("xp-symbol", false);

        AtomicInteger slot = new AtomicInteger();

        Map<Enchantment, Integer> enchantments = item.getItemMeta() instanceof EnchantmentStorageMeta
                ? ((EnchantmentStorageMeta) item.getItemMeta()).getStoredEnchants()
                : item.getItemMeta().getEnchants();

        enchantments.forEach((enchantment, level) -> {
            if (Bukkit.getServer().getPluginManager().getPlugin("ExcellentEnchants") != null && ExcellentEnchants.isExcellentEnchant(enchantment)) {
                return;
            }

            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
            ItemMeta meta = book.getItemMeta();
            assert meta != null : "Meta for Book is null";

            meta.addEnchant(enchantment, level, true);
            int cost = this.economyHandler.getEnchantmentCost(enchantment, level);
            String formattedCost = useEconomy ? (symbol + cost) : (cost + symbol);

            meta.setLore(Collections.singletonList(formattedCost));
            book.setItemMeta(meta);
            inventory.setItem(slot.get(), book);

            slot.getAndIncrement();
        });

        if (Bukkit.getServer().getPluginManager().getPlugin("ExcellentEnchants") != null) {
            ExcellentEnchants.addExcelentEnchantsToMenu(symbol, item, useEconomy, inventory, slot, plugin);
        }

        OnOpenDisenchantMenu event = new OnOpenDisenchantMenu(player, item, openMenuType, enchantingTable, inventory);
        Bukkit.getServer().getPluginManager().callEvent(event);

        return inventory;
    }
}

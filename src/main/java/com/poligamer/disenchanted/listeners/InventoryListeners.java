package com.poligamer.disenchanted.listeners;
import com.poligamer.disenchanted.Disenchanted;
import com.poligamer.disenchanted.common.Utilities;
import com.poligamer.disenchanted.compatibilities.ExcellentEnchants;
import com.poligamer.disenchanted.events.OnClickEnchant;
import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.EconomyHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

public class InventoryListeners implements Listener {
    private ConfigHandler configHandler;
    private EconomyHandler economyHandler;
    private LanguageHandler languageHandler;
    private Disenchanted plugin;

    public InventoryListeners(ConfigHandler configHandler, EconomyHandler economyHandler, LanguageHandler languageHandler, Disenchanted plugin) {
        this.configHandler = configHandler;
        this.economyHandler = economyHandler;
        this.languageHandler = languageHandler;
        this.plugin = plugin;
    }

    @EventHandler
    private void inventoryClick(InventoryClickEvent event) {
        if (event.getInventory() == null || event.getCurrentItem() == null) {
            return;
        }

        if (!event.getView().getTitle().equals(this.languageHandler.getMessage("menu-title", false))) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player)event.getWhoClicked();
        ItemStack item = event.getCurrentItem();
        OnClickEnchant event_ = new OnClickEnchant(player, item, event.getInventory());

        Bukkit.getServer().getPluginManager().callEvent(event_);
        if (event_.isCancelled()) {
            return;
        }

        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta)book.getItemMeta();
        Enchantment enchant = null;

        for (Enchantment enchantment : item.getEnchantments().keySet()) {
            assert meta != null : " Meta is Null!";
            meta.addStoredEnchant(enchantment, ((Integer)item.getEnchantments().get(enchantment)).intValue(), false);
            enchant = enchantment;
        }

        if (Bukkit.getServer().getPluginManager().getPlugin("ExcellentEnchants") != null)
        {
            enchant = ExcellentEnchants.getEnchantIfEnchantable(item, enchant);
        }

        if (enchant == null) {
            return;
        }

        List<String> disabledEnchants = this.configHandler.getConfig().getStringList("disabled-enchants");
        if (disabledEnchants.contains(Utilities.getCommonName(enchant).toLowerCase())) {
            player.sendMessage(this.languageHandler.getMessage("banned-enchant", true));
            return;
        }

        if (Bukkit.getServer().getPluginManager().getPlugin("ExcellentEnchants") != null) {
            if (ExcellentEnchants.isExcellentEnchant(enchant.getKey())) {
                ExcellentEnchants.handlePurchase(ExcellentEnchants.getCustomEnchant(enchant.getKey()).getBukkitEnchantment().getKey(), item, player, plugin);
            } else {
                this.economyHandler.handlePurchase(enchant, item, player, book, meta);
            }
        } else {
            this.economyHandler.handlePurchase(enchant, item, player, book, meta);
        }
    }
    @EventHandler
    private void onClose(InventoryCloseEvent event) {
        if (!event.getView().getTitle().equalsIgnoreCase(this.languageHandler.getMessage("menu-title", false))) {
            return;
        }

        Arrays.stream(event.getInventory().getContents())
                .filter(Objects::nonNull)
                .filter(item -> item.getType() != Material.ENCHANTED_BOOK)
                .forEach(event.getInventory()::addItem);
    }
}
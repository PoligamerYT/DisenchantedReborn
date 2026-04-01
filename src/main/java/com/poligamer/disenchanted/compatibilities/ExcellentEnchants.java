package com.poligamer.disenchanted.compatibilities;

import com.poligamer.disenchanted.Disenchanted;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import com.poligamer.disenchanted.common.Utilities;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import su.nightexpress.excellentenchants.EnchantsUtils;
import su.nightexpress.excellentenchants.api.enchantment.CustomEnchantment;
import su.nightexpress.excellentenchants.enchantment.EnchantRegistry;

public class ExcellentEnchants {
    public static void handlePurchase(NamespacedKey enchantKey, ItemStack item, Player player, Disenchanted plugin) {
        CustomEnchantment enchant = EnchantRegistry.getByKey(enchantKey);

        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(plugin.languageHandler.getMessage("no-inv-space", true));

            return;
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            int level = EnchantsUtils.getLevel(item, enchant.getBukkitEnchantment());

            int cost = plugin.economyHandler.getEnchantmentCost(enchant.getBukkitEnchantment().getKey().getKey().toLowerCase(), level);

            if (plugin.getConfig().getBoolean("use-economy")) {
                if (!plugin.economyHandler.economy.has(player, cost)) {
                    player.sendMessage(plugin.languageHandler.getMessage("cant-afford", true));

                    return;
                }

                if (plugin.configHandler.getConfig().getBoolean("require-book-and-quill")) {
                    ItemStack writableBook = new ItemStack(Material.WRITABLE_BOOK, 1);

                    if (!player.getInventory().containsAtLeast(writableBook, 1)) {
                        player.sendMessage(plugin.languageHandler.getMessage("writable-book-required", true));

                        return;
                    }

                    player.getInventory().removeItem(new ItemStack(Material.WRITABLE_BOOK, 1));
                }

                plugin.economyHandler.economy.withdrawPlayer(player, cost);
            }
            else {
                if (player.getLevel() < cost) {
                    player.sendMessage(plugin.languageHandler.getMessage("cant-afford", true));

                    return;
                }

                if (plugin.configHandler.getConfig().getBoolean("require-book-and-quill")) {
                    ItemStack writableBook = new ItemStack(Material.WRITABLE_BOOK, 1);

                    if (!player.getInventory().containsAtLeast(writableBook, 1)) {
                        player.sendMessage(plugin.languageHandler.getMessage("writable-book-required", true));

                        return;
                    }

                    player.getInventory().removeItem(new ItemStack(Material.WRITABLE_BOOK, 1));
                }

                player.setLevel(player.getLevel() - cost);
            }
        }

        EnchantsUtils.remove(player.getInventory().getItemInMainHand(), enchant.getBukkitEnchantment());

        ItemMeta meta = item.getItemMeta();
        List<String> lore = meta.getLore();
        lore.remove(lore.size() - 1);
        meta.setLore(lore);
        item.setItemMeta(meta);

        player.getInventory().addItem(item);
        player.sendMessage(plugin.languageHandler.getMessage("purchase-successful", true));
        player.closeInventory();
    }

    public static boolean isExcellentEnchant(Enchantment enchantment) {
        CustomEnchantment customEnchant = EnchantRegistry.getByKey(enchantment.getKey());

        if (customEnchant != null) {
            return true;
        }
        return false;
    }

    public static boolean isExcellentEnchant(NamespacedKey key) {
        CustomEnchantment customEnchant = EnchantRegistry.getByKey(key);

        if (customEnchant != null) {
            return true;
        }

        return false;
    }

    public static void addExcelentEnchantsToMenu(String symbol, ItemStack item, boolean useEconomy, Inventory inventory, AtomicInteger slot, Disenchanted plugin) {
        String finalSymbol = symbol;

        EnchantsUtils.getCustomEnchantments(item).forEach((enchant, level) -> {
            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantsUtils.add(book, enchant.getBukkitEnchantment(), level.intValue(), true);
            ItemMeta meta = book.getItemMeta();
            int cost = plugin.economyHandler.getEnchantmentCost(enchant.getBukkitEnchantment().getKey().getKey().toLowerCase(), level.intValue());
            String formattedCost = useEconomy ? (finalSymbol + cost) : (cost + finalSymbol);
            List<String> lore = (meta.getLore() != null) ? meta.getLore() : new ArrayList<>();
            lore.add(formattedCost);
            meta.setLore(lore);
            book.setItemMeta(meta);
            inventory.setItem(slot.get(), book);
            slot.getAndIncrement();
        });
    }

    public static CustomEnchantment getCustomEnchant(NamespacedKey key) {
        return EnchantRegistry.getByKey(key);
    }

    public static Enchantment getEnchantIfEnchantable(ItemStack item, Enchantment enchant) {
        if (EnchantsUtils.isEnchantedBook(item)) {
            AtomicReference<Enchantment> enchantRef = new AtomicReference<>(enchant);
            EnchantsUtils.getCustomEnchantments(item).forEach((enchantment, level) -> enchantRef.set(enchantment.getBukkitEnchantment()));
            return enchantRef.get();
        }

        return enchant;
    }
}
package com.poligamer.disenchanted.common;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;

public class Utilities {

    public static String getCommonName(Enchantment enchantment) {
        return enchantment.getKey().getKey();
    }

    public static boolean hasEnchants(ItemStack item) {
        Map<Enchantment, Integer> enchantments = item.getItemMeta() instanceof EnchantmentStorageMeta
                ? ((EnchantmentStorageMeta) item.getItemMeta()).getStoredEnchants()
                : item.getItemMeta().getEnchants();

        return !enchantments.isEmpty();
    }

    public static boolean hasMultipleEnchants(ItemStack item) {
        Map<Enchantment, Integer> enchantments = item.getItemMeta() instanceof EnchantmentStorageMeta
                ? ((EnchantmentStorageMeta) item.getItemMeta()).getStoredEnchants()
                : item.getItemMeta().getEnchants();

        return enchantments.size() > 1;
    }

    public static void removeEnchantment(ItemMeta meta, Enchantment enchantment) {
        if (meta instanceof EnchantmentStorageMeta) {
            EnchantmentStorageMeta storageMeta = (EnchantmentStorageMeta)meta;
            storageMeta.removeStoredEnchant(enchantment);
        } else {
            meta.removeEnchant(enchantment);
        }

    }
}

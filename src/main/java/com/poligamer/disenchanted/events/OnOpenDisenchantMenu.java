package com.poligamer.disenchanted.events;

import com.poligamer.disenchanted.enums.OpenMenuType;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class OnOpenDisenchantMenu extends Event {
    private static final HandlerList handlers = new HandlerList();
    private Player player;
    private ItemStack item;
    private OpenMenuType openMenuType;
    private Block enchantingTable;
    private Inventory inventory;
  
    public OnOpenDisenchantMenu(Player player, ItemStack item, OpenMenuType openMenuType, Block enchantingTable, Inventory inventory) {
        this.player = player;
        this.item = item;
        this.openMenuType = openMenuType;
        this.enchantingTable = enchantingTable;
        this.inventory = inventory;
    }
  
    public Player getPlayer() {
        return this.player;
    }
  
    public ItemStack getItem() {
        return this.item;
    }

    public Block getEnchantingTable() {
        return this.enchantingTable;
    }

    public OpenMenuType getOpenMenuType() {
        return this.openMenuType;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
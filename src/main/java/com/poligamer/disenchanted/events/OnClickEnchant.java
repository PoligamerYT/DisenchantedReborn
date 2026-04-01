package com.poligamer.disenchanted.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class OnClickEnchant extends Event implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    private Player player;
    private ItemStack enchant;
    private Inventory inventory;
    private boolean cancelled;

    public OnClickEnchant(Player player, ItemStack enchant, Inventory inventory) {
        this.player = player;
        this.enchant = enchant;
        this.inventory = inventory;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public Player getPlayer() {
        return this.player;
    }

    public ItemStack getEnchant() {
        return this.enchant;
    }

    public Inventory getInventory() {
        return this.inventory;
    }


    public boolean isCancelled() {
        return this.cancelled;
    }


    public void setCancelled(boolean b) {
        this.cancelled = b;
    }
}
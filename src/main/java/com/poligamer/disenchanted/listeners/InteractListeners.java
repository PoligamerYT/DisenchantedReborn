package com.poligamer.disenchanted.listeners;

import com.poligamer.disenchanted.common.DisenchantMenu;
import com.poligamer.disenchanted.common.Utilities;
import com.poligamer.disenchanted.enums.OpenMenuType;
import com.poligamer.disenchanted.handlers.ConfigHandler;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

public class InteractListeners implements Listener {

    private DisenchantMenu disenchantMenu;
    private ConfigHandler configHandler;
    private LanguageHandler languageHandler;

    public InteractListeners(DisenchantMenu disenchantMenu, ConfigHandler configHandler, LanguageHandler languageHandler) {
        this.disenchantMenu = disenchantMenu;
        this.configHandler = configHandler;
        this.languageHandler = languageHandler;
    }

    @EventHandler
    private void onInteract(PlayerInteractEvent event) {
        Material blockType = Material.valueOf(this.configHandler.getConfig().getString("disenchanting-block"));

        if (event.getClickedBlock() == null || event.getClickedBlock().getType() != blockType) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || !event.getPlayer().isSneaking() || event.getItem() == null) {
            return;
        }

        if (this.configHandler.getConfig().getStringList("banned-items").contains(event.getItem().getType().toString())) {
            event.getPlayer().sendMessage(this.languageHandler.getMessage("banned-item", true));
            return;
        }

        if (event.getItem().getItemMeta() == null || !Utilities.hasEnchants(event.getItem())) {
            return;
        }

        if (event.getItem().getItemMeta() instanceof EnchantmentStorageMeta){
            if(!Utilities.hasMultipleEnchants(event.getItem())){
                return;
            }

            if(!this.configHandler.getConfig().getBoolean("can-disenchant-books")){
                return;
            }
        }

        if (!event.getPlayer().hasPermission("disenchanted.disenchant")) {
            event.getPlayer().sendMessage(this.languageHandler.getMessage("no-permission", true));
            return;
        }

        event.setCancelled(true);

        event.getPlayer().openInventory(this.disenchantMenu.open(event.getItem(), event.getPlayer(), OpenMenuType.Block, event.getClickedBlock()));
    }
}

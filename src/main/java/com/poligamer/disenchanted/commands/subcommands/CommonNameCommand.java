package com.poligamer.disenchanted.commands.subcommands;

import com.poligamer.disenchanted.commands.CommandBase;
import com.poligamer.disenchanted.handlers.LanguageHandler;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

public class CommonNameCommand implements CommandBase {
    private LanguageHandler languageHandler;

    public CommonNameCommand(LanguageHandler languageHandler) {
        this.languageHandler = languageHandler;
    }

    @Override
    public void onCommand(CommandSender sender, String[] args) {
        Player player = (Player) sender;

        ItemStack item = player.getInventory().getItemInMainHand();

        if(item.getType() != Material.AIR){
            if(item.getType() == Material.ENCHANTED_BOOK){
                EnchantmentStorageMeta meta = (EnchantmentStorageMeta) item.getItemMeta();

                if(meta.getStoredEnchants().isEmpty()){
                    sender.sendMessage(this.languageHandler.getMessage("empty-book", true));
                }

                for (Enchantment enchantment : meta.getStoredEnchants().keySet()) {
                    sender.sendMessage(this.languageHandler.getMessage("enchant-commonname", true) + enchantment.getKey().getKey().toLowerCase());
                }
            }
            else {
                sender.sendMessage(this.languageHandler.getMessage("no-enchanted-book", true));
            }
        }
        else {
            sender.sendMessage(this.languageHandler.getMessage("empty-hand", true));
        }
    }

    @Override
    public String getCommandName() {
        return "commonname";
    }

    @Override
    public String getPermissionNode() {
        return "disenchanted.admin";
    }
}

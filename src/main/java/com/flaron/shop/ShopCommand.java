package com.flaron.shop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopCommand implements CommandExecutor {
    private final FlaronShop plugin;
    public ShopCommand(FlaronShop plugin) { this.plugin = plugin; }
    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ShopText.message(plugin, "player-only"));
            return true;
        }
        if (!sender.hasPermission("flaronshop.use")) {
            sender.sendMessage(ShopText.message(plugin, "no-permission"));
            return true;
        }
        plugin.getShopMenu().openMain((Player) sender);
        return true;
    }
}

package com.flaron.shop;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ShopAdminCommand implements CommandExecutor {
    private final FlaronShop plugin;
    public ShopAdminCommand(FlaronShop plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("flaronshop.admin")) {
            sender.sendMessage(ShopText.message(plugin, "no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ShopText.color("&e/shopadmin edit &7- Open the editor"));
            sender.sendMessage(ShopText.color("&e/shopadmin reload &7- Reload shop files"));
            sender.sendMessage(ShopText.color("&e/shopadmin save &7- Save current shop files"));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            plugin.reloadMessages();
            plugin.getShopManager().loadCategories();
            sender.sendMessage(ShopText.message(plugin, "admin-reloaded"));
            return true;
        }
        if (args[0].equalsIgnoreCase("save")) {
            plugin.getShopManager().saveAll();
            sender.sendMessage(ShopText.message(plugin, "admin-saved"));
            return true;
        }
        if (args[0].equalsIgnoreCase("edit")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ShopText.message(plugin, "player-only"));
                return true;
            }
            plugin.getAdminMenu().openMain((Player) sender);
            sender.sendMessage(ShopText.message(plugin, "admin-edit-started"));
            return true;
        }
        sender.sendMessage(ShopText.color("&cUnknown subcommand. Use /shopadmin."));
        return true;
    }
}

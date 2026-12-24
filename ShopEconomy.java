package com.flaron.shop;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;

public class ShopEconomy {
    private final FlaronShop plugin;
    private Economy economy;

    public ShopEconomy(FlaronShop plugin) { this.plugin = plugin; setup(); }

    public boolean setup() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) return false;
        RegisteredServiceProvider<Economy> registration = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (registration == null) return false;
        economy = registration.getProvider();
        return economy != null;
    }
    public boolean isReady() { return economy != null; }
    public Economy getProvider() { return economy; }
    public double getBalance(org.bukkit.OfflinePlayer player) { return economy == null ? 0.0D : economy.getBalance(player); }
}

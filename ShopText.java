package com.flaron.shop;

import org.bukkit.ChatColor;

public final class ShopText {
    private ShopText() { }
    public static String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }
    public static String message(FlaronShop plugin, String key) {
        String prefix = plugin.getMessages().getString("prefix", "&8[&bFlaronShop&8] &7");
        String body = plugin.getMessages().getString(key, "&cMissing message: " + key);
        return color(prefix + body);
    }
    public static String formatPrice(double price) {
        if (price == Math.floor(price)) return String.format(java.util.Locale.US, "%.0f", price);
        return String.format(java.util.Locale.US, "%.2f", price);
    }
}

package com.flaron.shop;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class ShopMenu {
    private final FlaronShop plugin;
    public ShopMenu(FlaronShop plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        ShopInventory holder = new ShopInventory(ShopInventory.View.MAIN, null, null, 1);
        Inventory inventory = Bukkit.createInventory(holder, 54, ShopText.color(plugin.getConfig().getString("settings.shop-title", "&8Default Shop")));
        holder.setInventory(inventory);
        for (ShopCategory category : plugin.getShopManager().getCategories()) {
            if (!category.isEnabled() || category.getSlot() < 0 || category.getSlot() >= inventory.getSize()) continue;
            inventory.setItem(category.getSlot(), categoryIcon(category));
        }
        player.openInventory(inventory);
    }

    public void openCategory(Player player, ShopCategory category) {
        if (category == null || !category.isEnabled()) {
            player.sendMessage(ShopText.message(plugin, "category-disabled"));
            return;
        }
        int rows = Math.max(1, Math.min(6, category.getRows()));
        ShopInventory holder = new ShopInventory(ShopInventory.View.CATEGORY, category.getId(), null, 1);
        Inventory inventory = Bukkit.createInventory(holder, rows * 9, ShopText.color("&8" + category.getName()));
        holder.setInventory(inventory);
        for (ShopProduct product : category.getProducts()) {
            if (!product.isEnabled() || product.getSlot() < 0 || product.getSlot() >= inventory.getSize()) continue;
            inventory.setItem(product.getSlot(), ItemFactory.productItem(product, 1, true));
        }
        inventory.setItem(inventory.getSize() - 1, ItemFactory.simple(Material.ARROW, "&cBack"));
        player.openInventory(inventory);
    }

    public void openTransaction(Player player, ShopCategory category, ShopProduct product, boolean buying, int units) {
        if (category == null || product == null || !product.isEnabled()) return;
        ShopInventory.View view = buying ? ShopInventory.View.BUY : ShopInventory.View.SELL;
        ShopInventory holder = new ShopInventory(view, category.getId(), product.getId(), Math.max(1, Math.min(64, units)));
        String configured = plugin.getConfig().getString(buying ? "settings.transaction-title-buy" : "settings.transaction-title-sell",
                buying ? "&8Confirm Purchase" : "&8Confirm Sale");
        Inventory inventory = Bukkit.createInventory(holder, 27, ShopText.color(configured));
        holder.setInventory(inventory);
        double price = buying ? product.getBuyPrice() : product.getSellPrice();
        double total = price * holder.getUnits();
        inventory.setItem(4, ItemFactory.productItem(product, holder.getUnits(), false));
        inventory.setItem(10, ItemFactory.simple(Material.REDSTONE, "&c-1"));
        inventory.setItem(11, ItemFactory.simple(Material.REDSTONE, "&c-16"));
        inventory.setItem(15, ItemFactory.simple(Material.EMERALD, "&a+1"));
        inventory.setItem(16, ItemFactory.simple(Material.EMERALD, "&a+16"));
        inventory.setItem(13, ItemFactory.simple(Material.PAPER, "&eQuantity: &f" + holder.getUnits(),
                "&7Items: &f" + (product.getAmount() * holder.getUnits()),
                "&7Total: &e" + ShopText.formatPrice(total)));
        inventory.setItem(22, ItemFactory.simple(Material.EMERALD_BLOCK, buying ? "&aConfirm Purchase" : "&aConfirm Sale"));
        inventory.setItem(26, ItemFactory.simple(Material.BARRIER, "&cCancel"));
        player.openInventory(inventory);
    }

    private org.bukkit.inventory.ItemStack categoryIcon(ShopCategory category) {
        org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(MaterialCompat.resolve(category.getIcon()));
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ShopText.color("&e" + category.getName()));
            java.util.List<String> lore = new java.util.ArrayList<String>();
            lore.add(ShopText.color("&7Products: &f" + category.getProducts().size()));
            lore.add(ShopText.color("&8Click to open"));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}

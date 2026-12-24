package com.flaron.shop;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ShopAdminMenu {
    private final FlaronShop plugin;
    public ShopAdminMenu(FlaronShop plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        ShopInventory holder = new ShopInventory(ShopInventory.View.ADMIN_MAIN, null, null, 1);
        Inventory inv = Bukkit.createInventory(holder, 54, ShopText.color("&8FlaronShop Admin"));
        holder.setInventory(inv);
        for (ShopCategory category : plugin.getShopManager().getCategories()) {
            if (category.getSlot() >= 0 && category.getSlot() < 54) {
                inv.setItem(category.getSlot(), ItemFactory.simple(MaterialCompat.resolve(category.getIcon()), "&e" + category.getName(), "&7Left-click: Open products", "&7Right-click: Edit category"));
            }
        }
        inv.setItem(49, ItemFactory.simple(Material.EMERALD, "&aAdd Category", "&7Hold an item and click to create"));
        player.openInventory(inv);
    }

    public void openCategory(Player player, ShopCategory category) {
        if (category == null) { openMain(player); return; }
        ShopInventory holder = new ShopInventory(ShopInventory.View.ADMIN_CATEGORY, category.getId(), null, 1);
        Inventory inv = Bukkit.createInventory(holder, Math.max(9, Math.min(54, category.getRows() * 9)), ShopText.color("&8Edit: " + category.getName()));
        holder.setInventory(inv);
        for (ShopProduct product : category.getProducts()) {
            if (product.getSlot() >= 0 && product.getSlot() < inv.getSize()) {
                inv.setItem(product.getSlot(), ItemFactory.simple(MaterialCompat.resolve(product.getMaterial()), "&e" + product.getName(),
                        "&7Left-click: select", "&7Shift + Right-click: edit product"));
            }
        }
        inv.setItem(inv.getSize() - 5, ItemFactory.simple(Material.ARROW, "&cBack"));
        inv.setItem(inv.getSize() - 1, ItemFactory.simple(Material.EMERALD, "&aAdd Product", "&7Hold the desired item and click"));
        player.openInventory(inv);
    }

    public void openCategoryEditor(Player player, ShopCategory category) {
        if (category == null) { openMain(player); return; }
        ShopInventory holder = new ShopInventory(ShopInventory.View.EDIT_CATEGORY, category.getId(), null, 1);
        Inventory inv = Bukkit.createInventory(holder, 27, ShopText.color("&8Category Editor"));
        holder.setInventory(inv);
        inv.setItem(10, ItemFactory.simple(Material.NAME_TAG, "&eChange Name", "&7Current: &f" + category.getName()));
        inv.setItem(12, ItemFactory.simple(MaterialCompat.resolve(category.getIcon()), "&eChange Icon", "&7Hold an item and click"));
        inv.setItem(14, ItemFactory.simple(Material.PAPER, "&eChange Slot", "&7Current: &f" + category.getSlot(), "&7Allowed: 0-53"));
        inv.setItem(16, ItemFactory.simple(category.isEnabled() ? Material.EMERALD : Material.REDSTONE, "&eEnabled: " + category.isEnabled(), "&7Click to toggle"));
        inv.setItem(22, ItemFactory.simple(Material.BARRIER, "&cDelete Category"));
        inv.setItem(26, ItemFactory.simple(Material.ARROW, "&cBack"));
        player.openInventory(inv);
    }

    public void openProductEditor(Player player, ShopCategory category, ShopProduct product) {
        if (category == null || product == null) { if (category != null) openCategory(player, category); else openMain(player); return; }
        ShopInventory holder = new ShopInventory(ShopInventory.View.EDIT_PRODUCT, category.getId(), product.getId(), 1);
        Inventory inv = Bukkit.createInventory(holder, 27, ShopText.color("&8Product Editor"));
        holder.setInventory(inv);
        inv.setItem(10, ItemFactory.simple(Material.NAME_TAG, "&eChange Name", "&7Current: &f" + product.getName()));
        inv.setItem(11, ItemFactory.simple(MaterialCompat.resolve(product.getMaterial()), "&eChange Icon / Material", "&7Hold an item and click"));
        inv.setItem(12, ItemFactory.simple(Material.PAPER, "&eAmount: &f" + product.getAmount(), "&7Click to change (1-64)"));
        inv.setItem(13, ItemFactory.simple(Material.GOLD_INGOT, "&eBuy Price: &f" + product.getBuyPrice(), "&7Use -1 to disable"));
        inv.setItem(14, ItemFactory.simple(Material.IRON_INGOT, "&eSell Price: &f" + product.getSellPrice(), "&7Use -1 to disable"));
        inv.setItem(15, ItemFactory.simple(Material.PAPER, "&eSlot: &f" + product.getSlot(), "&7Click to change"));
        inv.setItem(16, ItemFactory.simple(product.isEnabled() ? Material.EMERALD : Material.REDSTONE, "&eProduct Enabled: " + product.isEnabled(), "&7Click to toggle"));
        inv.setItem(19, ItemFactory.simple(product.isBuyConfigured() ? Material.EMERALD : Material.REDSTONE, "&eBuy Enabled: " + product.isBuyConfigured(), "&7Click to toggle"));
        inv.setItem(20, ItemFactory.simple(product.isSellConfigured() ? Material.EMERALD : Material.REDSTONE, "&eSell Enabled: " + product.isSellConfigured(), "&7Click to toggle"));
        inv.setItem(22, ItemFactory.simple(Material.BARRIER, "&cDelete Product"));
        inv.setItem(26, ItemFactory.simple(Material.ARROW, "&cBack"));
        player.openInventory(inv);
    }
}

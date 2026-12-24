package com.flaron.shop;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public class ShopListener implements Listener {
    private final FlaronShop plugin;
    public ShopListener(FlaronShop plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof ShopInventory)) return;
        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory() != top) return;
        ShopInventory context = (ShopInventory) top.getHolder();
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (context.getView() == ShopInventory.View.MAIN) {
            for (ShopCategory category : plugin.getShopManager().getCategories()) {
                if (category.isEnabled() && category.getSlot() == slot) {
                    plugin.getShopMenu().openCategory(player, category);
                    return;
                }
            }
        } else if (context.getView() == ShopInventory.View.CATEGORY) {
            ShopCategory category = plugin.getShopManager().getCategory(context.getCategoryId());
            if (category == null) { player.closeInventory(); return; }
            if (slot == top.getSize() - 1) { plugin.getShopMenu().openMain(player); return; }
            ShopProduct product = category.getProductAtSlot(slot);
            if (product == null) return;
            if (!event.getClick().isLeftClick() && !event.getClick().isRightClick()) return;
            boolean buying = event.getClick().isLeftClick();
            if (buying && !product.isBuyEnabled()) {
                player.sendMessage(ShopText.message(plugin, "buy-disabled"));
                return;
            }
            if (!buying && !product.isSellEnabled()) {
                player.sendMessage(ShopText.message(plugin, "sell-disabled"));
                return;
            }
            plugin.getShopMenu().openTransaction(player, category, product, buying, 1);
        } else if (context.getView() == ShopInventory.View.BUY || context.getView() == ShopInventory.View.SELL) {
            ShopCategory category = plugin.getShopManager().getCategory(context.getCategoryId());
            ShopProduct product = category == null ? null : category.getProduct(context.getProductId());
            if (category == null || product == null) { player.closeInventory(); return; }
            boolean buying = context.getView() == ShopInventory.View.BUY;
            if (slot == 26) { plugin.getShopMenu().openCategory(player, category); return; }
            int units = context.getUnits();
            if (slot == 10) units = Math.max(1, units - 1);
            else if (slot == 11) units = Math.max(1, units - 16);
            else if (slot == 15) units = Math.min(64, units + 1);
            else if (slot == 16) units = Math.min(64, units + 16);
            else if (slot == 22) {
                player.closeInventory();
                plugin.getTransaction().execute(player, category, product, buying, units);
                return;
            } else return;
            plugin.getShopMenu().openTransaction(player, category, product, buying, units);
        }
    }
}

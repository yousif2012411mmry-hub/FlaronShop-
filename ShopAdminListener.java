package com.flaron.shop;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class ShopAdminListener implements Listener {
    private final FlaronShop plugin;
    public ShopAdminListener(FlaronShop plugin) { this.plugin = plugin; }

    @EventHandler
    public void onAdminClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof ShopInventory)) return;
        ShopInventory context = (ShopInventory) top.getHolder();
        if (context.getView() != ShopInventory.View.ADMIN_MAIN && context.getView() != ShopInventory.View.ADMIN_CATEGORY
                && context.getView() != ShopInventory.View.EDIT_CATEGORY && context.getView() != ShopInventory.View.EDIT_PRODUCT) return;
        event.setCancelled(true);
        if (event.getClickedInventory() != top) return;
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (context.getView() == ShopInventory.View.ADMIN_MAIN) {
            if (slot == 49) {
                String material = heldMaterial(player);
                if (material == null) { player.sendMessage(ShopText.message(plugin, "admin-hold-item")); return; }
                begin(player, AdminInput.Action.NEW_CATEGORY, null, null, material);
                return;
            }
            for (ShopCategory category : plugin.getShopManager().getCategories()) {
                if (category.getSlot() == slot) {
                    if (event.getClick().isRightClick()) plugin.getAdminMenu().openCategoryEditor(player, category);
                    else plugin.getAdminMenu().openCategory(player, category);
                    return;
                }
            }
        } else if (context.getView() == ShopInventory.View.ADMIN_CATEGORY) {
            ShopCategory category = plugin.getShopManager().getCategory(context.getCategoryId());
            if (category == null) { plugin.getAdminMenu().openMain(player); return; }
            if (slot == top.getSize() - 5) { plugin.getAdminMenu().openMain(player); return; }
            if (slot == top.getSize() - 1) {
                String material = heldMaterial(player);
                if (material == null) { player.sendMessage(ShopText.message(plugin, "admin-hold-item")); return; }
                begin(player, AdminInput.Action.NEW_PRODUCT, category.getId(), null, material);
                return;
            }
            ShopProduct product = category.getAnyProductAtSlot(slot);
            if (product != null && event.getClick().isRightClick() && event.getClick().isShiftClick()) {
                plugin.getAdminMenu().openProductEditor(player, category, product);
            }
        } else if (context.getView() == ShopInventory.View.EDIT_CATEGORY) {
            ShopCategory category = plugin.getShopManager().getCategory(context.getCategoryId());
            if (category == null) { plugin.getAdminMenu().openMain(player); return; }
            if (slot == 10) begin(player, AdminInput.Action.CATEGORY_NAME, category.getId(), null, null);
            else if (slot == 12) {
                String material = heldMaterial(player);
                if (material == null) { player.sendMessage(ShopText.message(plugin, "admin-hold-item")); return; }
                category.setIcon(material);
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openCategoryEditor(player, category);
            } else if (slot == 14) begin(player, AdminInput.Action.CATEGORY_SLOT, category.getId(), null, null);
            else if (slot == 16) {
                category.setEnabled(!category.isEnabled());
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openCategoryEditor(player, category);
            } else if (slot == 22) {
                plugin.getShopManager().deleteCategory(category.getId());
                player.sendMessage(ShopText.message(plugin, "admin-category-deleted"));
                plugin.getAdminMenu().openMain(player);
            } else if (slot == 26) plugin.getAdminMenu().openMain(player);
        } else if (context.getView() == ShopInventory.View.EDIT_PRODUCT) {
            ShopCategory category = plugin.getShopManager().getCategory(context.getCategoryId());
            ShopProduct product = category == null ? null : category.getProduct(context.getProductId());
            if (category == null || product == null) { plugin.getAdminMenu().openMain(player); return; }
            if (slot == 10) begin(player, AdminInput.Action.PRODUCT_NAME, category.getId(), product.getId(), null);
            else if (slot == 11) {
                String material = heldMaterial(player);
                if (material == null) { player.sendMessage(ShopText.message(plugin, "admin-hold-item")); return; }
                product.setMaterial(material);
                if ("SPAWNER".equals(material)) product.setSpawnerType(product.getId().toUpperCase());
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openProductEditor(player, category, product);
            } else if (slot == 12) begin(player, AdminInput.Action.PRODUCT_AMOUNT, category.getId(), product.getId(), null);
            else if (slot == 13) begin(player, AdminInput.Action.PRODUCT_BUY_PRICE, category.getId(), product.getId(), null);
            else if (slot == 14) begin(player, AdminInput.Action.PRODUCT_SELL_PRICE, category.getId(), product.getId(), null);
            else if (slot == 15) begin(player, AdminInput.Action.PRODUCT_SLOT, category.getId(), product.getId(), null);
            else if (slot == 16) {
                product.setEnabled(!product.isEnabled());
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openProductEditor(player, category, product);
            } else if (slot == 19) {
                product.setBuyEnabled(!product.isBuyConfigured());
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openProductEditor(player, category, product);
            } else if (slot == 20) {
                product.setSellEnabled(!product.isSellConfigured());
                plugin.getShopManager().saveCategory(category);
                plugin.getAdminMenu().openProductEditor(player, category, product);
            } else if (slot == 22) {
                plugin.getShopManager().deleteProduct(category, product.getId());
                player.sendMessage(ShopText.message(plugin, "admin-product-deleted"));
                plugin.getAdminMenu().openCategory(player, category);
            } else if (slot == 26) plugin.getAdminMenu().openCategory(player, category);
        }
    }

    private void begin(Player player, AdminInput.Action action, String category, String product, String material) {
        plugin.getAdminInput().begin(player.getUniqueId(), new AdminInput.Request(action, category, product, material));
        player.closeInventory();
        player.sendMessage(ShopText.color("&eFlaronShop &8» &fEnter the new value in chat. Type 'cancel' to abort."));
    }

    private String heldMaterial(Player player) {
        ItemStack item = player.getItemInHand();
        if (item == null || item.getType() == Material.AIR) return null;
        return item.getType().name();
    }
}

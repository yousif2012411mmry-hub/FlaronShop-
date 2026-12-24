package com.flaron.shop;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public class ChatInputListener implements Listener {
    private final FlaronShop plugin;
    public ChatInputListener(FlaronShop plugin) { this.plugin = plugin; }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        final AdminInput.Request request = plugin.getAdminInput().get(event.getPlayer().getUniqueId());
        if (request == null) return;
        event.setCancelled(true);
        final Player player = event.getPlayer();
        final String input = event.getMessage().trim();
        plugin.getServer().getScheduler().runTask(plugin, new Runnable() {
            @Override public void run() { apply(player, request, input); }
        });
    }

    private void apply(Player player, AdminInput.Request request, String input) {
        plugin.getAdminInput().clear(player.getUniqueId());
        if (input.equalsIgnoreCase("cancel")) {
            player.sendMessage(ShopText.message(plugin, "admin-input-cancelled"));
            plugin.getAdminMenu().openMain(player);
            return;
        }
        ShopCategory category = plugin.getShopManager().getCategory(request.getCategoryId());
        ShopProduct product = category == null ? null : category.getProduct(request.getProductId());
        try {
            switch (request.getAction()) {
                case NEW_CATEGORY:
                    ShopCategory createdCategory = plugin.getShopManager().createCategory(input, request.getMaterial());
                    player.sendMessage(ShopText.message(plugin, "admin-category-created"));
                    plugin.getAdminMenu().openCategoryEditor(player, createdCategory);
                    return;
                case NEW_PRODUCT:
                    if (category == null) throw new IllegalArgumentException("Category not found");
                    ShopProduct createdProduct = plugin.getShopManager().createProduct(category, input, request.getMaterial());
                    if (createdProduct != null && "SPAWNER".equals(request.getMaterial())) createdProduct.setSpawnerType(createdProduct.getId().toUpperCase());
                    plugin.getShopManager().saveCategory(category);
                    player.sendMessage(ShopText.message(plugin, "admin-product-created"));
                    plugin.getAdminMenu().openProductEditor(player, category, createdProduct);
                    return;
                case CATEGORY_NAME:
                    if (category == null) throw new IllegalArgumentException("Category not found");
                    category.setName(input);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openCategoryEditor(player, category);
                    break;
                case CATEGORY_SLOT:
                    if (category == null) throw new IllegalArgumentException("Category not found");
                    int categorySlot = Integer.parseInt(input);
                    if (categorySlot < 0 || categorySlot > 53) throw new IllegalArgumentException("Slot must be 0-53");
                    category.setSlot(categorySlot);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openCategoryEditor(player, category);
                    break;
                case PRODUCT_NAME:
                    requireProduct(category, product);
                    product.setName(input);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openProductEditor(player, category, product);
                    break;
                case PRODUCT_AMOUNT:
                    requireProduct(category, product);
                    int amount = Integer.parseInt(input);
                    if (amount < 1 || amount > 64) throw new IllegalArgumentException("Amount must be 1-64");
                    product.setAmount(amount);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openProductEditor(player, category, product);
                    break;
                case PRODUCT_BUY_PRICE:
                    requireProduct(category, product);
                    double buy = Double.parseDouble(input);
                    if (!validPrice(buy)) throw new IllegalArgumentException("Price must be -1 or greater");
                    product.setBuyPrice(buy);
                    product.setBuyEnabled(buy >= 0);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openProductEditor(player, category, product);
                    break;
                case PRODUCT_SELL_PRICE:
                    requireProduct(category, product);
                    double sell = Double.parseDouble(input);
                    if (!validPrice(sell)) throw new IllegalArgumentException("Price must be -1 or greater");
                    product.setSellPrice(sell);
                    product.setSellEnabled(sell >= 0);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openProductEditor(player, category, product);
                    break;
                case PRODUCT_SLOT:
                    requireProduct(category, product);
                    int slot = Integer.parseInt(input);
                    if (slot < 0 || slot >= category.getRows() * 9) throw new IllegalArgumentException("Slot is outside category inventory");
                    product.setSlot(slot);
                    plugin.getShopManager().saveCategory(category);
                    plugin.getAdminMenu().openProductEditor(player, category, product);
                    break;
                default: throw new IllegalArgumentException("Unsupported input");
            }
            player.sendMessage(ShopText.message(plugin, "admin-input-saved"));
        } catch (Exception ex) {
            player.sendMessage(ShopText.color("&cInvalid input: " + ex.getMessage() + ". Try again from the editor."));
            if (category != null && product != null) plugin.getAdminMenu().openProductEditor(player, category, product);
            else if (category != null) plugin.getAdminMenu().openCategoryEditor(player, category);
            else plugin.getAdminMenu().openMain(player);
        }
    }

    private void requireProduct(ShopCategory category, ShopProduct product) {
        if (category == null || product == null) throw new IllegalArgumentException("Product not found");
    }
    private boolean validPrice(double price) { return !Double.isNaN(price) && !Double.isInfinite(price) && price >= -1; }
}

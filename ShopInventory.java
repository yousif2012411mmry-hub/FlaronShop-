package com.flaron.shop;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ShopInventory implements InventoryHolder {
    public enum View { MAIN, CATEGORY, BUY, SELL, ADMIN_MAIN, ADMIN_CATEGORY, EDIT_CATEGORY, EDIT_PRODUCT }
    private final View view;
    private final String categoryId;
    private final String productId;
    private final int units;
    private Inventory inventory;

    public ShopInventory(View view, String categoryId, String productId, int units) {
        this.view = view;
        this.categoryId = categoryId;
        this.productId = productId;
        this.units = units;
    }
    public View getView() { return view; }
    public String getCategoryId() { return categoryId; }
    public String getProductId() { return productId; }
    public int getUnits() { return units; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    @Override public Inventory getInventory() { return inventory; }
}

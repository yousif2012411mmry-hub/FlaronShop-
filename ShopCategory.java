package com.flaron.shop;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ShopCategory {
    private final String id;
    private String name;
    private String icon;
    private int slot;
    private int rows;
    private boolean enabled;
    private final File file;
    private final List<ShopProduct> products = new ArrayList<ShopProduct>();

    public ShopCategory(String id, String name, String icon, int slot, int rows, boolean enabled, File file) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.slot = slot;
        this.rows = rows;
        this.enabled = enabled;
        this.file = file;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public File getFile() { return file; }
    public List<ShopProduct> getProducts() { return Collections.unmodifiableList(products); }
    public void addProduct(ShopProduct product) { products.add(product); }
    public void removeProduct(String productId) {
        for (int i = products.size() - 1; i >= 0; i--) {
            if (products.get(i).getId().equalsIgnoreCase(productId)) products.remove(i);
        }
    }
    public ShopProduct getProduct(String productId) {
        for (ShopProduct product : products) if (product.getId().equalsIgnoreCase(productId)) return product;
        return null;
    }
    public ShopProduct getProductAtSlot(int slot) {
        for (ShopProduct product : products) if (product.isEnabled() && product.getSlot() == slot) return product;
        return null;
    }
    public ShopProduct getAnyProductAtSlot(int slot) {
        for (ShopProduct product : products) if (product.getSlot() == slot) return product;
        return null;
    }
}

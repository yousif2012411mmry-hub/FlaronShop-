package com.flaron.shop;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ShopManager {
    private final FlaronShop plugin;
    private final Map<String, ShopCategory> categories = new LinkedHashMap<String, ShopCategory>();

    public ShopManager(FlaronShop plugin) { this.plugin = plugin; }

    public void loadCategories() {
        categories.clear();
        File folder = new File(plugin.getDataFolder(), "shop");
        if (!folder.exists()) folder.mkdirs();
        File[] files = folder.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".yml")) continue;
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            String fallbackId = file.getName().substring(0, file.getName().length() - 4).toLowerCase(Locale.ROOT);
            String id = yaml.getString("category.id", fallbackId);
            String name = yaml.getString("category.name", id);
            String icon = yaml.getString("category.icon", "CHEST");
            int slot = yaml.getInt("category.slot", 10);
            int rows = clamp(yaml.getInt("category.rows", 6), 1, 6);
            boolean enabled = yaml.getBoolean("category.enabled", true);
            ShopCategory category = new ShopCategory(id, name, icon, slot, rows, enabled, file);

            ConfigurationSection items = yaml.getConfigurationSection("items");
            if (items != null) {
                for (String productId : items.getKeys(false)) {
                    String path = "items." + productId + ".";
                    ShopProduct product = new ShopProduct(
                            productId,
                            yaml.getString(path + "name", productId),
                            yaml.getString(path + "material", "STONE"),
                            clamp(yaml.getInt(path + "amount", 1), 1, 64),
                            yaml.getDouble(path + "buy-price", -1),
                            yaml.getDouble(path + "sell-price", -1),
                            yaml.getInt(path + "slot", 0),
                            yaml.getBoolean(path + "buy-enabled", yaml.getDouble(path + "buy-price", -1) >= 0),
                            yaml.getBoolean(path + "sell-enabled", yaml.getDouble(path + "sell-price", -1) >= 0),
                            yaml.getBoolean(path + "enabled", true),
                            yaml.getString(path + "spawner-type", "")
                    );
                    category.addProduct(product);
                }
            }
            categories.put(id.toLowerCase(Locale.ROOT), category);
        }
    }

    public Collection<ShopCategory> getCategories() { return categories.values(); }
    public ShopCategory getCategory(String id) { return id == null ? null : categories.get(id.toLowerCase(Locale.ROOT)); }

    public void saveCategory(ShopCategory category) {
        if (category == null) return;
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("category.id", category.getId());
        yaml.set("category.name", category.getName());
        yaml.set("category.icon", category.getIcon());
        yaml.set("category.slot", category.getSlot());
        yaml.set("category.rows", category.getRows());
        yaml.set("category.enabled", category.isEnabled());
        for (ShopProduct product : category.getProducts()) {
            String path = "items." + product.getId() + ".";
            yaml.set(path + "name", product.getName());
            yaml.set(path + "material", product.getMaterial());
            yaml.set(path + "amount", product.getAmount());
            yaml.set(path + "buy-price", product.getBuyPrice());
            yaml.set(path + "sell-price", product.getSellPrice());
            yaml.set(path + "slot", product.getSlot());
            yaml.set(path + "buy-enabled", product.isBuyConfigured());
            yaml.set(path + "sell-enabled", product.isSellConfigured());
            yaml.set(path + "enabled", product.isEnabled());
            yaml.set(path + "spawner-type", product.getSpawnerType());
        }
        try {
            File file = category.getFile();
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            yaml.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not save category " + category.getId() + ": " + ex.getMessage());
        }
    }

    public void saveAll() { for (ShopCategory category : categories.values()) saveCategory(category); }

    public ShopCategory createCategory(String name, String icon) {
        String id = makeId(name);
        String base = id;
        int suffix = 2;
        while (categories.containsKey(id)) id = base + "_" + suffix++;
        File file = new File(new File(plugin.getDataFolder(), "shop"), id + ".yml");
        ShopCategory category = new ShopCategory(id, name, icon, firstFreeCategorySlot(), 6, true, file);
        categories.put(id, category);
        saveCategory(category);
        return category;
    }

    public ShopProduct createProduct(ShopCategory category, String name, String material) {
        if (category == null) return null;
        String id = makeId(name);
        String base = id;
        int suffix = 2;
        while (category.getProduct(id) != null) id = base + "_" + suffix++;
        ShopProduct product = new ShopProduct(id, name, material, 1, -1, -1,
                firstFreeProductSlot(category), false, false, true, "");
        category.addProduct(product);
        saveCategory(category);
        return product;
    }

    public void deleteProduct(ShopCategory category, String productId) {
        if (category == null) return;
        category.removeProduct(productId);
        saveCategory(category);
    }

    public void deleteCategory(String categoryId) {
        ShopCategory category = getCategory(categoryId);
        if (category == null) return;
        categories.remove(categoryId.toLowerCase(Locale.ROOT));
        if (category.getFile().exists() && !category.getFile().delete()) {
            plugin.getLogger().warning("Could not delete category file " + category.getFile().getName());
        }
    }

    public int firstFreeProductSlot(ShopCategory category) {
        boolean[] used = new boolean[Math.max(1, category.getRows() * 9)];
        for (ShopProduct product : category.getProducts()) {
            if (product.getSlot() >= 0 && product.getSlot() < used.length) used[product.getSlot()] = true;
        }
        for (int i = 0; i < used.length; i++) if (!used[i]) return i;
        return used.length - 1;
    }

    private int firstFreeCategorySlot() {
        boolean[] used = new boolean[54];
        for (ShopCategory category : categories.values()) if (category.getSlot() >= 0 && category.getSlot() < 54) used[category.getSlot()] = true;
        for (int i = 0; i < used.length; i++) if (!used[i]) return i;
        return 53;
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static String makeId(String value) {
        String id = value == null ? "item" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
        id = id.replaceAll("_+", "_");
        return id.isEmpty() ? "item" : id;
    }
}

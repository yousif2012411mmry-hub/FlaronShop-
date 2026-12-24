package com.flaron.shop;

public class ShopProduct {
    private final String id;
    private String name;
    private String material;
    private int amount;
    private double buyPrice;
    private double sellPrice;
    private int slot;
    private boolean buyEnabled;
    private boolean sellEnabled;
    private boolean enabled;
    private String spawnerType;

    public ShopProduct(String id, String name, String material, int amount, double buyPrice,
                       double sellPrice, int slot, boolean buyEnabled, boolean sellEnabled,
                       boolean enabled, String spawnerType) {
        this.id = id;
        this.name = name;
        this.material = material;
        this.amount = amount;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.slot = slot;
        this.buyEnabled = buyEnabled;
        this.sellEnabled = sellEnabled;
        this.enabled = enabled;
        this.spawnerType = spawnerType == null ? "" : spawnerType;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }
    public double getBuyPrice() { return buyPrice; }
    public void setBuyPrice(double buyPrice) { this.buyPrice = buyPrice; }
    public double getSellPrice() { return sellPrice; }
    public void setSellPrice(double sellPrice) { this.sellPrice = sellPrice; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public boolean isBuyEnabled() { return enabled && buyEnabled && buyPrice >= 0; }
    public void setBuyEnabled(boolean buyEnabled) { this.buyEnabled = buyEnabled; }
    public boolean isBuyConfigured() { return buyEnabled; }
    public boolean isSellEnabled() { return enabled && sellEnabled && sellPrice >= 0; }
    public void setSellEnabled(boolean sellEnabled) { this.sellEnabled = sellEnabled; }
    public boolean isSellConfigured() { return sellEnabled; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getSpawnerType() { return spawnerType; }
    public void setSpawnerType(String spawnerType) { this.spawnerType = spawnerType == null ? "" : spawnerType; }
    public boolean isSpawner() { return "SPAWNER".equalsIgnoreCase(material) && !spawnerType.isEmpty(); }
}

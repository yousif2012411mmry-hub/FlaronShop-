package com.flaron.shop;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public final class FlaronShop extends JavaPlugin {
    private static FlaronShop instance;
    private ShopManager shopManager;
    private ShopMenu shopMenu;
    private ShopAdminMenu adminMenu;
    private ShopEconomy economy;
    private ShopTransaction transaction;
    private AdminInput adminInput;
    private YamlConfiguration messages;

    private static final List<String> SHOP_FILES = Arrays.asList(
            "gear.yml", "brewing.yml", "food.yml", "spawners.yml",
            "farming.yml", "mobdrops.yml", "ores.yml"
    );

    @Override public void onEnable() {
        instance = this;
        loadPluginFiles();
        reloadMessages();
        shopManager = new ShopManager(this);
        shopManager.loadCategories();
        economy = new ShopEconomy(this);
        if (!economy.isReady()) getLogger().warning("Vault economy provider not found. Shop transactions are disabled until one is available.");
        transaction = new ShopTransaction(this);
        shopMenu = new ShopMenu(this);
        adminMenu = new ShopAdminMenu(this);
        adminInput = new AdminInput();

        if (getCommand("shop") == null || getCommand("shopadmin") == null) {
            getLogger().severe("Commands are missing from plugin.yml. Disabling FlaronShop.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("shop").setExecutor(new ShopCommand(this));
        getCommand("shopadmin").setExecutor(new ShopAdminCommand(this));
        getServer().getPluginManager().registerEvents(new ShopListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopAdminListener(this), this);
        getServer().getPluginManager().registerEvents(new ChatInputListener(this), this);
        getLogger().info("Loaded " + shopManager.getCategories().size() + " categories.");
        getLogger().info("FlaronShop enabled.");
    }

    @Override public void onDisable() {
        if (shopManager != null) shopManager.saveAll();
        if (adminInput != null) adminInput = new AdminInput();
        getLogger().info("FlaronShop disabled.");
        instance = null;
    }

    private void loadPluginFiles() {
        if (!getDataFolder().exists() && !getDataFolder().mkdirs()) getLogger().warning("Could not create plugin data folder.");
        saveDefaultConfig();
        File messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) saveResource("messages.yml", false);
        File shopFolder = new File(getDataFolder(), "shop");
        if (!shopFolder.exists()) shopFolder.mkdirs();
        for (String fileName : SHOP_FILES) {
            File shopFile = new File(shopFolder, fileName);
            if (!shopFile.exists()) saveResource("shop/" + fileName, false);
        }
    }

    public void reloadMessages() {
        File file = new File(getDataFolder(), "messages.yml");
        if (!file.exists()) saveResource("messages.yml", false);
        messages = YamlConfiguration.loadConfiguration(file);
    }

    public ShopManager getShopManager() { return shopManager; }
    public ShopMenu getShopMenu() { return shopMenu; }
    public ShopAdminMenu getAdminMenu() { return adminMenu; }
    public ShopEconomy getEconomy() { return economy; }
    public ShopTransaction getTransaction() { return transaction; }
    public AdminInput getAdminInput() { return adminInput; }
    public YamlConfiguration getMessages() { return messages; }
    public static FlaronShop getInstance() { return instance; }
}

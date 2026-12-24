package com.flaron.shop;

import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class ShopTransaction {
    private final FlaronShop plugin;
    public ShopTransaction(FlaronShop plugin) { this.plugin = plugin; }

    public void execute(Player player, ShopCategory category, ShopProduct product, boolean buying, int units) {
        if (category == null || product == null || !category.isEnabled() || !product.isEnabled()) {
            player.sendMessage(ShopText.message(plugin, "product-disabled"));
            return;
        }
        if (!buying && !plugin.getConfig().getBoolean("settings.selling.enabled", true)) {
            player.sendMessage(ShopText.message(plugin, "sell-disabled"));
            return;
        }
        if (!plugin.getEconomy().isReady()) plugin.getEconomy().setup();
        if (!plugin.getEconomy().isReady()) {
            player.sendMessage(ShopText.message(plugin, "economy-missing"));
            return;
        }
        if (buying && !product.isBuyEnabled()) {
            player.sendMessage(ShopText.message(plugin, "buy-disabled"));
            return;
        }
        if (!buying && !product.isSellEnabled()) {
            player.sendMessage(ShopText.message(plugin, "sell-disabled"));
            return;
        }
        int count = product.getAmount() * Math.max(1, Math.min(64, units));
        double price = (buying ? product.getBuyPrice() : product.getSellPrice()) * Math.max(1, Math.min(64, units));
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            player.sendMessage(ShopText.message(plugin, buying ? "buy-disabled" : "sell-disabled"));
            return;
        }

        if (buying) buy(player, product, count, price);
        else sell(player, product, count, price);
    }

    private void buy(Player player, ShopProduct product, int count, double price) {
        if (!canFit(player.getInventory(), product, count)) {
            player.sendMessage(ShopText.message(plugin, "inventory-full"));
            return;
        }
        EconomyResponse withdrawal = plugin.getEconomy().getProvider().withdrawPlayer(player, price);
        if (withdrawal == null || !withdrawal.transactionSuccess()) {
            player.sendMessage(ShopText.message(plugin, "not-enough-money"));
            return;
        }
        int remaining = give(player.getInventory(), product, count);
        if (remaining > 0) {
            remove(player.getInventory(), product, count - remaining);
            plugin.getEconomy().getProvider().depositPlayer(player, price);
            player.sendMessage(ShopText.message(plugin, "inventory-full"));
            return;
        }
        sendResult(player, "transaction-success-buy", product, count, price);
    }

    private void sell(Player player, ShopProduct product, int count, double price) {
        if (countItems(player.getInventory(), product) < count) {
            player.sendMessage(ShopText.message(plugin, "not-enough-items"));
            return;
        }
        remove(player.getInventory(), product, count);
        EconomyResponse deposit = plugin.getEconomy().getProvider().depositPlayer(player, price);
        if (deposit == null || !deposit.transactionSuccess()) {
            give(player.getInventory(), product, count);
            player.sendMessage(ShopText.message(plugin, "economy-missing"));
            return;
        }
        sendResult(player, "transaction-success-sell", product, count, price);
    }

    private int give(PlayerInventory inventory, ShopProduct product, int count) {
        int remaining = count;
        int max = Math.max(1, ItemFactory.productStack(product, 1).getMaxStackSize());
        while (remaining > 0) {
            int amount = Math.min(max, remaining);
            ItemStack stack = ItemFactory.productStack(product, amount);
            java.util.Map<Integer, ItemStack> leftovers = inventory.addItem(stack);
            if (!leftovers.isEmpty()) {
                for (ItemStack leftover : leftovers.values()) remaining -= (amount - leftover.getAmount());
                return remaining;
            }
            remaining -= amount;
        }
        return 0;
    }

    private int countItems(PlayerInventory inventory, ShopProduct product) {
        ItemStack wanted = ItemFactory.productStack(product, 1);
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack item = inventory.getItem(i);
            if (item != null && item.isSimilar(wanted)) count += item.getAmount();
        }
        return count;
    }

    private void remove(PlayerInventory inventory, ShopProduct product, int count) {
        ItemStack wanted = ItemFactory.productStack(product, 1);
        int remaining = count;
        for (int i = 0; i < 36 && remaining > 0; i++) {
            ItemStack item = inventory.getItem(i);
            if (item == null || !item.isSimilar(wanted)) continue;
            int take = Math.min(item.getAmount(), remaining);
            int newAmount = item.getAmount() - take;
            if (newAmount <= 0) inventory.setItem(i, null);
            else item.setAmount(newAmount);
            remaining -= take;
        }
    }

    private boolean canFit(PlayerInventory inventory, ShopProduct product, int count) {
        ItemStack wanted = ItemFactory.productStack(product, 1);
        int max = Math.max(1, wanted.getMaxStackSize());
        int capacity = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack item = inventory.getItem(i);
            if (item == null || item.getType() == Material.AIR) capacity += max;
            else if (item.isSimilar(wanted)) capacity += Math.max(0, item.getMaxStackSize() - item.getAmount());
        }
        return capacity >= count;
    }

    private void sendResult(Player player, String key, ShopProduct product, int amount, double price) {
        String message = ShopText.message(plugin, key)
                .replace("%amount%", String.valueOf(amount))
                .replace("%item%", product.getName())
                .replace("%price%", ShopText.formatPrice(price));
        player.sendMessage(message);
    }
}

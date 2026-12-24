package com.flaron.shop;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class ItemFactory {
    private ItemFactory() { }

    public static ItemStack productItem(ShopProduct product, int multiplier, boolean menu) {
        Material material = MaterialCompat.resolve(product.getMaterial());
        int amount = Math.max(1, Math.min(64, product.getAmount() * Math.max(1, multiplier)));
        ItemStack stack = new ItemStack(material, amount);
        applyLegacyData(stack, product.getMaterial());
        if (product.isSpawner()) applySpawnerType(stack, product.getSpawnerType());
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && menu) {
            meta.setDisplayName(ShopText.color("&e" + product.getName()));
            List<String> lore = new ArrayList<String>();
            lore.add(ShopText.color("&7Amount: &f" + product.getAmount()));
            lore.add(ShopText.color(product.isBuyEnabled() ? "&aBuy: &f" + ShopText.formatPrice(product.getBuyPrice()) : "&cBuying unavailable"));
            lore.add(ShopText.color(product.isSellEnabled() ? "&aSell: &f" + ShopText.formatPrice(product.getSellPrice()) : "&cSelling unavailable"));
            lore.add(ShopText.color("&8Left-click to buy | Right-click to sell"));
            meta.setLore(lore);
            stack.setItemMeta(meta);
        } else if (meta != null && product.isSpawner()) {
            meta.setDisplayName(ShopText.color("&f" + product.getName()));
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public static ItemStack productStack(ShopProduct product, int amount) {
        Material material = MaterialCompat.resolve(product.getMaterial());
        ItemStack stack = new ItemStack(material, Math.max(1, amount));
        applyLegacyData(stack, product.getMaterial());
        if (product.isSpawner()) applySpawnerType(stack, product.getSpawnerType());
        if (product.isSpawner()) {
            ItemMeta meta = stack.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ShopText.color("&f" + product.getName()));
                stack.setItemMeta(meta);
            }
        }
        return stack;
    }

    public static ItemStack simple(Material material, String name, String... loreLines) {
        ItemStack item = new ItemStack(material == null ? Material.STONE : material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ShopText.color(name));
            List<String> lore = new ArrayList<String>();
            for (String line : loreLines) lore.add(ShopText.color(line));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static void applyLegacyData(ItemStack stack, String originalMaterial) {
        if (stack == null || originalMaterial == null) return;
        String key = originalMaterial.toUpperCase();
        short data = 0;
        boolean useData = true;
        if (key.equals("LAPIS_LAZULI")) data = 4;
        else if (key.equals("COCOA_BEANS")) data = 3;
        else if (key.equals("TROPICAL_FISH")) data = 2;
        else if (key.equals("BLACK_DYE") || key.equals("GLOW_INK_SAC")) data = 0;
        else useData = false;
        if (useData) {
            try { stack.setDurability(data); } catch (Throwable ignored) { }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void applySpawnerType(ItemStack stack, String type) {
        try {
            Object meta = stack.getItemMeta();
            Class<?> blockStateMetaClass = Class.forName("org.bukkit.inventory.meta.BlockStateMeta");
            if (!blockStateMetaClass.isInstance(meta)) return;
            Method getBlockState = blockStateMetaClass.getMethod("getBlockState");
            Object state = getBlockState.invoke(meta);
            Class<?> entityTypeClass = Class.forName("org.bukkit.entity.EntityType");
            Object entityType = Enum.valueOf((Class<? extends Enum>) entityTypeClass.asSubclass(Enum.class), type.toUpperCase());
            Method setSpawnedType = state.getClass().getMethod("setSpawnedType", entityTypeClass);
            setSpawnedType.invoke(state, entityType);
            Class<?> blockStateClass = Class.forName("org.bukkit.block.BlockState");
            blockStateMetaClass.getMethod("setBlockState", blockStateClass).invoke(meta, state);
            stack.setItemMeta((ItemMeta) meta);
        } catch (Throwable ignored) {
            // On old server versions the spawner type may not be representable as an item meta.
        }
    }
}

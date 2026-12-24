package com.flaron.shop;

import org.bukkit.Material;

import java.util.HashMap;
import java.util.Map;

public final class MaterialCompat {
    private static final Map<String, String> LEGACY = new HashMap<String, String>();
    static {
        LEGACY.put("MELON_SLICE", "MELON");
        LEGACY.put("SPAWNER", "MOB_SPAWNER");
        LEGACY.put("LAPIS_LAZULI", "INK_SACK");
        LEGACY.put("COCOA_BEANS", "INK_SACK");
        LEGACY.put("BLACK_DYE", "INK_SACK");
        LEGACY.put("GLOW_INK_SAC", "INK_SACK");
        LEGACY.put("WHEAT_SEEDS", "SEEDS");
        LEGACY.put("NETHER_WART", "NETHER_STALK");
        LEGACY.put("RAW_BEEF", "BEEF");
        LEGACY.put("PORK", "PORKCHOP");
        LEGACY.put("SULPHUR", "GUNPOWDER");
        LEGACY.put("RED_ROSE", "POPPY");
        LEGACY.put("ENCHANTING_TABLE", "ENCHANTMENT_TABLE");
        LEGACY.put("GUNPOWDER", "SULPHUR");
        LEGACY.put("POPPY", "RED_ROSE");
        LEGACY.put("BEEF", "RAW_BEEF");
        LEGACY.put("PORKCHOP", "PORK");
        LEGACY.put("FIREWORK_ROCKET", "FIREWORK");
        LEGACY.put("EXPERIENCE_BOTTLE", "EXP_BOTTLE");
        LEGACY.put("END_CRYSTAL", "ENDER_CRYSTAL");
        LEGACY.put("TOTEM_OF_UNDYING", "GOLDEN_APPLE");
        LEGACY.put("CROSSBOW", "BOW");
        LEGACY.put("SHIELD", "IRON_INGOT");
        LEGACY.put("SHULKER_BOX", "CHEST");
        LEGACY.put("RESPAWN_ANCHOR", "OBSIDIAN");
        LEGACY.put("GLOW_BERRIES", "APPLE");
        LEGACY.put("SWEET_BERRIES", "APPLE");
        LEGACY.put("GLOW_INK_SAC", "INK_SACK");
        LEGACY.put("BLACK_DYE", "INK_SACK");
        LEGACY.put("POTATO", "POTATO_ITEM");
        LEGACY.put("CARROT", "CARROT_ITEM");
        LEGACY.put("BEETROOT", "BEETROOT_BLOCK");
        LEGACY.put("BEETROOT_SEEDS", "BEETROOT_SEEDS");
        LEGACY.put("COCOA_BEANS", "INK_SACK");
        LEGACY.put("PUFFERFISH", "RAW_FISH");
        LEGACY.put("TROPICAL_FISH", "RAW_FISH");
    }
    private MaterialCompat() { }

    public static Material resolve(String name) {
        if (name == null) return Material.STONE;
        String normalized = name.trim().toUpperCase().replace(' ', '_');
        Material material = Material.matchMaterial(normalized);
        if (material != null) return material;
        String alias = LEGACY.get(normalized);
        if (alias != null) {
            material = Material.matchMaterial(alias);
            if (material != null) return material;
        }
        return Material.STONE;
    }
}

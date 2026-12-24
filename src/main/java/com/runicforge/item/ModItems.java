package com.runicforge.item;

import com.runicforge.RunicForgeMod;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Rarity;
import net.minecraft.item.Items;

import java.util.function.Function;

public class ModItems {
    public static final Item ARCANE_COAL = register("arcane_coal", Item::new,
            new Item.Settings().rarity(Rarity.UNCOMMON));
    public static final Item BLANK_RUNE = register("blank_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.UNCOMMON));
    public static final Item FLAME_RUNE = register("flame_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.RARE).fireproof());
    public static final Item STORM_RUNE = register("storm_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.RARE));
    public static final Item VOID_RUNE = register("void_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.EPIC));
    public static final Item BLOOD_RUNE = register("blood_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.RARE));
    public static final Item FROST_RUNE = register("frost_rune", Item::new,
            new Item.Settings().maxCount(16).rarity(Rarity.RARE));

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, RunicForgeMod.id(name));
        return Items.register(key, factory, settings);
    }

    public static String getRuneId(Item item) {
        if (item == FLAME_RUNE) return "flame";
        if (item == STORM_RUNE) return "storm";
        if (item == VOID_RUNE) return "void";
        if (item == BLOOD_RUNE) return "blood";
        if (item == FROST_RUNE) return "frost";
        return null;
    }

    public static void register() {
        // Trigger static initialization
    }
}

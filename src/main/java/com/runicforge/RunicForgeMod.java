package com.runicforge;

import com.runicforge.block.ModBlocks;
import com.runicforge.component.ModComponents;
import com.runicforge.event.RuneEvents;
import com.runicforge.item.ModItems;
import com.runicforge.world.ModWorldGen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RunicForgeMod implements ModInitializer {
    public static final String MOD_ID = "runicforge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ItemGroup RUNIC_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(MOD_ID, "main"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModBlocks.RUNIC_FORGE))
                    .displayName(Text.translatable("itemGroup.runicforge.main"))
                    .entries((context, entries) -> {
                        entries.add(ModBlocks.RUNIC_FORGE);
                        entries.add(ModItems.ARCANE_COAL);
                        entries.add(ModItems.BLANK_RUNE);
                        entries.add(ModItems.FLAME_RUNE);
                        entries.add(ModItems.STORM_RUNE);
                        entries.add(ModItems.VOID_RUNE);
                        entries.add(ModItems.BLOOD_RUNE);
                        entries.add(ModItems.FROST_RUNE);
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        ModComponents.register();
        ModBlocks.register();
        ModItems.register();
        ModWorldGen.register();
        RuneEvents.register();
        LOGGER.info("Runic Forge initialized for Minecraft 1.21.6!");
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}

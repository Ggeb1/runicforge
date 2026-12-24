package com.runicforge.block;

import com.runicforge.RunicForgeMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.MapColor;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.BlockSoundGroup;

import java.util.function.Function;

public class ModBlocks {
    public static final Block RUNIC_FORGE = registerBlock(
            "runic_forge",
            RunicForgeBlock::new,
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.BLACK)
                    .requiresTool()
                    .strength(5.0f, 1200.0f)
                    .sounds(BlockSoundGroup.NETHERITE)
                    .luminance(state -> 11)
    );

    private static Block registerBlock(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        RegistryKey<Block> key = RegistryKey.of(RegistryKeys.BLOCK, RunicForgeMod.id(name));
        Block block = Blocks.register(key, factory, settings);
        Items.register(block);
        return block;
    }

    public static void register() {
        // Trigger static initialization
    }
}

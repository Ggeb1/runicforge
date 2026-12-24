package com.runicforge.world.feature;

import com.runicforge.RunicForgeMod;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;

public class DungeonHelper {
    public static void placeChest(StructureWorldAccess world, BlockPos pos, String lootTablePath, Random random) {
        world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 3);
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setLootTable(
                    RegistryKey.of(RegistryKeys.LOOT_TABLE, RunicForgeMod.id(lootTablePath)),
                    random.nextLong()
            );
        }
    }

    public static void placeSpawner(StructureWorldAccess world, BlockPos pos, EntityType<?> type, Random random) {
        world.setBlockState(pos, Blocks.SPAWNER.getDefaultState(), 3);
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof MobSpawnerBlockEntity spawner) {
            spawner.setEntityType(type, random);
        }
    }

    public static <T extends MobEntity> void spawnGuardian(StructureWorldAccess world, BlockPos pos, EntityType<T> type,
                                                           String name, Formatting color, boolean netherite) {
        T mob = type.create(world.toServerWorld(), SpawnReason.STRUCTURE);
        if (mob == null) return;
        mob.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
        mob.setCustomName(Text.literal(name).formatted(color));
        mob.setCustomNameVisible(true);
        mob.setPersistent();
        if (netherite) {
            mob.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
            mob.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
            mob.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        } else {
            mob.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            mob.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        }
        world.spawnEntity(mob);
    }
}

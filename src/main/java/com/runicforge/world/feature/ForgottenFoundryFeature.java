package com.runicforge.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class ForgottenFoundryFeature extends Feature<DefaultFeatureConfig> {
    public ForgottenFoundryFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        if (origin.getY() < 55 || origin.getY() > 140) return false;

        // 9x6x9 deepslate & polished blackstone foundry hall with lava trenches
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                for (int y = 0; y <= 5; y++) {
                    BlockPos p = origin.add(x, y, z);
                    boolean wall = Math.abs(x) == 4 || Math.abs(z) == 4;
                    boolean ceiling = y == 5;
                    boolean floor = y == 0;

                    if (floor) {
                        if ((Math.abs(x) == 2 && Math.abs(z) <= 2) || (Math.abs(z) == 2 && Math.abs(x) <= 2)) {
                            world.setBlockState(p, Blocks.LAVA.getDefaultState(), 3);
                        } else {
                            world.setBlockState(p, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), 3);
                        }
                    } else if (wall || ceiling) {
                        if (wall && y <= 2 && z == -4 && Math.abs(x) <= 1) {
                            world.setBlockState(p, Blocks.AIR.getDefaultState(), 3); // Entrance arch
                        } else if (wall && y == 2 && (Math.abs(x) == 4 && Math.abs(z) == 0)) {
                            world.setBlockState(p, Blocks.IRON_BARS.getDefaultState(), 3);
                        } else {
                            world.setBlockState(p,
                                    random.nextInt(4) == 0
                                            ? Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState()
                                            : Blocks.DEEPSLATE_BRICKS.getDefaultState(), 3);
                        }
                    } else {
                        world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
                    }
                }
            }
        }

        // Corner pillars & lanterns
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                world.setBlockState(origin.add(sx, 1, sz), Blocks.MAGMA_BLOCK.getDefaultState(), 3);
                world.setBlockState(origin.add(sx, 4, sz), Blocks.SOUL_LANTERN.getDefaultState(), 3);
            }
        }

        // Central altar, chest, spawner & guardian
        world.setBlockState(origin.add(0, 1, 2), Blocks.ANVIL.getDefaultState(), 3);
        DungeonHelper.placeChest(world, origin.add(0, 1, 3), "chests/forgotten_foundry", random);
        DungeonHelper.placeSpawner(world, origin.add(0, 1, 0), EntityType.WITHER_SKELETON, random);
        DungeonHelper.spawnGuardian(world, origin.add(1, 1, 1), EntityType.WITHER_SKELETON,
                "Пепельный страж", Formatting.GOLD, true);

        return true;
    }
}

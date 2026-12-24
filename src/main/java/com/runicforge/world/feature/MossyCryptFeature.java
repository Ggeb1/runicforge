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

public class MossyCryptFeature extends Feature<DefaultFeatureConfig> {
    public MossyCryptFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        if (origin.getY() < 60 || origin.getY() > 130) return false;

        // Compact 7x4x7 mossy stone crypt
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 0; y <= 4; y++) {
                    BlockPos p = origin.add(x, y, z);
                    boolean wall = Math.abs(x) == 3 || Math.abs(z) == 3;
                    boolean ceiling = y == 4;
                    boolean floor = y == 0;

                    if (floor || wall || ceiling) {
                        if (wall && z == -3 && Math.abs(x) <= 0 && y >= 1 && y <= 2) {
                            world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
                        } else {
                            world.setBlockState(p,
                                    random.nextInt(3) == 0
                                            ? Blocks.MOSSY_STONE_BRICKS.getDefaultState()
                                            : Blocks.STONE_BRICKS.getDefaultState(), 3);
                        }
                    } else {
                        world.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
                    }
                }
            }
        }

        world.setBlockState(origin.add(-2, 1, 2), Blocks.LANTERN.getDefaultState(), 3);
        world.setBlockState(origin.add(2, 1, 2), Blocks.LANTERN.getDefaultState(), 3);
        DungeonHelper.placeChest(world, origin.add(0, 1, 2), "chests/mossy_crypt", random);
        DungeonHelper.placeSpawner(world, origin.add(0, 1, 0), EntityType.ZOMBIE, random);
        DungeonHelper.spawnGuardian(world, origin.add(-1, 1, 1), EntityType.ZOMBIE,
                "Хранитель склепа", Formatting.BLUE, false);

        return true;
    }
}

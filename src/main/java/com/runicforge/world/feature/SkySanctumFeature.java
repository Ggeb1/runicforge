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

public class SkySanctumFeature extends Feature<DefaultFeatureConfig> {
    public SkySanctumFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        Random random = context.getRandom();
        BlockPos base = context.getOrigin().up(36);

        if (base.getY() > 260) return false;

        // Floating circular quartz & amethyst island
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 4.3) {
                    world.setBlockState(base.add(x, 0, z),
                            dist > 3.2 ? Blocks.QUARTZ_BRICKS.getDefaultState() : Blocks.AMETHYST_BLOCK.getDefaultState(), 3);
                    if (dist <= 3.0) {
                        world.setBlockState(base.add(x, -1, z), Blocks.END_STONE_BRICKS.getDefaultState(), 3);
                    }
                    if (dist <= 1.8) {
                        world.setBlockState(base.add(x, -2, z), Blocks.QUARTZ_BLOCK.getDefaultState(), 3);
                    }
                }
            }
        }

        // Four sky pillars with lanterns
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                for (int y = 1; y <= 4; y++) {
                    world.setBlockState(base.add(sx, y, sz), Blocks.QUARTZ_PILLAR.getDefaultState(), 3);
                }
                world.setBlockState(base.add(sx, 5, sz), Blocks.SOUL_LANTERN.getDefaultState(), 3);
            }
        }

        // Altar & loot chest + Breeze guardian
        world.setBlockState(base.add(0, 1, 0), Blocks.AMETHYST_CLUSTER.getDefaultState(), 3);
        DungeonHelper.placeChest(world, base.add(0, 1, 2), "chests/sky_sanctum", random);
        DungeonHelper.spawnGuardian(world, base.add(0, 1, -2), EntityType.BREEZE,
                "Страж небес", Formatting.AQUA, false);

        return true;
    }
}

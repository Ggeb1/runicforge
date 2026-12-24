package com.runicforge.block;

import com.runicforge.component.ModComponents;
import com.runicforge.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class RunicForgeBlock extends Block {
    public RunicForgeBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        int resonance = countResonance(world, pos);
        int xpCost = Math.max(1, 3 - resonance);

        if (player.isSneaking()) {
            player.sendMessage(
                    Text.translatable("message.runicforge.resonance", resonance, xpCost)
                            .formatted(Formatting.LIGHT_PURPLE),
                    true
            );
            return ActionResult.SUCCESS;
        }

        ItemStack mainHand = player.getMainHandStack();
        ItemStack offHand = player.getOffHandStack();

        String mainRune = ModItems.getRuneId(mainHand.getItem());
        String offRune = ModItems.getRuneId(offHand.getItem());

        ItemStack gear = null;
        ItemStack runeStack = null;
        String runeId = null;

        if (offRune != null && !mainHand.isEmpty() && mainRune == null) {
            gear = mainHand;
            runeStack = offHand;
            runeId = offRune;
        } else if (mainRune != null && !offHand.isEmpty() && offRune == null) {
            gear = offHand;
            runeStack = mainHand;
            runeId = mainRune;
        }

        if (gear == null || runeId == null) {
            player.sendMessage(
                    Text.translatable("message.runicforge.usage").formatted(Formatting.YELLOW),
                    true
            );
            return ActionResult.SUCCESS;
        }

        if (!gear.isDamageable()) {
            player.sendMessage(
                    Text.translatable("message.runicforge.not_gear").formatted(Formatting.RED),
                    true
            );
            return ActionResult.SUCCESS;
        }

        // Check Arcane Coal in inventory (skip in creative)
        if (!player.isCreative()) {
            int coalSlot = findArcaneCoalSlot(player);
            if (coalSlot == -1) {
                player.sendMessage(
                        Text.translatable("message.runicforge.no_coal").formatted(Formatting.RED),
                        true
                );
                return ActionResult.SUCCESS;
            }
            if (player.experienceLevel < xpCost) {
                player.sendMessage(
                        Text.translatable("message.runicforge.no_xp", xpCost).formatted(Formatting.RED),
                        true
                );
                return ActionResult.SUCCESS;
            }
            player.getInventory().getStack(coalSlot).decrement(1);
            player.addExperienceLevels(-xpCost);
            runeStack.decrement(1);
        }

        gear.set(ModComponents.RUNE_TYPE, runeId);

        if (world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.ENCHANT,
                    pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5,
                    30, 0.5, 0.4, 0.5, 0.1);
            serverWorld.spawnParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    12, 0.3, 0.3, 0.3, 0.05);
        }

        world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.9f, 1.1f);
        world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 1.0f, 1.2f);

        player.sendMessage(
                Text.translatable("message.runicforge.infused",
                        Text.translatable("tooltip.runicforge.rune." + runeId))
                        .formatted(Formatting.GREEN),
                true
        );

        return ActionResult.SUCCESS;
    }

    private int countResonance(World world, BlockPos center) {
        int found = 0;
        for (BlockPos p : BlockPos.iterate(center.add(-3, -1, -3), center.add(3, 3, 3))) {
            Block b = world.getBlockState(p).getBlock();
            if (b == Blocks.AMETHYST_CLUSTER || b == Blocks.SOUL_LANTERN || b == Blocks.AMETHYST_BLOCK) {
                found++;
                if (found >= 2) return 2; // Max discount = 2 levels (min cost 1)
            }
        }
        return found;
    }

    private int findArcaneCoalSlot(PlayerEntity player) {
        for (int i = 0; i < player.getInventory().size(); i++) {
            if (player.getInventory().getStack(i).isOf(ModItems.ARCANE_COAL)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
            double y = pos.getY() + 1.05;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.7;
            world.addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.03, 0.0);
        }
    }
}

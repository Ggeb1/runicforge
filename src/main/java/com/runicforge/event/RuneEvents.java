package com.runicforge.event;

import com.runicforge.component.ModComponents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class RuneEvents {
    public static void register() {
        // Combat rune effects
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient || !(entity instanceof LivingEntity target)) {
                return ActionResult.PASS;
            }
            ItemStack stack = player.getStackInHand(hand);
            String rune = stack.get(ModComponents.RUNE_TYPE);
            if (rune == null || rune.isEmpty()) {
                return ActionResult.PASS;
            }

            switch (rune) {
                case "flame" -> {
                    target.setOnFireFor(5.0f);
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.FLAME,
                                target.getX(), target.getY() + 1.0, target.getZ(),
                                15, 0.4, 0.4, 0.4, 0.05);
                    }
                    // Splash fire to nearby enemies
                    Box box = target.getBoundingBox().expand(2.5);
                    for (LivingEntity other : world.getEntitiesByClass(LivingEntity.class, box,
                            e -> e != player && e != target)) {
                        other.setOnFireFor(3.0f);
                    }
                }
                case "storm" -> {
                    boolean isCrit = player.fallDistance > 0.0f && !player.isOnGround() && !player.isTouchingWater();
                    if (isCrit && world.isSkyVisible(target.getBlockPos())
                            && !player.getItemCooldownManager().isCoolingDown(stack)) {
                        LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, net.minecraft.entity.SpawnReason.EVENT);
                        if (bolt != null) {
                            bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
                            world.spawnEntity(bolt);
                        }
                        player.getItemCooldownManager().set(stack, 120); // 6s cooldown
                    }
                }
                case "blood" -> {
                    player.heal(2.0f);
                    player.addExhaustion(2.0f);
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.DAMAGE_INDICATOR,
                                target.getX(), target.getY() + 1.0, target.getZ(),
                                6, 0.3, 0.3, 0.3, 0.05);
                    }
                }
                case "frost" -> {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1));
                    target.setFrozenTicks(120);
                    player.extinguish();
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.SNOWFLAKE,
                                target.getX(), target.getY() + 1.0, target.getZ(),
                                14, 0.4, 0.5, 0.4, 0.03);
                    }
                }
            }
            return ActionResult.PASS;
        });

        // Void rune short blink on right-click
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!"void".equals(stack.get(ModComponents.RUNE_TYPE))) {
                return ActionResult.PASS;
            }
            if (player.getItemCooldownManager().isCoolingDown(stack)) {
                return ActionResult.PASS;
            }
            if (!world.isClient) {
                Vec3d look = player.getRotationVector().normalize();
                Vec3d origin = player.getPos();
                Vec3d best = origin;
                for (int d = 1; d <= 5; d++) {
                    Vec3d candidate = origin.add(look.multiply(d));
                    BlockPos feet = BlockPos.ofFloored(candidate);
                    if (world.isAir(feet) && world.isAir(feet.up())) {
                        best = candidate;
                    } else {
                        break;
                    }
                }
                if (best.squaredDistanceTo(origin) > 1.0) {
                    if (world instanceof ServerWorld sw) {
                        sw.spawnParticles(ParticleTypes.PORTAL,
                                origin.x, origin.y + 1.0, origin.z,
                                20, 0.3, 0.5, 0.3, 0.2);
                    }
                    player.requestTeleport(best.x, best.y, best.z);
                    world.playSound(null, player.getBlockPos(),
                            SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8f, 1.1f);
                    player.getItemCooldownManager().set(stack, 80); // 4s cooldown
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });

        // Void rune pulls nearby dropped items when breaking blocks
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (world.isClient) return;
            ItemStack tool = player.getMainHandStack();
            if (!"void".equals(tool.get(ModComponents.RUNE_TYPE))) return;
            Box box = new Box(pos).expand(6.0);
            List<ItemEntity> drops = world.getEntitiesByClass(ItemEntity.class, box, e -> true);
            for (ItemEntity item : drops) {
                item.requestTeleport(player.getX(), player.getY() + 0.5, player.getZ());
                item.setPickupDelay(0);
            }
        });
    }
}

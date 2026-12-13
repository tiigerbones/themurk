package com.enchantedwisp.murk.core.cave;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.registry.Sounds;
import com.enchantedwisp.murk.util.lighting.LightSource;
import com.enchantedwisp.murk.util.tracker.LightLevelEvaluator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class LightDisruption {
    private static final int RADIUS = 6;
    private static final int GLOBAL_COOLDOWN = 15 * 20;
    private static final int BLOCK_COOLDOWN = 60 * 20;
    private static final int IDLE_RECHECK = 20;

    private LightDisruption() {}

    public static void tick(ServerPlayer player, ServerLevel level, MurkState state, DreadContext ctx) {
        if (!TheMurk.getConfig().disruption_enabled || !state.validEnv() || !ctx.isUnderground()) {
            return;
        }
        if (ctx.disruptionCooldown > 0 || ctx.ticks < ctx.nextDisruptionRoll) {
            return;
        }

        float dread = state.dread();
        boolean torchesAllowed = TheMurk.getConfig().disruption_popTorches && dread >= ((float) TheMurk.getConfig().disruption_torchPopThreshold);
        int interval;
        float chance;
        if (dread >= 90.0f) {
            interval = 15 * 20;
            chance = 0.30f;
        } else if (dread >= 70.0f) {
            interval = 20 * 20;
            chance = 0.20f;
        } else if (dread >= 40.0f || torchesAllowed) {
            interval = 30 * 20;
            chance = 0.10f;
        } else {
            ctx.nextDisruptionRoll = ctx.ticks + IDLE_RECHECK;
            return;
        }

        ctx.nextDisruptionRoll = ctx.ticks + interval;
        RandomSource random = player.getRandom();
        if (random.nextFloat() >= chance) {
            return;
        }

        boolean torchFirst = torchesAllowed && random.nextBoolean();
        boolean done = torchFirst && knockTorch(player, level, ctx, random);
        if (!done) {
            if (dread >= 90.0f) {
                done = suppressHeldLight(player, level, ctx, 5 * 20) || extinguishNearby(player, level, ctx);
            } else if (dread >= 70.0f) {
                done = extinguishNearby(player, level, ctx) || suppressHeldLight(player, level, ctx, 2 * 20);
            } else if (dread >= 40.0f) {
                done = suppressHeldLight(player, level, ctx, 2 * 20);
            }
        }
        if (!done && torchesAllowed && !torchFirst) {
            done = knockTorch(player, level, ctx, random);
        }

        if (done) {
            ctx.disruptionCooldown = GLOBAL_COOLDOWN;
        }
    }

    private static boolean suppressHeldLight(ServerPlayer player, ServerLevel level, DreadContext ctx, int ticks) {
        int heldLight = LightLevelEvaluator.getRawPlayerItemLightLevel(player);
        if (heldLight <= 0 || heldCandleLight(player) < heldLight) {
            return false;
        }
        ctx.suppressHeldLight(ticks);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.2f);
        return true;
    }

    private static int heldCandleLight(ServerPlayer player) {
        int max = 0;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (isCandle(stack)) {
                LightSource source = LightSource.get(stack.getItem());
                if (source != null) {
                    max = Math.max(max, source.luminance());
                }
            }
        }
        return max;
    }

    private static boolean isCandle(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractCandleBlock;
    }

    private static boolean extinguishNearby(ServerPlayer player, ServerLevel level, DreadContext ctx) {
        BlockPos target = pickBlock(player, level, ctx, state ->
                (state.getBlock() instanceof AbstractCandleBlock && state.getValue(AbstractCandleBlock.LIT))
                        || CampfireBlock.isLitCampfire(state));
        if (target == null) {
            return false;
        }

        BlockState state = level.getBlockState(target);
        if (state.getBlock() instanceof AbstractCandleBlock) {
            AbstractCandleBlock.extinguish(null, state, level, target);
        } else {
            level.setBlock(target, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL_IMMEDIATE);
            level.playSound(null, target, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, target);
        }
        markDisrupted(ctx, target);
        return true;
    }

    private static boolean knockTorch(ServerPlayer player, ServerLevel level, DreadContext ctx, RandomSource random) {
        if (random.nextBoolean()) {
            return knockHeldTorch(player, level, ctx, random) || popTorch(player, level, ctx);
        }
        return popTorch(player, level, ctx) || knockHeldTorch(player, level, ctx, random);
    }

    private static boolean shouldBreak(RandomSource random) {
        return random.nextFloat() < ((float) (TheMurk.getConfig().disruption_torchBreakChance / 100.0));
    }

    // Knocks one torch out of the player's hand (main hand first). It lands a short way off.
    private static boolean knockHeldTorch(ServerPlayer player, ServerLevel level, DreadContext ctx, RandomSource random) {
        InteractionHand hand = null;
        for (InteractionHand h : InteractionHand.values()) {
            if (isTorch(player.getItemInHand(h))) {
                hand = h;
                break;
            }
        }
        if (hand == null) {
            return false;
        }

        ItemStack held = player.getItemInHand(hand);
        ItemStack knocked = held.split(1);
        if (held.isEmpty()) {
            player.setItemInHand(hand, ItemStack.EMPTY);
        }

        if (shouldBreak(random)) {
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6f, 1.0f);
            level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getEyeY() - 0.4, player.getZ(), 8, 0.2, 0.1, 0.2, 0.02);
        } else {
            float angle = random.nextFloat() * ((float) Math.PI * 2.0f);
            ItemEntity item = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3, player.getZ(), knocked,
                    Math.sin(angle) * 0.25, 0.2, Math.cos(angle) * 0.25);
            item.setPickUpDelay(40);
            level.addFreshEntity(item);
            level.playSound(null, player.blockPosition(), Sounds.TORCH_KNOCK, SoundSource.PLAYERS, 0.6f, 0.9f + random.nextFloat() * 0.2f);
        }
        ctx.lightDirty = true;
        return true;
    }

    private static boolean isTorch(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof TorchBlock;
    }

    private static boolean popTorch(ServerPlayer player, ServerLevel level, DreadContext ctx) {
        BlockPos target = pickBlock(player, level, ctx, state -> state.getBlock() instanceof TorchBlock);
        if (target == null) {
            return false;
        }
        // Only this one torch: remove it without the loud break sound, drop it, and play a quiet knock.
        BlockState state = level.getBlockState(target);
        level.removeBlock(target, false);
        if (shouldBreak(player.getRandom())) {
            // Rarely the torch is lost: no drop, a hiss and more smoke.
            level.playSound(null, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.0f);
            level.sendParticles(ParticleTypes.SMOKE, target.getX() + 0.5, target.getY() + 0.6, target.getZ() + 0.5,
                    10, 0.15, 0.15, 0.15, 0.02);
        } else {
            Block.dropResources(state, level, target);
            level.playSound(null, target, Sounds.TORCH_KNOCK, SoundSource.BLOCKS, 0.6f, 0.9f + level.getRandom().nextFloat() * 0.2f);
            level.sendParticles(ParticleTypes.SMOKE, target.getX() + 0.5, target.getY() + 0.6, target.getZ() + 0.5,
                    4, 0.1, 0.1, 0.1, 0.01);
        }
        level.gameEvent(null, GameEvent.BLOCK_DESTROY, target);
        markDisrupted(ctx, target);
        return true;
    }

    private static BlockPos pickBlock(ServerPlayer player, ServerLevel level, DreadContext ctx, Predicate<BlockState> match) {
        BlockPos center = player.blockPosition();
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            Integer until = ctx.disruptedBlocks.get(pos.asLong());
            if (until != null && until > ctx.ticks) {
                continue;
            }
            if (match.test(level.getBlockState(pos))) {
                candidates.add(pos.immutable());
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(player.getRandom().nextInt(candidates.size()));
    }

    private static void markDisrupted(DreadContext ctx, BlockPos pos) {
        ctx.disruptedBlocks.put(pos.asLong(), ctx.ticks + BLOCK_COOLDOWN);
    }
}

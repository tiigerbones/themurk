package com.enchantedwisp.murk.core.cave;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.dread.DreadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class CaveGaze {
    private static final int LOOK_INTERVAL = 5;

    private CaveGaze() {}

    public static void tick(ServerPlayer player, ServerLevel level, MurkState state, DreadContext ctx) {
        if (ctx.warmTicks > 0 && !ctx.campfireCalming) ctx.warmTicks--;

        boolean active = TheMurk.getConfig().gaze_enabled && state.validEnv() && ctx.isUnderground();
        if (!active) {
            ctx.darkStareTicks = 0;
            ctx.campfireCalming = false;
            ctx.stareLingerTicks = 0;
            ctx.stareBonus = 0.0f;
            return;
        }

        if (ctx.ticks % LOOK_INTERVAL == 0) {
            // Sitting near a lit campfire calms you, wherever you look.
            ctx.campfireCalming = isNearLitCampfire(player, level, TheMurk.getConfig().gaze_campfireRange);
            if (ctx.campfireCalming) {
                ctx.warmTicks = MurkConfig.atLeastOneTick(TheMurk.getConfig().gaze_campfireGraceSeconds);
                ctx.darkStareTicks = 0;
                ctx.stareBonus = 0.0f;
                ctx.stareLingerTicks = 0;
            } else {
                look(player, level, ctx);
            }
        }

        // Fade the stare bonus once the player stops staring and the linger time runs out.
        if (ctx.darkStareTicks < MurkConfig.atLeastOneTick(TheMurk.getConfig().gaze_darkStareSeconds)) {
            if (ctx.stareLingerTicks > 0) {
                ctx.stareLingerTicks--;
            } else if (ctx.stareBonus > 0.0f) {
                ctx.stareBonus = Math.max(0.0f, ctx.stareBonus - ((float) TheMurk.getConfig().gaze_darkDecayPerSecond) / 20.0f);
            }
        }
    }

    // A lit campfire (any block in the campfires tag) within `radius` blocks of the player.
    // Campfires always have a block entity, so only the block entities of nearby loaded chunks are checked.
    private static boolean isNearLitCampfire(ServerPlayer player, ServerLevel level, double radius) {
        Vec3 center = player.position();
        double radiusSqr = radius * radius;
        int r = (int) Math.ceil(radius);
        BlockPos origin = player.blockPosition();
        int minChunkX = (origin.getX() - r) >> 4;
        int maxChunkX = (origin.getX() + r) >> 4;
        int minChunkZ = (origin.getZ() - r) >> 4;
        int maxChunkZ = (origin.getZ() + r) >> 4;

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (BlockEntity blockEntity : level.getChunk(cx, cz).getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (Vec3.atCenterOf(pos).distanceToSqr(center) <= radiusSqr
                            && CampfireBlock.isLitCampfire(blockEntity.getBlockState())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void look(ServerPlayer player, ServerLevel level, DreadContext ctx) {
        double range = TheMurk.getConfig().gaze_range;
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0f).scale(range));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));

        boolean hitBlock = hit.getType() == HitResult.Type.BLOCK;
        double distance = hitBlock ? eye.distanceTo(hit.getLocation()) : range;

        boolean lookingDown = player.getXRot() > TheMurk.getConfig().gaze_darkMaxDownAngle;
        boolean deep = !hitBlock || distance >= TheMurk.getConfig().gaze_darkMinDistance;
        if (!lookingDown && deep && isDarkView(level, hit, hitBlock, end)) {
            ctx.darkStareTicks += LOOK_INTERVAL;
            if (ctx.darkStareTicks >= MurkConfig.atLeastOneTick(TheMurk.getConfig().gaze_darkStareSeconds)) {
                // Staring into the dark away from the fire ends the warmth.
                ctx.warmTicks = 0;
                float gain = ((float) TheMurk.getConfig().gaze_darkFillPerSecond) * LOOK_INTERVAL / 20.0f;
                ctx.stareBonus = Math.min(((float) TheMurk.getConfig().gaze_darkMaxBonus), ctx.stareBonus + gain);
                ctx.stareLingerTicks = MurkConfig.atLeastOneTick(TheMurk.getConfig().gaze_darkLingerSeconds);
            }
        } else {
            ctx.darkStareTicks = 0;
        }
    }

    // Light is read in the open space in front of the block the gaze hits (a solid block itself reads 0),
    // or at the end of the ray if it hits nothing.
    private static boolean isDarkView(ServerLevel level, BlockHitResult hit, boolean hitBlock, Vec3 end) {
        BlockPos landing = hitBlock ? hit.getBlockPos().relative(hit.getDirection()) : BlockPos.containing(end);
        return level.getBrightness(LightLayer.BLOCK, landing) <= TheMurk.getConfig().gaze_darkLightLevel;
    }
}

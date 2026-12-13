package com.enchantedwisp.murk.core.cave;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.dread.DreadContext;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;

public final class SafeRoom {
    private static final int RECHECK_TICKS = 100;
    private static final Direction[] DIRECTIONS = Direction.values();

    private SafeRoom() {}

    public static boolean isSafe(ServerPlayer player, ServerLevel level, DreadContext ctx) {
        if (!TheMurk.getConfig().safeRoom_enabled) {
            ctx.roomCells = null;
            return false;
        }
        BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        boolean inLastRoom = ctx.roomCells != null && ctx.roomCells.contains(head.asLong());
        if (inLastRoom && ctx.ticks - ctx.roomCheckedAt < RECHECK_TICKS) {
            return ctx.safeRoom;
        }

        ctx.roomCheckedAt = ctx.ticks;
        LongOpenHashSet cells = new LongOpenHashSet();
        ctx.safeRoom = check(level, head, cells);
        ctx.roomCells = cells;
        return ctx.safeRoom;
    }

    private static boolean check(ServerLevel level, BlockPos start, LongOpenHashSet cells) {
        if (!isOpen(level, start, level.getBlockState(start))) {
            return false;
        }
        int maxSize = TheMurk.getConfig().safeRoom_maxSize;
        int minLight = TheMurk.getConfig().safeRoom_minLight;
        boolean hasDoor = false;
        int floorSpots = 0;

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        cells.add(start.asLong());
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();

        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            for (Direction dir : DIRECTIONS) {
                next.setWithOffset(pos, dir);
                long key = next.asLong();
                if (cells.contains(key)) continue;

                BlockState state = level.getBlockState(next);
                if (isDoorway(state)) {
                    hasDoor = true;
                    continue;
                }
                if (!isOpen(level, next, state)) {
                    if (dir == Direction.DOWN) {
                        // Open space resting on something solid: a spot where a mob could stand.
                        floorSpots++;
                        if (level.getBrightness(LightLayer.BLOCK, pos) < minLight) {
                            return false;
                        }
                    }
                    continue;
                }
                cells.add(key);
                if (cells.size() > maxSize) {
                    return false; // leaks into a bigger space: a cave, not a room
                }
                queue.add(next.immutable());
            }
        }

        if (cells.size() < TheMurk.getConfig().safeRoom_minSize || floorSpots == 0) {
            return false;
        }
        return hasDoor || !TheMurk.getConfig().safeRoom_requireDoor;
    }

    private static boolean isOpen(ServerLevel level, BlockPos pos, BlockState state) {
        return !isDoorway(state) && state.getCollisionShape(level, pos).isEmpty();
    }

    private static boolean isDoorway(BlockState state) {
        Block block = state.getBlock();
        return block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock;
    }
}

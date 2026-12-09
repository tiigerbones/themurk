package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.CampfireBlock;

// Underground (outside a safe room) a bed only works with a lit campfire nearby.
public final class UndergroundSleep {
    private UndergroundSleep() {}

    public static Player.BedSleepingProblem check(ServerPlayer player, BlockPos bedPos) {
        if (!TheMurk.getConfig().sleep_undergroundNeedsCampfire) {
            return null;
        }
        MurkState state = MurkAttachments.getState(player);
        DreadContext ctx = DreadContext.get(player);
        if (!state.validEnv() || !ctx.isUnderground()) {
            return null;
        }
        if (hasLitCampfire(player.level(), bedPos, TheMurk.getConfig().sleep_campfireRadius)) {
            return null;
        }
        return new Player.BedSleepingProblem(Component.translatable("message.murk.bed_needs_campfire"));
    }

    private static boolean hasLitCampfire(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            if (CampfireBlock.isLitCampfire(level.getBlockState(pos))) {
                return true;
            }
        }
        return false;
    }
}

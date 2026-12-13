package com.enchantedwisp.murk.core.cave;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.dread.DreadContext;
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
        //? if >=1.21 {
        if (hasLitCampfire(player.level(), bedPos, TheMurk.getConfig().sleep_campfireRadius)) {
            return null;
        }
        return new Player.BedSleepingProblem(Component.translatable("message.murk.bed_needs_campfire"));
        //?} else {
        /*if (hasLitCampfire(player.serverLevel(), bedPos, TheMurk.getConfig().sleep_campfireRadius)) {
            return null;
        }
        // 1.20.1's BedSleepingProblem is a fixed enum: show the message here and return one without text.
        player.displayClientMessage(Component.translatable("message.murk.bed_needs_campfire"), true);
        return Player.BedSleepingProblem.OTHER_PROBLEM;
        *///?}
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

package com.enchantedwisp.murk.core.cave;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.dread.DreadContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

public final class CaveDetector {
    private static final int CHECK_INTERVAL = 20;
    private static final int SWITCH_DELAY = 60;

    private CaveDetector() {}

    public static void update(ServerPlayer player, DreadContext ctx) {
        if (ctx.caveChecked && ctx.ticks % CHECK_INTERVAL != 0) {
            return;
        }

        //? if >=1.21 {
        boolean raw = isUnderground(player) && !SafeRoom.isSafe(player, player.level(), ctx);
        //?} else {
        /*boolean raw = isUnderground(player) && !SafeRoom.isSafe(player, player.serverLevel(), ctx);
        *///?}
        if (!ctx.caveChecked) {
            ctx.underground = raw;
            ctx.caveChecked = true;
            return;
        }

        // Only flip after a few seconds so a cave mouth doesn't flicker between states.
        if (raw != ctx.underground) {
            ctx.caveSwitchTicks += CHECK_INTERVAL;
            if (ctx.caveSwitchTicks >= SWITCH_DELAY) {
                ctx.underground = raw;
                ctx.caveSwitchTicks = 0;
            }
        } else {
            ctx.caveSwitchTicks = 0;
        }
    }

    public static boolean isUnderground(ServerPlayer player) {
        //? if >=1.21 {
        ServerLevel level = player.level();
        //?} else {
        /*ServerLevel level = player.serverLevel();
        *///?}
        BlockPos head = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
        if (level.getBrightness(LightLayer.SKY, head) > 0) {
            return false;
        }
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, head.getX(), head.getZ());
        return surface - head.getY() >= TheMurk.getConfig().dread_caveMinDepth;
    }
}

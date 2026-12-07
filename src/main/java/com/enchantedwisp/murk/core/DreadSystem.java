package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.util.ConfigCache;
import net.minecraft.server.level.ServerPlayer;

public final class DreadSystem {
    private DreadSystem() {}

    public static MurkState tick(ServerPlayer player, Phases phase, MurkState state) {
        float dread = state.dread();

        if (!ConfigCache.isDreadEnabled()) {
            dread = 0.0f;
        } else if (state.isInDarkness(ConfigCache.getLightThreshold())) {
            float fill = ConfigCache.getDreadFillPerSecond() / 20.0f;
            if (phase == Phases.GRASPED) {
                fill *= ConfigCache.getDreadGraspedFillMultiplier();
            }
            dread += fill;
        } else {
            dread -= ConfigCache.getDreadDrainPerSecond() / 20.0f;
        }

        state = state.withDread(dread);
        syncIfChanged(player, state.dread());
        return state;
    }

    public static int displayValue(float dread) {
        return (int) Math.floor(dread);
    }

    private static void syncIfChanged(ServerPlayer player, float dread) {
        int display = displayValue(dread);
        if (MurkAttachments.getDread(player) != display) {
            player.setAttached(MurkAttachments.DREAD, display);
        }
    }
}

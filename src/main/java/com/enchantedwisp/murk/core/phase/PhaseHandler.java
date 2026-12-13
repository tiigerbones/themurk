package com.enchantedwisp.murk.core.phase;

import com.enchantedwisp.murk.core.MurkState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public interface PhaseHandler {
    default MurkState onEnter(ServerPlayer player, MurkState state) {
        return state;
    }

    default MurkState onExit(ServerPlayer player, MurkState state) {
        return state;
    }

    default MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        return state;
    }
}

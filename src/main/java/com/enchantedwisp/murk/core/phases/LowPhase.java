package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class LowPhase implements PhaseHandler {
    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        return state.withDarkTicks(0);
    }

    @Override
    public MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        return state.withDarkTicks(state.darkTicks() + 1);
    }
}

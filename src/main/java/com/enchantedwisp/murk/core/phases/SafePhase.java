package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.registry.Effects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;

public class SafePhase implements PhaseHandler {
    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        player.removeEffect(Effects.MURKS_GRASP);
        if (state.ownsBlindness()) {
            player.removeEffect(MobEffects.BLINDNESS);
        }
        return state.resetProgress();
    }
}

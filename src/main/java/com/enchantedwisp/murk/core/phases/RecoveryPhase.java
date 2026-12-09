package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.registry.Effects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class RecoveryPhase implements PhaseHandler {

    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        int linger = MurkConfig.ticks(TheMurk.getConfig().effect_murksGraspPersistenceTime);

        player.removeEffect(Effects.MURKS_GRASP);
        if (linger > 0) {
            player.addEffect(new MobEffectInstance(Effects.MURKS_GRASP, linger, 0, false, true,
                    TheMurk.getConfig().effect_showGraspIcon));
        }

        if (state.ownsBlindness()) {
            player.removeEffect(MobEffects.BLINDNESS);
            if (linger > 0) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, linger, 0, false, false));
            }
        }

        return state.withRecoveryTicks(linger);
    }

    @Override
    public MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        return state.withRecoveryTicks(Math.max(0, state.recoveryTicks() - 1));
    }
}

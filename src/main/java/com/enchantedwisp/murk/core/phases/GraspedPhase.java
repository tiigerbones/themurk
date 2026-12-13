package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.core.StalkerSpawner;
import com.enchantedwisp.murk.core.SwipeSystem;
import com.enchantedwisp.murk.registry.Effects;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class GraspedPhase implements PhaseHandler {
    private static final int RAMP_TIME_TICKS = 1200;

    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        boolean freshGrasp = state.graspTicks() == 0;

        if (freshGrasp && TheMurk.getConfig().general_enableWarningText) {
            player.sendSystemMessage(
                    Component.translatable("message.murk.grasped").withStyle(style -> style.withColor(0xFF5555)),
                    true
            );
        }

        player.removeEffect(Effects.MURKS_GRASP);
        applyGrasp(player);
        state = applyBlindness(player, state);

        if (freshGrasp) {
            state = state.withDamageCooldown(SwipeSystem.firstDelayTicks());
        }
        state = state.withDread(MurkState.MAX_DREAD);
        return state.withRecoveryTicks(0);
    }

    @Override
    public MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        if (!player.hasEffect(Effects.MURKS_GRASP)) {
            applyGrasp(player);
        }
        state = applyBlindness(player, state);

        state = state.withGraspTicks(state.graspTicks() + 1);

        int cooldown = state.damageCooldown() - 1;
        int tellLead = SwipeSystem.tellLeadTicks();
        if (tellLead > 1 && cooldown == tellLead) {
            SwipeSystem.sendTell(player);
        }
        if (cooldown <= 0) {
            float progress = Math.min(1.0f, (float) state.graspTicks() / RAMP_TIME_TICKS);
            float damage = TheMurk.getConfig().effect_baseDamage
                    + (TheMurk.getConfig().effect_maxDamage - TheMurk.getConfig().effect_baseDamage) * progress;

            if (StalkerSpawner.isBusy(player)) {
                cooldown = 1;
            } else {
                if (!StalkerSpawner.trySend(player, level, damage)) {
                    SwipeSystem.swipe(player, level, state, damage);
                }
                cooldown = SwipeSystem.nextIntervalTicks(player, state);
            }
        }
        return state.withDamageCooldown(cooldown);
    }

    private static void applyGrasp(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(Effects.MURKS_GRASP, MobEffectInstance.INFINITE_DURATION, 0, false, true,
                TheMurk.getConfig().effect_showGraspIcon));
    }

    private static MurkState applyBlindness(ServerPlayer player, MurkState state) {
        if (!TheMurk.getConfig().effect_blindnessEnabled) {
            return state;
        }
        if (!player.hasEffect(MobEffects.BLINDNESS)) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, MobEffectInstance.INFINITE_DURATION, 0, false, false));
            return state.withOwnsBlindness(true);
        }
        return state;
    }
}

package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.registry.DamageTypes;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.util.ConfigCache;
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

        if (freshGrasp && ConfigCache.isWarningTextEnabled()) {
            player.sendSystemMessage(
                    Component.translatable("message.murk.grasped").withStyle(style -> style.withColor(0xFF5555)),
                    true
            );
        }

        // Replace any finite RECOVERY copy with the infinite one.
        player.removeEffect(Effects.MURKS_GRASP);
        applyGrasp(player);
        state = applyBlindness(player, state);

        if (freshGrasp) {
            state = state.withDamageCooldown(ConfigCache.getDamageIntervalTicks());
        }
        return state.withDarkTicks(0).withRecoveryTicks(0);
    }

    @Override
    public MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        // Re-apply if milk, a command or another mod cleared it.
        if (!player.hasEffect(Effects.MURKS_GRASP)) {
            applyGrasp(player);
        }
        state = applyBlindness(player, state);

        state = state.withGraspTicks(state.graspTicks() + 1);

        int cooldown = state.damageCooldown() - 1;
        if (cooldown <= 0) {
            float progress = Math.min(1.0f, (float) state.graspTicks() / RAMP_TIME_TICKS);
            float damage = ConfigCache.getBaseDamage()
                    + (ConfigCache.getMaxDamage() - ConfigCache.getBaseDamage()) * progress;

            if (damage > 0.0f) {
                player.hurtServer(level, DamageTypes.of(level), damage);
                TheMurk.LOGGER.debug("Applied Murk damage to {}: {} (progress={})",
                        player.getName().getString(), damage, progress);
            }
            cooldown = ConfigCache.getDamageIntervalTicks();
        }
        return state.withDamageCooldown(cooldown);
    }

    private static void applyGrasp(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(Effects.MURKS_GRASP, MobEffectInstance.INFINITE_DURATION, 0, false, true));
    }

    private static MurkState applyBlindness(ServerPlayer player, MurkState state) {
        if (!ConfigCache.isBlindnessEnabled()) {
            return state;
        }
        if (!player.hasEffect(MobEffects.BLINDNESS)) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, MobEffectInstance.INFINITE_DURATION, 0, false, false));
            return state.withOwnsBlindness(true);
        }
        return state;
    }
}

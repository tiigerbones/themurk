package com.enchantedwisp.murk.core.grasp;

import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.registry.DamageTypes;
import com.enchantedwisp.murk.platform.MurkPlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class SwipeSystem {
    private SwipeSystem() {}

    public static int firstDelayTicks() {
        return MurkConfig.atLeastOneTick(TheMurk.getConfig().swipe_firstDelay);
    }

    public static int nextIntervalTicks(ServerPlayer player, MurkState state) {
        float dreadFraction = state.dread() / MurkState.MAX_DREAD;
        int base = Math.round(Mth.lerp(dreadFraction,
                MurkConfig.atLeastOneTick(TheMurk.getConfig().swipe_interval), MurkConfig.atLeastOneTick(TheMurk.getConfig().swipe_intervalAtMaxDread)));
        int extra = MurkConfig.ticks(TheMurk.getConfig().swipe_intervalRandom);
        if (extra > 0) {
            base += player.getRandom().nextInt(extra + 1);
        }
        return Math.max(1, base);
    }

    // Ticks before a swipe at which the warning cue plays; 0 = no cue.
    public static int tellLeadTicks() {
        return MurkConfig.ticks(TheMurk.getConfig().swipe_tellLead);
    }

    // Something closing in: the client plays a growl and quick steps just before the strike.
    public static void sendTell(ServerPlayer player) {
        MurkPlatform.send(player, AttackTellPayload.INSTANCE);
    }

    public static void swipe(ServerPlayer player, ServerLevel level, MurkState state, float damage) {
        // Mostly from behind and the sides.
        float fromYaw = player.getYRot() + 180.0f + (player.getRandom().nextFloat() - 0.5f) * 200.0f;
        swipe(player, level, state, damage, fromYaw);
    }

    // fromYaw: the direction (as a yaw) from the player toward whatever struck them.
    public static void swipe(ServerPlayer player, ServerLevel level, MurkState state, float damage, float fromYaw) {
        float dreadFraction = state.dread() / MurkState.MAX_DREAD;
        float strength = 0.6f + 0.4f * dreadFraction;

        if (damage > 0.0f) {
            //? if >=1.21 {
            player.hurtServer(level, DamageTypes.of(level), damage);
            //?} else {
            /*player.hurt(DamageTypes.of(level), damage);
            *///?}
        }

        int slowTicks = MurkConfig.ticks(TheMurk.getConfig().swipe_slownessDuration);
        if (slowTicks > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, slowTicks, 1, false, false));
        }

        // Brief blindness only if the player can still see; never touches the Murk's own Blindness.
        int blindTicks = MurkConfig.ticks(TheMurk.getConfig().swipe_blindnessDuration);
        if (blindTicks > 0 && !player.hasEffect(MobEffects.BLINDNESS)) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blindTicks, 0, false, false));
        }

        MurkPlatform.send(player, new SwipePayload(fromYaw, strength));

        TheMurk.LOGGER.debug("Murk swipe on {}: damage={}, strength={}", player.getName().getString(), damage, strength);
    }
}

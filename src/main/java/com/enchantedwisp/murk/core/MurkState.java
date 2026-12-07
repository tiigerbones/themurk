package com.enchantedwisp.murk.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Per-player server-side Murk state. Immutable: always replace it through
 * {@link MurkAttachments#STATE} so it is saved with the player.
 *
 * @param darkTicks      ticks spent in darkness during LOW_LIGHT / WARNING buildup
 * @param graspTicks     ticks spent GRASPED; drives the damage ramp and survives brief RECOVERY
 * @param damageCooldown ticks until the next Grasp damage hit
 * @param recoveryTicks  ticks left in RECOVERY before the player is SAFE
 * @param ownsBlindness  true when the Blindness currently on the player was applied by the Murk
 * @param dread          Dread level, 0 to {@link #MAX_DREAD}; the client sees it rounded via {@link MurkAttachments#DREAD}
 * @param cachedLight    last evaluated effective light level, -1 when not evaluated yet (not saved)
 * @param validEnv       last evaluated environment check (not saved)
 */
public record MurkState(
        int darkTicks,
        int graspTicks,
        int damageCooldown,
        int recoveryTicks,
        boolean ownsBlindness,
        float dread,
        int cachedLight,
        boolean validEnv
) {
    public static final float MAX_DREAD = 100.0f;

    public static final MurkState DEFAULT = new MurkState(0, 0, 0, 0, false, 0.0f, -1, true);

    public static final Codec<MurkState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("dark_ticks", 0).forGetter(MurkState::darkTicks),
            Codec.INT.optionalFieldOf("grasp_ticks", 0).forGetter(MurkState::graspTicks),
            Codec.INT.optionalFieldOf("damage_cooldown", 0).forGetter(MurkState::damageCooldown),
            Codec.INT.optionalFieldOf("recovery_ticks", 0).forGetter(MurkState::recoveryTicks),
            Codec.BOOL.optionalFieldOf("owns_blindness", false).forGetter(MurkState::ownsBlindness),
            Codec.FLOAT.optionalFieldOf("dread", 0.0f).forGetter(MurkState::dread)
    ).apply(instance, (dark, grasp, cooldown, recovery, blindness, dread) ->
            new MurkState(dark, grasp, cooldown, recovery, blindness, dread, -1, true)));

    public MurkState withDarkTicks(int value) {
        return new MurkState(value, graspTicks, damageCooldown, recoveryTicks, ownsBlindness, dread, cachedLight, validEnv);
    }

    public MurkState withGraspTicks(int value) {
        return new MurkState(darkTicks, value, damageCooldown, recoveryTicks, ownsBlindness, dread, cachedLight, validEnv);
    }

    public MurkState withDamageCooldown(int value) {
        return new MurkState(darkTicks, graspTicks, value, recoveryTicks, ownsBlindness, dread, cachedLight, validEnv);
    }

    public MurkState withRecoveryTicks(int value) {
        return new MurkState(darkTicks, graspTicks, damageCooldown, value, ownsBlindness, dread, cachedLight, validEnv);
    }

    public MurkState withOwnsBlindness(boolean value) {
        return new MurkState(darkTicks, graspTicks, damageCooldown, recoveryTicks, value, dread, cachedLight, validEnv);
    }

    public MurkState withDread(float value) {
        float clamped = Math.clamp(value, 0.0f, MAX_DREAD);
        return new MurkState(darkTicks, graspTicks, damageCooldown, recoveryTicks, ownsBlindness, clamped, cachedLight, validEnv);
    }

    public MurkState withEvaluation(int light, boolean valid) {
        return new MurkState(darkTicks, graspTicks, damageCooldown, recoveryTicks, ownsBlindness, dread, light, valid);
    }

    /**
     * Clears phase progress (dark buildup, ramp, timers). Keeps Dread, which drains on its own,
     * and the cached light evaluation.
     */
    public MurkState resetProgress() {
        return new MurkState(0, 0, 0, 0, false, dread, cachedLight, validEnv);
    }

    /** True when the last evaluation found the player in a valid environment below the light threshold. */
    public boolean isInDarkness(int threshold) {
        return validEnv && cachedLight >= 0 && cachedLight < threshold;
    }
}

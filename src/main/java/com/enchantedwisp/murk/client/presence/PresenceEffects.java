package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.client.ScreenEffectManager;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.core.Phases;
import com.enchantedwisp.murk.registry.Sounds;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public final class PresenceEffects {
    private static final RandomSource RANDOM = RandomSource.create();

    /** Vignette moves toward its target this much per tick: creeps in, clears fast. */
    private static final float VIGNETTE_RISE_PER_TICK = 0.02f;
    private static final float VIGNETTE_FALL_PER_TICK = 0.15f;

    private static float vignette;
    private static float prevVignette;
    private static float dreadFraction;
    private static int ticks;
    private static int soundCooldown;
    private static int pulseCooldown;
    private static FootstepWalker walker;

    private PresenceEffects() {}

    public static void tick(Minecraft client, LocalPlayer player, Phases phase, int dread) {
        ticks++;
        dreadFraction = Math.clamp(dread / 100.0f, 0.0f, 1.0f);

        prevVignette = vignette;
        float target = targetVignette(phase);
        float step = target > vignette ? VIGNETTE_RISE_PER_TICK : VIGNETTE_FALL_PER_TICK;
        vignette += Math.clamp(target - vignette, -step, step);

        MurkClientConfig settings = MurkClientSettings.get();
        tickPresenceSounds(client, player, phase, settings);
        tickShakePulses(phase, settings);
    }

    public static void reset() {
        vignette = 0.0f;
        prevVignette = 0.0f;
        dreadFraction = 0.0f;
        soundCooldown = 0;
        pulseCooldown = 0;
        walker = null;
    }

    public static float getVignette(float partialTick) {
        float base = Mth.lerp(partialTick, prevVignette, vignette);
        if (base <= 0.0f) return 0.0f;
        float pulse = 1.0f + 0.15f * dreadFraction * Mth.sin((ticks + partialTick) * 0.15f);
        return Math.clamp(base * pulse, 0.0f, 1.0f);
    }

    private static float targetVignette(Phases phase) {
        float phaseBonus = switch (phase) {
            case SAFE -> -1.0f; // safe light: clear entirely
            case LOW_LIGHT -> 0.0f;
            case WARNING -> 0.1f;
            case GRASPED -> 0.3f;
            case RECOVERY -> 0.15f;
        };
        if (phaseBonus < 0.0f) return 0.0f;
        return Math.clamp(dreadFraction * 0.55f + phaseBonus, 0.0f, 0.85f);
    }

    private static void tickPresenceSounds(Minecraft client, LocalPlayer player, Phases phase, MurkClientConfig settings) {
        if (!settings.presenceSoundsEnabled || phase == Phases.SAFE) {
            walker = null; // safe light: whatever was out there is gone
            return;
        }

        // One thing moving at a time: let the current walk finish first.
        if (walker != null) {
            if (!walker.tick(client, player, RANDOM)) {
                walker = null;
                soundCooldown = 100 - (int) (50 * dreadFraction) + RANDOM.nextInt(60);
            }
            return;
        }

        if (soundCooldown > 0) {
            soundCooldown--;
            return;
        }
        if (dreadFraction < 0.1f) return;

        float chancePerTick = 0.004f + 0.02f * dreadFraction;
        if (RANDOM.nextFloat() >= chancePerTick) return;

        float roll = RANDOM.nextFloat();
        if (dreadFraction >= 0.75f && roll < 0.25f) {
            // High Dread: an occasional single close, wet or shifting sound instead of steps.
            playSingleCue(client, player);
            soundCooldown = 60 + RANDOM.nextInt(40);
        } else if (dreadFraction >= 0.3f && roll < 0.55f) {
            walker = FootstepWalker.scurry(player, Sounds.PRESENCE_SCURRY, dreadFraction, RANDOM);
        } else {
            walker = FootstepWalker.heavy(player, Sounds.PRESENCE_STEP, dreadFraction, RANDOM);
        }
    }

    private static void playSingleCue(Minecraft client, LocalPlayer player) {
        SoundEvent sound = RANDOM.nextBoolean() ? Sounds.PRESENCE_CLOTH : Sounds.PRESENCE_WET;

        float yawRad = (player.getYRot() + 180.0f + (RANDOM.nextFloat() - 0.5f) * 120.0f) * Mth.DEG_TO_RAD;
        float dist = 2.5f + RANDOM.nextFloat() * 2.5f;
        double x = player.getX() - Mth.sin(yawRad) * dist;
        double z = player.getZ() + Mth.cos(yawRad) * dist;
        float pitch = 0.8f + RANDOM.nextFloat() * 0.2f;

        client.getSoundManager().play(new SimpleSoundInstance(
                sound, SoundSource.HOSTILE, 0.7f, pitch, SoundInstance.createUnseededRandom(),
                x, player.getY() + 0.5, z));
    }

    private static void tickShakePulses(Phases phase, MurkClientConfig settings) {
        if (phase != Phases.GRASPED || !settings.screenShakeEnabled || settings.screenShakeStrength <= 0.0f) {
            pulseCooldown = 40;
            return;
        }
        if (--pulseCooldown > 0) return;

        float intensity = (0.35f + 0.65f * dreadFraction) * settings.screenShakeStrength;
        ScreenEffectManager.applyScreenShake(intensity, 14);
        pulseCooldown = 60 - (int) (30 * dreadFraction) + RANDOM.nextInt(20);
    }
}

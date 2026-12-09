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
    private static final float VIGNETTE_RISE_PER_TICK = 0.03f;
    private static final float VIGNETTE_FALL_PER_TICK = 0.15f;
    // Share of walks before the Grasp that come with a growl.
    private static final float GROWL_CHANCE = 0.3f;

    private static float vignette;
    private static float prevVignette;
    private static float dreadFraction;
    private static float eyeOpen;
    private static float prevEyeOpen;
    private static int ticks;
    private static int soundCooldown;
    private static int pulseCooldown;
    private static FootstepWalker walker;
    private static boolean caveWalker;

    private static int flashColor;
    private static float flashAlpha;
    private static float prevFlashAlpha;
    private static float flashFadePerTick;

    private PresenceEffects() {}

    public static void tick(Minecraft client, LocalPlayer player, Phases phase, int dread) {
        ticks++;
        dreadFraction = Math.clamp(dread / 100.0f, 0.0f, 1.0f);

        prevFlashAlpha = flashAlpha;
        flashAlpha = Math.max(0.0f, flashAlpha - flashFadePerTick);

        prevEyeOpen = eyeOpen;
        if (phase.isGrasped()) {
            // Grasped means full Dread: the eye snaps wide open.
            eyeOpen = dreadFraction;
        } else {
            // Catch up quickly on big jumps, ease in on small changes.
            float gap = dreadFraction - eyeOpen;
            eyeOpen += Math.clamp(gap * 0.25f, -0.05f, 0.08f);
            if (Math.abs(dreadFraction - eyeOpen) < 0.002f) eyeOpen = dreadFraction;
        }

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
        eyeOpen = 0.0f;
        prevEyeOpen = 0.0f;
        soundCooldown = 0;
        pulseCooldown = 0;
        walker = null;
        caveWalker = false;
        flashAlpha = 0.0f;
        prevFlashAlpha = 0.0f;
    }

    // The Murk takes hold: a whoosh rushing in from behind and a dark flash.
    public static void onGraspTakesHold(Minecraft client, LocalPlayer player) {
        float yawRad = (player.getYRot() + 180.0f) * Mth.DEG_TO_RAD;
        double x = player.getX() - Mth.sin(yawRad) * 2.0f;
        double z = player.getZ() + Mth.cos(yawRad) * 2.0f;
        client.getSoundManager().play(new SimpleSoundInstance(
                Sounds.APPROACH, SoundSource.HOSTILE, 1.0f, 0.7f, SoundInstance.createUnseededRandom(),
                x, player.getEyeY(), z));

        flash(0x000000, 0.85f, 18);
    }

    public static void onSwipe(Minecraft client, LocalPlayer player, float fromYaw, float strength) {
        MurkClientConfig settings = MurkClientSettings.get();
        float yawRad = fromYaw * Mth.DEG_TO_RAD;
        float dirX = -Mth.sin(yawRad);
        float dirZ = Mth.cos(yawRad);

        client.getSoundManager().play(new SimpleSoundInstance(
                Sounds.SWIPE, SoundSource.HOSTILE, 1.0f, 0.95f + RANDOM.nextFloat() * 0.1f,
                SoundInstance.createUnseededRandom(),
                player.getX() + dirX * 1.5f, player.getEyeY(), player.getZ() + dirZ * 1.5f));

        // Stagger away from the side the swipe came from.
        player.push(-dirX * 0.35f * strength, 0.1f, -dirZ * 0.35f * strength);

        if (settings.screenShakeEnabled && settings.screenShakeStrength > 0.0f) {
            ScreenEffectManager.applyScreenShake((2.0f + strength) * settings.screenShakeStrength, 12);
        }
        flash(0x6A0000, 0.35f + 0.25f * strength, 10);
    }

    // A swipe is moments away: a low growl close behind, then quick steps rushing in.
    // Plays even with presence sounds off, since it is the player's only warning.
    public static void onAttackTell(Minecraft client, LocalPlayer player) {
        float yawRad = (player.getYRot() + 180.0f + (RANDOM.nextFloat() - 0.5f) * 140.0f) * Mth.DEG_TO_RAD;
        double x = player.getX() - Mth.sin(yawRad) * 5.0f;
        double z = player.getZ() + Mth.cos(yawRad) * 5.0f;
        // growl sound w.i.p
        // client.getSoundManager().play(new SimpleSoundInstance(
        //         Sounds.PRESENCE_GROWL, SoundSource.HOSTILE, 0.9f, 0.75f + RANDOM.nextFloat() * 0.1f,
        //         SoundInstance.createUnseededRandom(), x, player.getEyeY(), z));

        // Replace whatever was wandering about with the rush.
        walker = FootstepWalker.closing(player, Sounds.PRESENCE_STEP, RANDOM);
        caveWalker = false;
    }

    // Resting at the cave floor: a short, faint walk far off. Skipped if something is already moving.
    public static void onCaveSteps(LocalPlayer player) {
        if (!MurkClientSettings.get().presenceSoundsEnabled || walker != null) return;
        walker = maybeGrowl(maybeFast(FootstepWalker.distant(player, Sounds.PRESENCE_STEP, RANDOM)));
        caveWalker = true;
    }

    private static void flash(int rgb, float alpha, int fadeTicks) {
        if (!MurkClientSettings.get().screenFlashEnabled) return;
        if (alpha < flashAlpha) return;
        flashColor = rgb;
        flashAlpha = alpha;
        prevFlashAlpha = alpha;
        flashFadePerTick = alpha / Math.max(1, fadeTicks);
    }

    // ARGB for this frame's full-screen flash, or 0 when there is none.
    public static int getFlashColor(float partialTick) {
        float alpha = Mth.lerp(partialTick, prevFlashAlpha, flashAlpha);
        if (alpha <= 0.01f) return 0;
        int a = (int) (Math.clamp(alpha, 0.0f, 1.0f) * 255.0f);
        return (a << 24) | (flashColor & 0xFFFFFF);
    }

    public static float getVignette(float partialTick) {
        float base = Mth.lerp(partialTick, prevVignette, vignette);
        if (base <= 0.0f) return 0.0f;
        float pulse = 1.0f + 0.15f * dreadFraction * Mth.sin((ticks + partialTick) * 0.15f);
        return Math.clamp(base * pulse, 0.0f, 1.0f);
    }

    // Smoothed Dread for the hotbar eye: opens slowly, closes a bit faster.
    public static float getEyeOpenness(float partialTick) {
        return Math.clamp(Mth.lerp(partialTick, prevEyeOpen, eyeOpen), 0.0f, 1.0f);
    }

    public static int getTicks() {
        return ticks;
    }

    private static float targetVignette(Phases phase) {
        float phaseBonus = switch (phase) {
            case SAFE -> -1.0f; // lit: only lingering Dread shows (e.g. the cave floor)
            case LOW_LIGHT -> 0.0f;
            case WARNING -> 0.1f;
            case GRASPED -> 0.3f;
            case RECOVERY -> 0.15f;
        };
        // Eased curve: low and mid Dread already show clearly, the top end still builds.
        float eased = (float) Math.pow(dreadFraction, 0.6);
        if (phaseBonus < 0.0f) return Math.clamp(eased * 0.5f, 0.0f, 0.85f);
        return Math.clamp(eased * 0.6f + phaseBonus, 0.0f, 0.85f);
    }

    private static void tickPresenceSounds(Minecraft client, LocalPlayer player, Phases phase, MurkClientConfig settings) {
        if (!settings.presenceSoundsEnabled) {
            walker = null;
            return;
        }
        if (phase == Phases.SAFE) {
            // Safe light: whatever was out there is gone, except the distant cave walker.
            if (walker != null && (!caveWalker || !walker.tick(client, player, RANDOM))) {
                walker = null;
            }
            return;
        }

        // One thing moving at a time: let the current walk finish first.
        if (walker != null) {
            if (phase.isGrasped()) {
                walker.cancelGrowl(); // no growls once it has hold of you
            }
            if (!walker.tick(client, player, RANDOM)) {
                walker = null;
                soundCooldown = Math.round((100 - (int) (50 * dreadFraction) + RANDOM.nextInt(60)) / frequency(settings));
            }
            return;
        }

        if (soundCooldown > 0) {
            soundCooldown--;
            return;
        }
        if (dreadFraction < 0.1f) return;

        float chancePerTick = (0.004f + 0.02f * dreadFraction) * frequency(settings);
        if (RANDOM.nextFloat() >= chancePerTick) return;

        float roll = RANDOM.nextFloat();
        if (dreadFraction >= 0.75f && roll < 0.25f) {
            // High Dread: an occasional single close shifting sound instead of steps.
            playSingleCue(client, player);
            soundCooldown = Math.round((60 + RANDOM.nextInt(40)) / frequency(settings));
        } else {
            walker = maybeFast(FootstepWalker.heavy(player, Sounds.PRESENCE_STEP, dreadFraction, RANDOM));
            if (!phase.isGrasped()) {
                maybeGrowl(walker);
            }
        }
        caveWalker = false;
    }

    // How often presence walks start, relative to the original pacing (1.0).
    private static float frequency(MurkClientConfig settings) {
        return Math.max(0.1f, settings.presenceStepFrequency);
    }

    private static FootstepWalker maybeFast(FootstepWalker w) {
        return RANDOM.nextFloat() < MurkClientSettings.get().presenceFastStepChance ? w.fast(RANDOM) : w;
    }

    private static FootstepWalker maybeGrowl(FootstepWalker w) {
        // growl sound w.i.p
        // return RANDOM.nextFloat() < GROWL_CHANCE ? w.withGrowl(Sounds.PRESENCE_GROWL, RANDOM) : w;
        return w;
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

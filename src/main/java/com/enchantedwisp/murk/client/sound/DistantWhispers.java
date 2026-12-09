package com.enchantedwisp.murk.client.sound;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;

/**
 * Whispers far away in the dark from {@link #DREAD_THRESHOLD} Dread up, one at a time. Paced like the
 * presence footsteps (and follows their frequency setting), but a bit less often.
 */
@Environment(EnvType.CLIENT)
public final class DistantWhispers {
    public static final int DREAD_THRESHOLD = 30;
    // Whispers come this much as often as presence walks.
    private static final float RATE_VS_STEPS = 0.75f;

    private static final RandomSource RANDOM = RandomSource.create();

    private static DistantWhisperSound current;
    private static int cooldown;
    private static boolean active;

    private DistantWhispers() {}

    public static void tick(Minecraft client, LocalPlayer player, int dread) {
        MurkClientConfig settings = MurkClientSettings.get();
        float volume = settings.whisperVolume;
        boolean wasActive = active;
        active = dread >= DREAD_THRESHOLD && volume > 0.0f;

        if (current != null && (current.isStopped() || !client.getSoundManager().isActive(current))) {
            current = null;
        }
        if (!active) {
            return;
        }
        float dreadFraction = Math.clamp(dread / 100.0f, 0.0f, 1.0f);
        float rate = Math.max(0.1f, settings.presenceStepFrequency) * RATE_VS_STEPS;
        if (!wasActive) {
            // A few seconds of quiet before the first whisper.
            cooldown = 60 + RANDOM.nextInt(80);
        }
        if (current != null) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        // Same curve as the presence walks: rarer at low Dread, more often as it climbs.
        float chancePerTick = (0.004f + 0.02f * dreadFraction) * rate;
        if (RANDOM.nextFloat() >= chancePerTick) {
            return;
        }

        current = new DistantWhisperSound(player, RANDOM, volume);
        client.getSoundManager().play(current);
        cooldown = Math.round((100 - (int) (50 * dreadFraction) + RANDOM.nextInt(60)) / rate);
    }

    static boolean isActive() {
        return active;
    }

    public static void reset(Minecraft client) {
        if (current != null) {
            client.getSoundManager().stop(current);
        }
        current = null;
        active = false;
        cooldown = 0;
    }
}

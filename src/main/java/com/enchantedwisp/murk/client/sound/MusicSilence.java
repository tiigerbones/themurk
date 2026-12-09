package com.enchantedwisp.murk.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

/**
 * Deafening silence: once Dread reaches {@link #DREAD_THRESHOLD}, vanilla music is cut and kept from
 * starting again (see MusicManagerMixin) until Dread drops back below it.
 */
@Environment(EnvType.CLIENT)
public final class MusicSilence {
    public static final int DREAD_THRESHOLD = 50;

    private static boolean silenced;

    private MusicSilence() {}

    public static void tick(Minecraft client, int dread) {
        boolean shouldSilence = dread >= DREAD_THRESHOLD;
        if (shouldSilence && !silenced) {
            // Hard cut, no fade: the sudden quiet is the point.
            client.getMusicManager().stopPlaying();
        }
        silenced = shouldSilence;
    }

    // Left the world or died: let music behave normally again.
    public static void clear() {
        silenced = false;
    }

    public static boolean isSilenced() {
        return silenced;
    }
}

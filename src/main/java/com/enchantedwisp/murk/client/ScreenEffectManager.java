package com.enchantedwisp.murk.client;

import net.minecraft.util.Mth;
import com.enchantedwisp.murk.util.screenshake.ScreenShakeInstance;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ScreenEffectManager {
    private static final float[] NO_OFFSET = {0.0f, 0.0f};
    private static ScreenShakeInstance activeShake = null;

    public static void applyScreenShake(float intensity, int durationTicks) {
        intensity = Mth.clamp(intensity, 0.0f, 3.0f);
        durationTicks = Mth.clamp(durationTicks, 1, 100);
        if (activeShake == null || intensity >= activeShake.getIntensity()) {
            activeShake = new ScreenShakeInstance(intensity, durationTicks);
        }
    }

    public static void tick() {
        if (activeShake != null) {
            activeShake.tick();
            if (activeShake.isFinished()) {
                activeShake = null;
            }
        }
    }

    public static void clear() {
        activeShake = null;
    }

    public static float[] getCameraShakeOffsets(float partialTick) {
        return activeShake != null ? activeShake.getOffsets(partialTick) : NO_OFFSET;
    }
}

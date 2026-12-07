package com.enchantedwisp.murk.util.screenshake;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;

import java.util.Random;

@Environment(EnvType.CLIENT)
public class ScreenShakeInstance {
    private final float intensity;
    private final int maxDuration;
    private final Random random = new Random();
    private int ticksRemaining;

    private float prevYaw, prevPitch;
    private float yaw, pitch;

    public ScreenShakeInstance(float intensity, int durationTicks) {
        this.intensity = intensity;
        this.maxDuration = durationTicks;
        this.ticksRemaining = durationTicks;
    }

    public void tick() {
        prevYaw = yaw;
        prevPitch = pitch;
        if (ticksRemaining > 0) {
            ticksRemaining--;
            float fade = (float) ticksRemaining / (float) maxDuration;
            yaw = (random.nextFloat() - 0.5f) * 2.0f * intensity * fade;
            pitch = (random.nextFloat() - 0.5f) * 2.0f * intensity * fade;
        } else {
            yaw = 0.0f;
            pitch = 0.0f;
        }
    }

    public boolean isFinished() {
        return ticksRemaining <= 0 && yaw == 0.0f && pitch == 0.0f;
    }

    public float getIntensity() {
        return intensity;
    }

    public float[] getOffsets(float partialTick) {
        return new float[] {
                Mth.lerp(partialTick, prevYaw, yaw),
                Mth.lerp(partialTick, prevPitch, pitch)
        };
    }
}

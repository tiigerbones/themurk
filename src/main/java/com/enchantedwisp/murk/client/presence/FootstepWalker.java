package com.enchantedwisp.murk.client.presence;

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
final class FootstepWalker {
    private final SoundEvent sound;
    private final int stepInterval;
    private final float stride;
    private final float volume;
    private final float basePitch;

    private double x;
    private double z;
    private float headingRad;
    private int stepsLeft;
    private int ticksUntilStep;
    private boolean leftFoot;

    private FootstepWalker(SoundEvent sound, double x, double z, float headingRad, int steps,
                           int stepInterval, float stride, float volume, float basePitch) {
        this.sound = sound;
        this.x = x;
        this.z = z;
        this.headingRad = headingRad;
        this.stepsLeft = steps;
        this.stepInterval = stepInterval;
        this.stride = stride;
        this.volume = volume;
        this.basePitch = basePitch;
        this.ticksUntilStep = 0;
    }

    static FootstepWalker heavy(LocalPlayer player, SoundEvent sound, float dreadFraction, RandomSource random) {
        float distance = Mth.lerp(dreadFraction, 11.0f, 5.0f) + random.nextFloat() * 2.0f;
        float approach = dreadFraction > 0.6f ? 0.35f : 0.0f;
        return create(player, sound, distance, approach, random,
                5 + random.nextInt(5),                 // 5-9 steps
                13 + random.nextInt(5),                // one step every 0.65-0.85 s
                1.2f,                                  // wide stride
                Mth.lerp(dreadFraction, 0.35f, 0.6f),
                0.72f + random.nextFloat() * 0.1f);    // low, heavy
    }

    static FootstepWalker scurry(LocalPlayer player, SoundEvent sound, float dreadFraction, RandomSource random) {
        float distance = Mth.lerp(dreadFraction, 8.0f, 3.5f) + random.nextFloat() * 2.0f;
        return create(player, sound, distance, 0.0f, random,
                8 + random.nextInt(8),                 // 8-15 steps
                2 + random.nextInt(2),                 // one step every 0.1-0.15 s
                0.4f,                                  // short stride
                Mth.lerp(dreadFraction, 0.2f, 0.35f),
                1.3f + random.nextFloat() * 0.2f);     // small and light
    }

    private static FootstepWalker create(LocalPlayer player, SoundEvent sound, float distance, float approach,
                                         RandomSource random, int steps, int interval, float stride,
                                         float volume, float pitch) {
        // Start somewhere behind the player, within 70 degrees either side.
        float angleDeg = player.getYRot() + 180.0f + (random.nextFloat() - 0.5f) * 140.0f;
        float angleRad = angleDeg * Mth.DEG_TO_RAD;
        double startX = player.getX() - Mth.sin(angleRad) * distance;
        double startZ = player.getZ() + Mth.cos(angleRad) * distance;

        // Walk sideways around the player (perpendicular to the line to them), turned
        // toward them by the approach amount.
        float towardPlayer = angleRad + Mth.PI;
        float sideways = towardPlayer + (random.nextBoolean() ? Mth.HALF_PI : -Mth.HALF_PI);
        float heading = sideways + (towardPlayer - sideways) * approach;

        return new FootstepWalker(sound, startX, startZ, heading, steps, interval, stride, volume, pitch);
    }

    /** Plays the next step when due. Returns false once the walk is over. */
    boolean tick(Minecraft client, LocalPlayer player, RandomSource random) {
        if (stepsLeft <= 0) return false;
        if (--ticksUntilStep > 0) return true;

        // Small drift in direction and timing so it doesn't sound mechanical.
        headingRad += (random.nextFloat() - 0.5f) * 0.3f;
        x += -Mth.sin(headingRad) * stride;
        z += Mth.cos(headingRad) * stride;

        leftFoot = !leftFoot;
        float pitch = basePitch * (leftFoot ? 0.97f : 1.03f);
        client.getSoundManager().play(new SimpleSoundInstance(
                sound, SoundSource.HOSTILE, volume, pitch, SoundInstance.createUnseededRandom(),
                x, player.getY(), z));

        stepsLeft--;
        ticksUntilStep = stepInterval + (random.nextFloat() < 0.2f ? 1 : 0);
        return stepsLeft > 0;
    }
}

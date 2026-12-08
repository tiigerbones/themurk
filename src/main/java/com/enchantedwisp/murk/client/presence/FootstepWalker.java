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
    private int stepInterval;
    private float stride;
    private float turnJitter = 0.3f;
    private final float volume;
    private final float basePitch;

    private double x;
    private double z;
    private float headingRad;
    private int stepsLeft;
    private int ticksUntilStep;
    private boolean leftFoot;

    private SoundEvent growl;
    private int growlAtStepsLeft = -1;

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

    // Right before a strike: quick, close steps heading almost straight for the player.
    static FootstepWalker closing(LocalPlayer player, SoundEvent sound, RandomSource random) {
        float distance = 6.0f + random.nextFloat() * 2.0f;
        return create(player, sound, distance, 0.85f, random,
                4 + random.nextInt(3),                 // 4-6 steps
                5 + random.nextInt(2),                 // one step every 0.25-0.3 s
                1.3f,
                0.65f,
                0.75f + random.nextFloat() * 0.08f);
    }

    // Far off and faint, passing by rather than coming closer: for resting in a lit cave.
    static FootstepWalker distant(LocalPlayer player, SoundEvent sound, RandomSource random) {
        float distance = 12.0f + random.nextFloat() * 4.0f;
        return create(player, sound, distance, 0.0f, random,
                4 + random.nextInt(4),                 // 4-7 steps
                14 + random.nextInt(5),                // one step every 0.7-0.9 s
                1.2f,
                0.25f,
                0.7f + random.nextFloat() * 0.1f);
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

    // Something darting around quickly: many short, fast steps that change direction a lot.
    FootstepWalker fast(RandomSource random) {
        this.stepsLeft = 8 + random.nextInt(6);        // 8-13 steps
        this.stepInterval = 4 + random.nextInt(3);     // one step every 0.2-0.3 s
        this.stride = 1.5f;
        this.turnJitter = 0.9f;
        return this;
    }

    // Whatever is walking growls once, at a random point during the walk.
    FootstepWalker withGrowl(SoundEvent growlSound, RandomSource random) {
        this.growl = growlSound;
        this.growlAtStepsLeft = 1 + random.nextInt(Math.max(1, stepsLeft));
        return this;
    }

    void cancelGrowl() {
        growlAtStepsLeft = -1;
    }

    /** Plays the next step when due. Returns false once the walk is over. */
    boolean tick(Minecraft client, LocalPlayer player, RandomSource random) {
        if (stepsLeft <= 0) return false;
        if (--ticksUntilStep > 0) return true;

        // Small drift in direction and timing so it doesn't sound mechanical.
        headingRad += (random.nextFloat() - 0.5f) * turnJitter;
        x += -Mth.sin(headingRad) * stride;
        z += Mth.cos(headingRad) * stride;

        leftFoot = !leftFoot;
        float pitch = basePitch * (leftFoot ? 0.97f : 1.03f);
        client.getSoundManager().play(new SimpleSoundInstance(
                sound, SoundSource.HOSTILE, volume, pitch, SoundInstance.createUnseededRandom(),
                x, player.getY(), z));

        if (growl != null && stepsLeft == growlAtStepsLeft) {
            client.getSoundManager().play(new SimpleSoundInstance(
                    growl, SoundSource.HOSTILE, Math.min(1.0f, volume * 1.6f), 0.9f + random.nextFloat() * 0.2f,
                    SoundInstance.createUnseededRandom(), x, player.getY() + 1.5, z));
            growlAtStepsLeft = -1;
        }

        stepsLeft--;
        ticksUntilStep = stepInterval + (random.nextFloat() < 0.2f ? 1 : 0);
        return stepsLeft > 0;
    }
}

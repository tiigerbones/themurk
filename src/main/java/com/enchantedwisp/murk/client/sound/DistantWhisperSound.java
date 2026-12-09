package com.enchantedwisp.murk.client.sound;

import com.enchantedwisp.murk.registry.Sounds;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

/**
 * One whisper far off in the dark. It circles part of the way around the player while it plays and
 * drifts a little closer or further, so it never sits still in one spot.
 */
@Environment(EnvType.CLIENT)
public class DistantWhisperSound extends AbstractTickableSoundInstance {
    private static final float MIN_RADIUS = 14.0f;
    private static final float MAX_RADIUS = 34.0f;
    private static final int FADE_OUT_TICKS = 10;
    // The clips run about 2-2.6 seconds; the sweep is spread over roughly that long.
    private static final float SWEEP_TICKS = 50.0f;

    private final Player player;
    private final float angularSpeed;
    private final float radiusDrift;
    private final float heightOffset;
    private final float baseVolume;
    private float angle;
    private float radius;
    private int fadeTicks = -1;

    public DistantWhisperSound(Player player, RandomSource random, float baseVolume) {
        super(Sounds.DISTANT_WHISPERS, SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.player = player;
        this.baseVolume = baseVolume;
        this.looping = false;
        this.delay = 0;
        this.volume = baseVolume;
        // Low and slow to a little high and thin.
        this.pitch = 0.6f + random.nextFloat() * 0.65f;

        this.angle = random.nextFloat() * Mth.TWO_PI;
        float sweep = (45.0f + random.nextFloat() * 75.0f) * Mth.DEG_TO_RAD;
        this.angularSpeed = sweep / SWEEP_TICKS * (random.nextBoolean() ? 1.0f : -1.0f);
        this.radius = 18.0f + random.nextFloat() * 12.0f;
        this.radiusDrift = (random.nextFloat() - 0.5f) * 0.2f;
        this.heightOffset = (random.nextFloat() - 0.5f) * 6.0f;
        updatePosition();
    }

    @Override
    public void tick() {
        if (!player.isAlive() || player.isRemoved()) {
            stop();
            return;
        }

        if (fadeTicks < 0 && !DistantWhispers.isActive()) {
            fadeTicks = 0;
        }
        if (fadeTicks >= 0) {
            fadeTicks++;
            volume = baseVolume * Math.max(0.0f, 1.0f - fadeTicks / (float) FADE_OUT_TICKS);
            if (fadeTicks >= FADE_OUT_TICKS) {
                stop();
                return;
            }
        }

        angle += angularSpeed;
        radius = Math.clamp(radius + radiusDrift, MIN_RADIUS, MAX_RADIUS);
        updatePosition();
    }

    private void updatePosition() {
        this.x = player.getX() + Mth.cos(angle) * radius;
        this.y = player.getEyeY() + heightOffset;
        this.z = player.getZ() + Mth.sin(angle) * radius;
    }
}

package com.enchantedwisp.murk.client.sound;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.ClientMurkState;
import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.phase.Phases;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.registry.Sounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

public class PhaseSoundInstance extends AbstractTickableSoundInstance {

    private static final int FADE_IN_TICKS = 40;   // 2 seconds
    private static final int FADE_OUT_TICKS = 20;  // 1 second
    // Lowest level the persistence fade reaches, so the vanish at the end stays audible.
    private static final float FADE_FLOOR = 0.25f;

    private final Player player;

    private int fadeTimer = 0;
    private boolean fadingOut = false;
    private float fadeOutFrom = 0.0f;
    // Persistence fade state, reset whenever the phase is not RECOVERY.
    private int recoveryTicks = -1;
    private int lingerTotal = 0;
    private float lingerLevel = 1.0f;

    public PhaseSoundInstance(Player player) {
        super(Sounds.MURK_WHISPERS,
                SoundSource.HOSTILE,
                SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0f;
        this.pitch = 1.0f;
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    @Override
    public boolean canStartSilent() {
        // Starts at volume 0 and fades in; without this the sound engine would skip it.
        return true;
    }

    public void beginFadeOut() {
        if (!fadingOut) {
            fadingOut = true;
            fadeTimer = 0;
            // Fade out from wherever the volume is now (already low after the persistence fade).
            fadeOutFrom = this.volume;
        }
    }

    public void stopImmediately() {
        stop();
    }

    // The whisper level right now (before any fade-out step this tick), for the vanish sound.
    public float currentVolume() {
        return fadingOut ? fadeOutFrom : this.volume;
    }

    public boolean isFadingOut() {
        return fadingOut;
    }

    @Override
    public void tick() {

        if (!player.isAlive()) {
            beginFadeOut();
        }

        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();

        if (fadingOut) {

            fadeTimer++;

            float progress = fadeTimer / (float) FADE_OUT_TICKS;
            this.volume = fadeOutFrom * (float) Math.cos(progress * Math.PI * 0.5);

            if (this.volume < 0F) {
                this.volume = 0F;
            }

            if (fadeTimer >= FADE_OUT_TICKS) {
                this.stop();
            }

            return;
        }

        float target = maxVolume() * lingerFactor();
        if (fadeTimer < FADE_IN_TICKS) {
            fadeTimer++;
            float progress = fadeTimer / (float) FADE_IN_TICKS;
            this.volume = target * (float) Math.sin(progress * Math.PI * 0.5);
        } else {
            this.volume = target;
        }
    }

    // 1 while grasped. During RECOVERY it falls from 1 to FADE_FLOOR over the effect persistence time, counted
    // with the client's own ticks. The length is read once from the lingering Murk's Grasp effect (so it
    // follows the server's setting), falling back to this game's own config if no effect shows up.
    // The level only ever goes down within one RECOVERY, so nothing can make the whispers swell again.
    private float lingerFactor() {
        Phases phase = ClientMurkState.phase();
        if (phase == Phases.GRASPED) {
            // Grasped (again): full volume, and the next RECOVERY fades from the top.
            recoveryTicks = -1;
            lingerTotal = 0;
            lingerLevel = 1.0f;
            return 1.0f;
        }
        if (phase != Phases.RECOVERY) {
            // Recovery just ended (SAFE): hold the faded level. The sound engine can tick this loop
            // before the client tick starts the fade-out and plays the vanish, which read this level.
            return lingerLevel;
        }
        recoveryTicks++;
        if (lingerTotal <= 0) {
            MobEffectInstance effect = player.getEffect(Effects.MURKS_GRASP);
            if (effect != null && !effect.isInfiniteDuration() && effect.getDuration() > 0) {
                lingerTotal = effect.getDuration() + recoveryTicks;
            } else if (recoveryTicks >= 5) {
                // No lingering effect arrived (milk, or packets out of order): use the local setting.
                lingerTotal = Math.max(1, MurkConfig.ticks(TheMurk.clientRules().effect_murksGraspPersistenceTime));
            } else {
                // Give the effect packet a few ticks to arrive.
                return lingerLevel;
            }
        }
        float progress = Math.min(1.0f, recoveryTicks / (float) lingerTotal);
        float level = 1.0f - (1.0f - FADE_FLOOR) * progress;
        lingerLevel = Math.min(lingerLevel, level);
        return lingerLevel;
    }

    private static float maxVolume() {
        return MurkClientSettings.get().whisperVolume;
    }
}
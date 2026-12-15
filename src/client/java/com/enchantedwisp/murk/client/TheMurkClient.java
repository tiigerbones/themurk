package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.presence.PresenceEffects;
import com.enchantedwisp.murk.client.presence.WarningText;
import com.enchantedwisp.murk.client.sound.DistantWhispers;
import com.enchantedwisp.murk.client.sound.MusicSilence;
import com.enchantedwisp.murk.client.sound.PhaseSoundManager;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.core.phase.Phases;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.network.SyncPayload;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.registry.Sounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Loader independent client logic. The loader entrypoints (fabric/TheMurkFabricClient,
// neoforge/TheMurkNeoForgeClient) register the tick, payload handlers, HUD layers and the renderer.
public final class TheMurkClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_client");
    private static final int GRASP_SHAKE_TICKS = 30;

    private static LocalPlayer trackedPlayer = null;
    private static Phases lastPhase = Phases.SAFE;
    private static boolean deathHandled = false;

    private TheMurkClient() {}

    public static void init() {
        LOGGER.info("Initializing The Murk client");
        MurkClientSettings.register();
    }

    public static void onSync(SyncPayload payload) {
        ClientMurkState.apply(payload);
    }

    public static void onWarning(WarningPayload payload) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || player.isDeadOrDying()) return;
        if (payload.line() == WarningPayload.GRASP) {
            WarningText.grasp(client);
        } else {
            WarningText.start(payload.line(), player.tickCount);
        }
    }

    public static void onSwipe(SwipePayload payload) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != null && !player.isDeadOrDying()) {
            PresenceEffects.onSwipe(client, player, payload.yaw(), payload.strength());
        }
    }

    public static void onCaveSteps(CaveStepsPayload payload) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && !player.isDeadOrDying()) {
            PresenceEffects.onCaveSteps(player);
        }
    }

    public static void onAttackTell(AttackTellPayload payload) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != null && !player.isDeadOrDying()) {
            PresenceEffects.onAttackTell(client, player);
        }
    }

    public static void tick(Minecraft client) {
        PhaseSoundManager.tick();
        ScreenEffectManager.tick();

        LocalPlayer player = client.player;
        if (player == null) {
            if (trackedPlayer != null) {
                // Left the world: drop all Murk audio and effects.
                clearEverything(client);
                ClientMurkState.clear();
                trackedPlayer = null;
                lastPhase = Phases.SAFE;
            }
            return;
        }

        if (player.isDeadOrDying()) {
            // Dead: silence everything once and stay quiet on the death screen.
            if (!deathHandled) {
                clearEverything(client);
                deathHandled = true;
            }
            lastPhase = Phases.SAFE;
            return;
        }

        Phases phase = ClientMurkState.phase();

        if (player != trackedPlayer) {
            // Joined or respawned: new player entity. Adopt its phase without
            // playing transition sounds or shakes.
            trackedPlayer = player;
            lastPhase = phase;
            deathHandled = false;
            PresenceEffects.reset();
        }

        int dread = ClientMurkState.dread();
        PresenceEffects.tick(client, player, phase, dread);
        MusicSilence.tick(client, dread);
        DistantWhispers.tick(client, player, dread);
        WarningText.tick(client, phase);

        if (phase.isGrasped()) {
            PhaseSoundManager.startSound(player);
        } else {
            PhaseSoundManager.stopSound(player);
        }

        if (phase == Phases.GRASPED && lastPhase != Phases.GRASPED) {
            onGraspTakesHold();
            if (lastPhase == Phases.WARNING) {
                // The full WARNING -> GRASPED moment, not a re-grip after brief light.
                PresenceEffects.onGraspTakesHold(client, player);
            }
        }

        if (lastPhase.isGrasped() && !phase.isGrasped()) {
            playVanish(client, player);
        }

        lastPhase = phase;
    }

    // Stops the whispers, any presence or swipe sound still playing, the shake, the HUD effects
    // and the warning text.
    private static void clearEverything(Minecraft client) {
        PhaseSoundManager.stopAllSounds();
        SoundEvent[] murkSounds = {
                Sounds.PRESENCE_STEP, Sounds.PRESENCE_CLOTH, Sounds.PRESENCE_WET, Sounds.APPROACH, Sounds.SWIPE, Sounds.DISTANT_WHISPERS
        };
        for (SoundEvent sound : murkSounds) {
            //? if >=1.21 {
            client.getSoundManager().stop(sound.location(), SoundSource.HOSTILE);
            //?} else {
            /*client.getSoundManager().stop(sound.getLocation(), SoundSource.HOSTILE);
            *///?}
        }
        ScreenEffectManager.clear();
        PresenceEffects.reset();
        WarningText.reset();
        DistantWhispers.reset(client);
        MusicSilence.clear();
    }

    private static void onGraspTakesHold() {
        MurkClientConfig settings = MurkClientSettings.get();
        if (settings.screenShakeEnabled && settings.screenShakeStrength > 0.0f) {
            ScreenEffectManager.applyScreenShake(1.5f * settings.screenShakeStrength, GRASP_SHAKE_TICKS);
        }
    }

    private static void playVanish(Minecraft client, LocalPlayer player) {
        float volume = PhaseSoundManager.currentVolume(player);
        if (volume <= 0.01f) return;
        client.getSoundManager().play(new SimpleSoundInstance(
                Sounds.MURK_VANISH,
                SoundSource.HOSTILE,
                volume,
                1.0f,
                SoundInstance.createUnseededRandom(),
                player.getX(),
                player.getY(),
                player.getZ()
        ));
    }
}

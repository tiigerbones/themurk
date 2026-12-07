package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.presence.PresenceEffects;
import com.enchantedwisp.murk.client.presence.VignetteOverlay;
import com.enchantedwisp.murk.client.sound.PhaseSoundManager;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.Phases;
import com.enchantedwisp.murk.registry.Sounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheMurkClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_client");
    private static final int GRASP_SHAKE_TICKS = 30;

    private static LocalPlayer trackedPlayer = null;
    private static Phases lastPhase = Phases.SAFE;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing The Murk client");
        MurkClientSettings.register();

        ClientTickEvents.END_CLIENT_TICK.register(TheMurkClient::tick);
        HudElementRegistry.addFirst(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread_vignette"),
                VignetteOverlay::extract
        );
    }

    private static void tick(Minecraft client) {
        PhaseSoundManager.tick();
        ScreenEffectManager.tick();

        LocalPlayer player = client.player;
        if (player == null) {
            if (trackedPlayer != null) {
                // Left the world: drop all Murk audio and effects.
                PhaseSoundManager.stopAllSounds();
                ScreenEffectManager.clear();
                PresenceEffects.reset();
                trackedPlayer = null;
                lastPhase = Phases.SAFE;
            }
            return;
        }

        Phases phase = MurkAttachments.getPhase(player);

        if (player != trackedPlayer) {
            // Joined or respawned: new player entity. Adopt its phase without
            // playing transition sounds or shakes.
            trackedPlayer = player;
            lastPhase = phase;
            PresenceEffects.reset();
        }

        PresenceEffects.tick(client, player, phase, MurkAttachments.getDread(player));

        if (phase.isGrasped()) {
            PhaseSoundManager.startSound(player);
        } else {
            PhaseSoundManager.stopSound(player);
        }

        if (phase == Phases.GRASPED && lastPhase != Phases.GRASPED) {
            onGraspTakesHold();
        }

        if (lastPhase.isGrasped() && !phase.isGrasped()) {
            playVanish(client, player);
        }

        lastPhase = phase;
    }

    private static void onGraspTakesHold() {
        MurkClientConfig settings = MurkClientSettings.get();
        if (settings.screenShakeEnabled && settings.screenShakeStrength > 0.0f) {
            ScreenEffectManager.applyScreenShake(1.5f * settings.screenShakeStrength, GRASP_SHAKE_TICKS);
        }
    }

    private static void playVanish(Minecraft client, LocalPlayer player) {
        client.getSoundManager().play(new SimpleSoundInstance(
                Sounds.MURK_VANISH,
                SoundSource.HOSTILE,
                1.0f,
                1.0f,
                SoundInstance.createUnseededRandom(),
                player.getX(),
                player.getY(),
                player.getZ()
        ));
    }
}

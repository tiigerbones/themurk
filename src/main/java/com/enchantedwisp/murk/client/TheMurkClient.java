package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.entity.MurkStalkerRenderer;
import com.enchantedwisp.murk.client.render.CrownRenderer;
import com.enchantedwisp.murk.client.render.PendantLayer;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.PresenceEffects;
import com.enchantedwisp.murk.client.presence.WarningText;
import com.enchantedwisp.murk.client.sound.DistantWhispers;
import com.enchantedwisp.murk.client.sound.MusicSilence;
import com.enchantedwisp.murk.client.sound.PhaseSoundManager;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.core.PenaltySystem;
import com.enchantedwisp.murk.core.Phases;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.network.SyncPayload;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.registry.Entities;
import com.enchantedwisp.murk.registry.MurkItems;
import com.enchantedwisp.murk.registry.Sounds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TheMurkClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_client");
    private static final int GRASP_SHAKE_TICKS = 30;
    private static final SoundEvent[] MURK_SOUNDS = {
            Sounds.PRESENCE_STEP, Sounds.PRESENCE_CLOTH, Sounds.PRESENCE_WET, Sounds.APPROACH, Sounds.SWIPE, Sounds.DISTANT_WHISPERS
    };

    private static LocalPlayer trackedPlayer = null;
    private static Phases lastPhase = Phases.SAFE;
    private static boolean deathHandled = false;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Initializing The Murk client");
        MurkClientSettings.register();

        ClientTickEvents.END_CLIENT_TICK.register(TheMurkClient::tick);

        EntityRendererRegistry.register(Entities.MURK_STALKER, MurkStalkerRenderer::new);

        // Packet handlers here run on the client thread.
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, player, sender) -> {
            ClientMurkState.set(Phases.byId(payload.phase()), payload.dread());
            PenaltySystem.setClientPenalties(payload.minePenalty(), payload.jumpPenalty());
        });
        ClientPlayNetworking.registerGlobalReceiver(WarningPayload.TYPE, (payload, player, sender) -> {
            if (!player.isDeadOrDying()) {
                WarningText.start(payload.line());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(SwipePayload.TYPE, (payload, player, sender) -> {
            if (!player.isDeadOrDying()) {
                PresenceEffects.onSwipe(Minecraft.getInstance(), player, payload.yaw(), payload.strength());
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(CaveStepsPayload.TYPE, (payload, player, sender) -> {
            if (!player.isDeadOrDying()) {
                PresenceEffects.onCaveSteps(player);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(AttackTellPayload.TYPE, (payload, player, sender) -> {
            if (!player.isDeadOrDying()) {
                PresenceEffects.onAttackTell(Minecraft.getInstance(), player);
            }
        });

        // The vignette is drawn under the HUD by GuiMixin; the eye goes on top.
        HudRenderCallback.EVENT.register(DreadEyeOverlay::render);

        ArmorRenderer.register(new CrownRenderer(), MurkItems.FLOWER_CROWN, MurkItems.SUNFLOWER_CROWN);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                helper.register(new PendantLayer(playerRenderer));
            }
        });
    }

    private static void tick(Minecraft client) {
        PhaseSoundManager.tick();
        ScreenEffectManager.tick();

        LocalPlayer player = client.player;
        if (player == null) {
            if (trackedPlayer != null) {
                // Left the world: drop all Murk audio and effects.
                clearEverything(client);
                trackedPlayer = null;
                lastPhase = Phases.SAFE;
                ClientMurkState.clear();
                PenaltySystem.setClientPenalties(0.0f, 0.0f);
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
        for (SoundEvent sound : MURK_SOUNDS) {
            client.getSoundManager().stop(sound.getLocation(), SoundSource.HOSTILE);
        }
        ScreenEffectManager.clear();
        PresenceEffects.reset();
        WarningText.stop();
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

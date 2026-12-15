package com.enchantedwisp.murk.fabric;

//? if fabric {
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.TheMurkClient;
import com.enchantedwisp.murk.client.entity.MurkStalkerRenderer;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.VignetteOverlay;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.network.ServerConfigPayload;
import com.enchantedwisp.murk.network.SyncPayload;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.registry.Entities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//? if >=1.21 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//?} else {
/*import com.enchantedwisp.murk.client.render.CrownRenderer;
import com.enchantedwisp.murk.client.render.PendantLayer;
import com.enchantedwisp.murk.registry.MurkItems;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}
//? if >=26.4 {
import net.minecraft.client.core.registries.BuiltInClientRegistries;
//?}
//? if >=26.1 {
import net.minecraft.client.renderer.entity.EntityRenderers;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
*///?}
import net.minecraft.resources.Identifier;

public class TheMurkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TheMurkClient.init();

        ClientTickEvents.END_CLIENT_TICK.register(TheMurkClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TheMurk.clearSyncedConfig());

        //? if >=26.4 {
        EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Entities.MURK_STALKER, MurkStalkerRenderer::new);
        //?} else if >=26.1 {
        /*EntityRenderers.register(Entities.MURK_STALKER, MurkStalkerRenderer::new);
        *///?} else {
        /*EntityRendererRegistry.register(Entities.MURK_STALKER, MurkStalkerRenderer::new);
        *///?}

        //? if >=1.21 {
        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, context) -> TheMurkClient.onSync(payload));
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE, (payload, context) -> TheMurk.receiveConfig(payload.json()));
        ClientPlayNetworking.registerGlobalReceiver(WarningPayload.TYPE, (payload, context) -> TheMurkClient.onWarning(payload));
        ClientPlayNetworking.registerGlobalReceiver(SwipePayload.TYPE, (payload, context) -> TheMurkClient.onSwipe(payload));
        ClientPlayNetworking.registerGlobalReceiver(CaveStepsPayload.TYPE, (payload, context) -> TheMurkClient.onCaveSteps(payload));
        ClientPlayNetworking.registerGlobalReceiver(AttackTellPayload.TYPE, (payload, context) -> TheMurkClient.onAttackTell(payload));

        HudElementRegistry.addFirst(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread_vignette"),
                VignetteOverlay::extract
        );
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread_eye"),
                DreadEyeOverlay::extract
        );
        //?} else {
        /*ClientPlayNetworking.registerGlobalReceiver(SyncPayload.TYPE, (payload, player, sender) -> TheMurkClient.onSync(payload));
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigPayload.TYPE, (payload, player, sender) -> TheMurk.receiveConfig(payload.json()));
        ClientPlayNetworking.registerGlobalReceiver(WarningPayload.TYPE, (payload, player, sender) -> TheMurkClient.onWarning(payload));
        ClientPlayNetworking.registerGlobalReceiver(SwipePayload.TYPE, (payload, player, sender) -> TheMurkClient.onSwipe(payload));
        ClientPlayNetworking.registerGlobalReceiver(CaveStepsPayload.TYPE, (payload, player, sender) -> TheMurkClient.onCaveSteps(payload));
        ClientPlayNetworking.registerGlobalReceiver(AttackTellPayload.TYPE, (payload, player, sender) -> TheMurkClient.onAttackTell(payload));

        // The vignette is drawn under the HUD by GuiMixin; the eye goes on top.
        HudRenderCallback.EVENT.register(DreadEyeOverlay::render);

        // No equippable component or avatar renderers on 1.20.1: crowns and pendants get their own renderers.
        ArmorRenderer.register(new CrownRenderer(), MurkItems.FLOWER_CROWN, MurkItems.SUNFLOWER_CROWN);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof PlayerRenderer playerRenderer) {
                helper.register(new PendantLayer(playerRenderer));
            }
        });
        *///?}
    }
}
//?}

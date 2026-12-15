package com.enchantedwisp.murk.neoforge;

//? if neoforge {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.TheMurkClient;
import com.enchantedwisp.murk.client.entity.MurkStalkerRenderer;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.VignetteOverlay;
import com.enchantedwisp.murk.config.MurkConfigScreen;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.network.ServerConfigPayload;
import com.enchantedwisp.murk.network.SyncPayload;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.registry.Entities;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
import com.enchantedwisp.murk.entity.MurkStalker;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//?}
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
//? if >=26.4 {
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
//?} else {
/^import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
^///?}
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = TheMurk.MOD_ID, dist = Dist.CLIENT)
public class TheMurkNeoForgeClient {
    public TheMurkNeoForgeClient(IEventBus modBus, ModContainer container) {
        TheMurkClient.init();
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> TheMurk.clearSyncedConfig());

        container.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (mod, parent) -> MurkConfigScreen.createConfigScreen(parent));

        modBus.addListener(TheMurkNeoForgeClient::registerRenderers);
        modBus.addListener(TheMurkNeoForgeClient::registerPayloadHandlers);
        modBus.addListener(TheMurkNeoForgeClient::registerHudLayers);

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> TheMurkClient.tick(Minecraft.getInstance()));
    }

    //? if >=26.4 {
    private static void registerRenderers(RegisterEvent event) {
        if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
            // EntityRenderers.register is private on NeoForge (Fabric widens it); this is what it does.
            Registry.register(BuiltInClientRegistries.ENTITY_RENDERER,
                    BuiltInRegistries.ENTITY_TYPE.getKey(Entities.MURK_STALKER),
                    (EntityRendererProvider<MurkStalker>) MurkStalkerRenderer::new);
        }
    }
    //?} else {
    /^private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Entities.MURK_STALKER, MurkStalkerRenderer::new);
    }
    ^///?}

    private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(SyncPayload.TYPE, (payload, context) -> TheMurkClient.onSync(payload));
        event.register(ServerConfigPayload.TYPE, (payload, context) -> TheMurk.receiveConfig(payload.json()));
        event.register(WarningPayload.TYPE, (payload, context) -> TheMurkClient.onWarning(payload));
        event.register(SwipePayload.TYPE, (payload, context) -> TheMurkClient.onSwipe(payload));
        event.register(CaveStepsPayload.TYPE, (payload, context) -> TheMurkClient.onCaveSteps(payload));
        event.register(AttackTellPayload.TYPE, (payload, context) -> TheMurkClient.onAttackTell(payload));
    }

    //? if >=26.4 {
    private static void registerHudLayers(RegisterHudLayersEvent event) {
    //?} else {
    /^private static void registerHudLayers(RegisterGuiLayersEvent event) {
    ^///?}
        event.registerBelowAll(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread_vignette"), VignetteOverlay::extract);
        event.registerAboveAll(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread_eye"), DreadEyeOverlay::extract);
    }
}
*///?}

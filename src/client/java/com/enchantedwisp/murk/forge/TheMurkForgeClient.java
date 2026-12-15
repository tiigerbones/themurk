package com.enchantedwisp.murk.forge;

//? if forge {
/*import com.enchantedwisp.murk.client.TheMurkClient;
import com.enchantedwisp.murk.client.entity.MurkStalkerRenderer;
import com.enchantedwisp.murk.client.presence.DreadEyeOverlay;
import com.enchantedwisp.murk.client.presence.VignetteOverlay;
import com.enchantedwisp.murk.client.render.CrownLayer;
import com.enchantedwisp.murk.client.render.PendantLayer;
import com.enchantedwisp.murk.config.MurkConfigScreen;
import com.enchantedwisp.murk.network.AttackTellPayload;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.network.MurkNetworking;
import com.enchantedwisp.murk.network.SwipePayload;
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.network.ServerConfigPayload;
import com.enchantedwisp.murk.network.SyncPayload;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.registry.Entities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;

// Client setup, called from TheMurkForge on the physical client only.
public final class TheMurkForgeClient {
    private TheMurkForgeClient() {}

    public static void init(IEventBus modBus) {
        TheMurkClient.init();
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> TheMurk.clearSyncedConfig());

        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> MurkConfigScreen.createConfigScreen(parent)));

        MurkNetworking.setClientHandler(TheMurkForgeClient::handlePayload);

        modBus.addListener(TheMurkForgeClient::registerRenderers);
        modBus.addListener(TheMurkForgeClient::addLayers);
        modBus.addListener(TheMurkForgeClient::registerOverlays);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                TheMurkClient.tick(Minecraft.getInstance());
            }
        });
    }

    private static void handlePayload(Object payload) {
        if (payload instanceof ServerConfigPayload rules) {
            TheMurk.receiveConfig(rules.json());
        } else if (payload instanceof SyncPayload sync) {
            TheMurkClient.onSync(sync);
        } else if (payload instanceof WarningPayload warning) {
            TheMurkClient.onWarning(warning);
        } else if (payload instanceof SwipePayload swipe) {
            TheMurkClient.onSwipe(swipe);
        } else if (payload instanceof CaveStepsPayload steps) {
            TheMurkClient.onCaveSteps(steps);
        } else if (payload instanceof AttackTellPayload tell) {
            TheMurkClient.onAttackTell(tell);
        }
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Entities.MURK_STALKER, MurkStalkerRenderer::new);
    }

    // Crowns and pendants on both player skins (default and slim).
    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new PendantLayer(renderer));
                renderer.addLayer(new CrownLayer(renderer));
            }
        }
    }

    // ForgeGui replaces Gui.render, so the vignette is an overlay under the HUD here instead of GuiMixin.
    private static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelowAll("dread_vignette", (gui, graphics, partialTick, width, height) ->
                VignetteOverlay.render(graphics, partialTick));
        event.registerAboveAll("dread_eye", (gui, graphics, partialTick, width, height) -> {
            if (!gui.getMinecraft().options.hideGui) {
                DreadEyeOverlay.render(graphics, partialTick);
            }
        });
    }
}
*///?}

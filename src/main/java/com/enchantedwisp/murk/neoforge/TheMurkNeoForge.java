package com.enchantedwisp.murk.neoforge;

//? if neoforge {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkEvents;
import com.enchantedwisp.murk.network.MurkNetworking;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.registry.Entities;
import com.enchantedwisp.murk.registry.MurkItems;
import com.enchantedwisp.murk.registry.Sounds;
import com.enchantedwisp.murk.util.calming.CalmingItemLoader;
import com.enchantedwisp.murk.util.lighting.LightSourceLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(TheMurk.MOD_ID)
public class TheMurkNeoForge {
    public TheMurkNeoForge(IEventBus modBus) {
        TheMurk.init();

        MurkAttachments.register(modBus);
        modBus.addListener(TheMurkNeoForge::register);
        modBus.addListener(TheMurkNeoForge::registerPayloads);
        modBus.addListener(TheMurkNeoForge::buildCreativeTabs);

        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(ServerStartingEvent.class, event -> TheMurk.loadConfig());
        bus.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) TheMurk.loadConfig();
            event.getRelevantPlayers().forEach(MurkNetworking::sendServerConfig);
        });
        bus.addListener(TheMurkNeoForge::addReloadListeners);
        bus.addListener((ServerTickEvent.Post event) -> MurkEvents.onServerTick(event.getServer()));
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                MurkEvents.onPlayerLeave(player);
            }
        });
        //? if >=26.1 {
        bus.addListener((LivingDamageEvent.Post event) -> MurkEvents.onAfterDamage(
                event.getEntity(), event.getSource(), event.getInflictedDamage(), event.getBlockedDamage() > 0.0f));
        //?} else {
        /^bus.addListener((LivingDamageEvent.Post event) -> MurkEvents.onAfterDamage(
                event.getEntity(), event.getSource(), event.getNewDamage(), event.getBlockedDamage() > 0.0f));
        ^///?}
        bus.addListener((LivingDeathEvent event) -> {
            if (!event.getEntity().level().isClientSide()) {
                MurkEvents.onDeath(event.getEntity(), event.getSource());
            }
        });
    }

    // The registry classes register their entries in static initializers, which NeoForge
    // allows while registries are open for RegisterEvent.
    private static void register(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
            Sounds.init();
        } else if (event.getRegistryKey().equals(Registries.MOB_EFFECT)) {
            Effects.register();
        } else if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
            Entities.init();
        } else if (event.getRegistryKey().equals(Registries.ITEM)) {
            MurkItems.init();
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        MurkNetworking.registerPayloads(event.registrar("2"));
    }

    private static void buildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            MurkItems.creativeTabItems().forEach(event::accept);
        }
    }

    private static void addReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dynamic_light_loader"), new LightSourceLoader());
        event.addListener(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "calming_item_loader"), new CalmingItemLoader());
    }
}
*///?}

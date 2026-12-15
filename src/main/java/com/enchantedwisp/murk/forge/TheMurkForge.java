package com.enchantedwisp.murk.forge;

//? if forge {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkEvents;
import com.enchantedwisp.murk.core.dread.PenaltySystem;
import com.enchantedwisp.murk.network.MurkNetworking;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.registry.Entities;
import com.enchantedwisp.murk.registry.MurkItems;
import com.enchantedwisp.murk.registry.Sounds;
import com.enchantedwisp.murk.util.calming.CalmingItemLoader;
import com.enchantedwisp.murk.util.lighting.LightSourceLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

@Mod(TheMurk.MOD_ID)
public class TheMurkForge {
    public TheMurkForge() {
        TheMurk.init();

        MurkAttachments.init();
        MurkNetworking.registerPayloads();

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(TheMurkForge::register);
        modBus.addListener(TheMurkForge::buildCreativeTabs);

        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addListener((ServerStartingEvent event) -> TheMurk.loadConfig());
        bus.addListener((OnDatapackSyncEvent event) -> {
            if (event.getPlayer() != null) {
                MurkNetworking.sendServerConfig(event.getPlayer());
            } else {
                TheMurk.loadConfig();
                event.getPlayerList().getPlayers().forEach(MurkNetworking::sendServerConfig);
            }
        });
        bus.addListener(TheMurkForge::addReloadListeners);
        bus.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                MurkEvents.onServerTick(event.getServer());
            }
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                MurkEvents.onPlayerLeave(player);
            }
        });
        // Damage taken goes through LivingEntityMixin, like on Fabric 1.20.1.
        bus.addListener((LivingDeathEvent event) -> {
            if (!event.getEntity().level().isClientSide()) {
                MurkEvents.onDeath(event.getEntity(), event.getSource());
            }
        });
        // Dread mining penalty (Forge's Player.getDigSpeed replaces the getDestroySpeed that PlayerMixin targets on Fabric)
        bus.addListener((PlayerEvent.BreakSpeed event) -> {
            float factor = PenaltySystem.mineFactor(event.getEntity());
            if (factor < 1.0f) {
                event.setNewSpeed(event.getNewSpeed() * factor);
            }
        });

        if (FMLEnvironment.dist == Dist.CLIENT) {
            TheMurkForgeClient.init(modBus);
        }
    }

    // The registry classes register their entries in static initializers, which Forge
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

    private static void buildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            MurkItems.creativeTabItems().forEach(item -> event.accept(item));
        }
    }

    private static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new LightSourceLoader());
        event.addListener(new CalmingItemLoader());
    }
}
*///?}

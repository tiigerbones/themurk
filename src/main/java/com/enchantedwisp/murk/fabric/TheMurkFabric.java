package com.enchantedwisp.murk.fabric;

//? if fabric {
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkEvents;
import com.enchantedwisp.murk.network.MurkNetworking;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.registry.Entities;
import com.enchantedwisp.murk.registry.MurkItems;
import com.enchantedwisp.murk.registry.Sounds;
import com.enchantedwisp.murk.util.calming.CalmingItemLoader;
import com.enchantedwisp.murk.util.lighting.LightSourceLoader;
import net.fabricmc.api.ModInitializer;
//? if >=26.1 {
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//?} else {
/*import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
*///?}
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
//? if >=1.21 {
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
//?} else {
/*import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.CreativeModeTabs;

public class TheMurkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        TheMurk.init();

        MurkAttachments.init();
        MurkNetworking.registerPayloads();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> TheMurk.loadConfig());
        ServerLifecycleEvents.START_DATA_PACK_RELOAD.register((server, resources) -> TheMurk.loadConfig());
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> MurkNetworking.sendServerConfig(player));
        Effects.register();
        Sounds.init();
        Entities.init();
        MurkItems.init();

        //? if >=26.1 {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> MurkItems.creativeTabItems().forEach(output::accept));
        //?} else {
        /*ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> MurkItems.creativeTabItems().forEach(entries::accept));
        *///?}

        //? if >=1.21 {
        ResourceLoader resources = ResourceLoader.get(PackType.SERVER_DATA);
        //? if >=26.1 {
        resources.registerReloadListener(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dynamic_light_loader"), new LightSourceLoader());
        resources.registerReloadListener(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "calming_item_loader"), new CalmingItemLoader());
        //?} else {
        /*resources.registerReloader(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dynamic_light_loader"), new LightSourceLoader());
        resources.registerReloader(
                Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "calming_item_loader"), new CalmingItemLoader());
        *///?}
        //?} else {
        /*registerReloader(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dynamic_light_loader"), new LightSourceLoader());
        registerReloader(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "calming_item_loader"), new CalmingItemLoader());
        *///?}

        ServerTickEvents.END_SERVER_TICK.register(MurkEvents::onServerTick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> MurkEvents.onPlayerLeave(handler.getPlayer()));
        // 1.20.1 has no AFTER_DAMAGE: LivingEntityMixin calls MurkEvents.onAfterDamage there.
        //? if >=1.21 {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) ->
                MurkEvents.onAfterDamage(entity, source, damageTaken, blocked));
        //?}
        ServerLivingEntityEvents.AFTER_DEATH.register(MurkEvents::onDeath);
    }

    //? if <1.21 {
    /*private static void registerReloader(Identifier id, ResourceManagerReloadListener listener) {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return id;
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                listener.onResourceManagerReload(manager);
            }
        });
    }
    *///?}
}
//?}

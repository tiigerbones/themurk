package com.enchantedwisp.murk.util.calming;

import com.enchantedwisp.murk.TheMurk;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads {@code data/<namespace>/calming_items/*.json}:
 * <pre>{ "item": "minecraft:honey_bottle", "dread": 50, "calm_seconds": 60 }</pre>
 */
public class CalmingItemLoader implements SimpleSynchronousResourceReloadListener {
    private static final ResourceLocation ID = new ResourceLocation(TheMurk.MOD_ID, "calming_item_loader");
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_calming_items");

    private record Entry(Item item, float dread, int calmSeconds) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Entry::item),
                Codec.floatRange(0.0f, 100.0f).fieldOf("dread").forGetter(Entry::dread),
                Codec.intRange(0, 600).optionalFieldOf("calm_seconds", 0).forGetter(Entry::calmSeconds)
        ).apply(instance, Entry::new));
    }

    public static void register() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new CalmingItemLoader());
    }

    @Override
    public ResourceLocation getFabricId() {
        return ID;
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        Map<Item, CalmingItem> loaded = new HashMap<>();

        Map<ResourceLocation, Resource> resources = manager.listResources(
                "calming_items",
                id -> id.getPath().endsWith(".json")
        );

        for (Map.Entry<ResourceLocation, Resource> file : resources.entrySet()) {
            ResourceLocation id = file.getKey();
            try (Reader reader = file.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                Entry.CODEC.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(error -> LOGGER.warn("Skipping calming item {}: {}", id, error))
                        .ifPresent(entry -> loaded.put(entry.item(), new CalmingItem(entry.dread(), entry.calmSeconds() * 20)));
            } catch (Exception e) {
                LOGGER.error("Failed to read calming item {}", id, e);
            }
        }

        CalmingItem.replaceAll(loaded);
        LOGGER.info("Loaded {} calming item(s) from calming_items", loaded.size());
    }
}

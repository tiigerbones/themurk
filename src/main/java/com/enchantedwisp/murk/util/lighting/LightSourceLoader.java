package com.enchantedwisp.murk.util.lighting;

import com.enchantedwisp.murk.TheMurk;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads {@code data/murk/valid_lights/*.json} with a vanilla Codec:
 * <pre>{ "item": "minecraft:torch", "luminance": 14, "water_sensitive": true }</pre>
 */
public class LightSourceLoader extends SimpleReloadListener<Void> {

    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_dynamic_lighting");

    private record Entry(Item item, int luminance, boolean waterSensitive) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Entry::item),
                Codec.intRange(0, 15).fieldOf("luminance").forGetter(Entry::luminance),
                Codec.BOOL.optionalFieldOf("water_sensitive", false).forGetter(Entry::waterSensitive)
        ).apply(instance, Entry::new));
    }

    @Override
    protected Void prepare(SharedState state) {
        // Loading is small and synchronous; all work happens in apply().
        return null;
    }

    @Override
    protected void apply(Void prepared, SharedState state) {
        ResourceManager manager = state.resourceManager();
        Map<Item, LightSource> loaded = new HashMap<>();

        Map<Identifier, Resource> resources = manager.listResources(
                "valid_lights",
                id -> id.getNamespace().equals(TheMurk.MOD_ID) && id.getPath().endsWith(".json")
        );

        for (Map.Entry<Identifier, Resource> file : resources.entrySet()) {
            Identifier id = file.getKey();
            try (Reader reader = file.getValue().openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                Entry.CODEC.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(error -> LOGGER.warn("Skipping light source {}: {}", id, error))
                        .ifPresent(entry -> loaded.put(entry.item(), new LightSource(entry.luminance(), entry.waterSensitive())));
            } catch (Exception e) {
                LOGGER.error("Failed to read light source {}", id, e);
            }
        }

        LightSource.replaceAll(loaded);
        LOGGER.info("Loaded {} light source item(s) from {}/valid_lights", loaded.size(), TheMurk.MOD_ID);
    }
}

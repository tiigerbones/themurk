package com.enchantedwisp.murk.util.lighting;

import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * A light-emitting item loaded from {@code data/murk/valid_lights/*.json}.
 */
public record LightSource(int luminance, boolean waterSensitive) {
    private static volatile Map<Item, LightSource> sources = Map.of();

    @Nullable
    public static LightSource get(Item item) {
        return sources.get(item);
    }

    public static int count() {
        return sources.size();
    }

    static void replaceAll(Map<Item, LightSource> loaded) {
        sources = Map.copyOf(loaded);
    }
}

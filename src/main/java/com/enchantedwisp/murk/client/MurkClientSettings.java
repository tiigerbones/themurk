package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkClientConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MurkClientSettings {
    private static ConfigHolder<MurkClientConfig> holder;
    private static MurkClientConfig config = new MurkClientConfig();

    private MurkClientSettings() {}

    public static void register() {
        try {
            holder = AutoConfig.register(MurkClientConfig.class, JanksonConfigSerializer::new);
            config = holder.getConfig();
        } catch (Exception e) {
            TheMurk.LOGGER.error("Failed to load config/murk-client.json5, using defaults", e);
            config = new MurkClientConfig();
        }
    }

    public static MurkClientConfig get() {
        return config;
    }

    public static void save() {
        config.sanitize();
        if (holder == null) return;
        try {
            holder.save();
        } catch (Exception e) {
            TheMurk.LOGGER.error("Failed to save config/murk-client.json5", e);
        }
    }
}

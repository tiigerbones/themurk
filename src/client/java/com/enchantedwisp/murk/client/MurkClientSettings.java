package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.config.ConfigIO;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.platform.MurkPlatform;

import java.nio.file.Path;

public final class MurkClientSettings {
    private static MurkClientConfig config = new MurkClientConfig();

    private static String savedJson;

    private MurkClientSettings() {}

    public static void register() {
        config = ConfigIO.load(file(), MurkClientConfig.class, MurkClientConfig::new);
        config.sanitize();
        savedJson = ConfigIO.toJson(config);
    }

    public static boolean hasChanges() {
        return !ConfigIO.toJson(config).equals(savedJson);
    }

    public static MurkClientConfig get() {
        return config;
    }

    public static void save() {
        if (!hasChanges()) return;
        config.sanitize();
        if (ConfigIO.save(file(), config)) savedJson = ConfigIO.toJson(config);
    }

    private static Path file() {
        return MurkPlatform.configDir().resolve("murk-client.json5");
    }
}

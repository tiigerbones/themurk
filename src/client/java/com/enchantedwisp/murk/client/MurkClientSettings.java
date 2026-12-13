package com.enchantedwisp.murk.client;

import com.enchantedwisp.murk.config.ConfigIO;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.platform.MurkPlatform;

import java.nio.file.Path;

public final class MurkClientSettings {
    private static MurkClientConfig config = new MurkClientConfig();

    private MurkClientSettings() {}

    public static void register() {
        config = ConfigIO.load(file(), MurkClientConfig.class, MurkClientConfig::new);
        config.sanitize();
    }

    public static MurkClientConfig get() {
        return config;
    }

    public static void save() {
        config.sanitize();
        ConfigIO.save(file(), config);
    }

    private static Path file() {
        return MurkPlatform.configDir().resolve("murk-client.json5");
    }
}

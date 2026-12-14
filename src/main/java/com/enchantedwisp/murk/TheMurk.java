package com.enchantedwisp.murk;

import com.enchantedwisp.murk.config.ConfigIO;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.platform.MurkPlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

// Loader independent setup. The loader entrypoints (fabric/TheMurkFabric, neoforge/TheMurkNeoForge)
// call init() first, then do their own registration.
public final class TheMurk {
    public static final String MOD_ID = "murk";
    public static final String VERSION = /*$ mod_version*/"2.0.1";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static MurkConfig config = new MurkConfig();

    private TheMurk() {}

    public static void init() {
        LOGGER.info("Initializing The Murk {} on {}", VERSION, MurkPlatform.loaderName());
        config = ConfigIO.load(configFile(), MurkConfig.class, MurkConfig::new);
        config.sanitize();
    }

    public static MurkConfig getConfig() {
        return config;
    }

    public static void saveConfig() {
        config.sanitize();
        ConfigIO.save(configFile(), config);
    }

    private static Path configFile() {
        return MurkPlatform.configDir().resolve("murk.json5");
    }
}

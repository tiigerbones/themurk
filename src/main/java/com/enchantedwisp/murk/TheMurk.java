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

    private static volatile MurkConfig config = new MurkConfig();
    private static volatile String configJson;
    private static MurkConfig synced;
    private static int syncedRevision;

    private TheMurk() {}

    public static void init() {
        LOGGER.info("Initializing The Murk {} on {}", VERSION, MurkPlatform.loaderName());
        loadConfig();
    }

    public static void loadConfig() {
        MurkConfig loaded = ConfigIO.load(configFile(), MurkConfig.class, MurkConfig::new);
        loaded.sanitize();
        config = loaded;
        configJson = ConfigIO.toJson(loaded);
    }

    public static MurkConfig getConfig() {
        return config;
    }

    public static boolean saveConfig(MurkConfig edited) {
        edited.sanitize();
        MurkConfig saved = ConfigIO.copy(edited, MurkConfig::new);
        if (!ConfigIO.save(configFile(), saved)) return false;
        config = saved;
        configJson = ConfigIO.toJson(saved);
        return true;
    }

    public static String configJson() {
        return configJson;
    }

    // Only the client uses this copy. A LAN host shares the JVM with the server.
    public static MurkConfig syncedConfig() {
        return synced;
    }

    public static int syncedRevision() {
        return syncedRevision;
    }

    public static MurkConfig clientRules() {
        return synced != null ? synced : config;
    }

    public static void receiveConfig(String json) {
        MurkConfig received = ConfigIO.fromJson(json, MurkConfig::new);
        received.sanitize();
        synced = received;
        syncedRevision++;
    }

    public static void clearSyncedConfig() {
        synced = null;
        syncedRevision++;
    }

    private static Path configFile() {
        return MurkPlatform.configDir().resolve("murk.json5");
    }
}

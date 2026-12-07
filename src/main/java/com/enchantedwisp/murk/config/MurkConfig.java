package com.enchantedwisp.murk.config;

import com.enchantedwisp.murk.TheMurk;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

@Config(name = "murk")
public class MurkConfig implements ConfigData {
    @Comment("Enable support for dynamic light sources (held items, worn trinkets, dropped items, nearby players) based on JSON definitions in data/murk/valid_lights/. This allows the server to count item light levels independently of client mods. Default: true")
    public boolean general_enableDynamicLightSupport = true;

    @Comment("Light level below which Murk's Grasp effect is triggered (0-15). Default: 3")
    @ConfigEntry.Gui.PrefixText
    @ConfigEntry.BoundedDiscrete(min = 0, max = 15)
    public int general_lightThreshold = 3;

    @Comment("Whether to show warning and effect application messages in the action bar. Default: true")
    public boolean general_enableWarningText = true;

    @Comment("Time in seconds before the warning message appears in low light (1-60). Default: 5.0")
    public double general_warningMessageDelay = 5.0;

    @Comment("Time in seconds after the warning message until Murk's Grasp is applied (1-60). Default: 10.0")
    public double general_effectDelayAfterWarning = 10.0;

    @Comment("List of dimension IDs where the effect applies (e.g., \"minecraft:overworld\", \"minecraft:the_nether\"). Default: [\"minecraft:overworld\"]")
    public List<String> general_dimensions = new ArrayList<>(Arrays.asList("minecraft:overworld"));

    @Comment("Whether to use the biome whitelist instead of the blacklist. If true, Murk's Grasp only applies in biomes listed in Biome Whitelist. If false, it applies everywhere except biomes in Biome Blacklist. Default: false")
    public boolean general_useBiomeWhitelist = false;

    @Comment("List of biome IDs where Murk's Grasp effect is disabled when useBiomeWhitelist is false. \"Examples: minecraft:deep_dark, minecraft:plains, minecraft:desert, minecraft:forest\" Can be empty. Default: []")
    public List<String> general_biomeBlacklist = new ArrayList<>();

    @Comment("List of biome IDs where Murk's Grasp effect is enabled when useBiomeWhitelist is true. Can be empty. Default: []")
    public List<String> general_biomeWhitelist = new ArrayList<>();

    @Comment("Enable light level checks when the player is underwater. Default: false")
    public boolean general_enableUnderwaterLightCheck = false;

    @Comment("Enable Murk's Grasp effect for players in Creative mode. Default: false")
    public boolean general_affectCreativePlayers = false;

    @Comment("Duration (in seconds) that effects persist after entering a lit area. Default: 3.0")
    @ConfigEntry.Gui.PrefixText
    public double effect_murksGraspPersistenceTime = 3.0;

    @Comment("Whether Murk's Grasp effect also applies Blindness. Default: true")
    public boolean effect_blindnessEnabled = true;

    @Comment("Base damage per interval when Murk's Grasp effect is applied (0-20). Default: 3.5")
    public float effect_baseDamage = 3.5f;

    @Comment("Maximum damage per interval after 60 seconds of Murk's Grasp effect (0-20, at least base damage). Default: 6.0")
    public float effect_maxDamage = 6.0f;

    @Comment("Time in seconds between damage ticks from Murk's Grasp (at least 1). Default: 4.5")
    public double effect_damageInterval = 4.5;

    @Comment("Radius (in blocks) to detect dropped light-emitting items (1-16). Default: 5.0")
    @ConfigEntry.Gui.PrefixText
    public double lightSource_droppedItemRadius = 5.0;

    @Comment("Radius (in blocks) to detect light from nearby players' items (1-16). Default: 5.0")
    public double lightSource_nearbyPlayerRadius = 5.0;

    @Comment("Enable Dread, a 0-100 meter that fills in darkness and drains in light. Higher Dread intensifies the Murk's presence. Default: true")
    @ConfigEntry.Gui.PrefixText
    public boolean dread_enabled = true;

    @Comment("Dread gained per second in darkness (0.1-50). 1.0 reaches full Dread after 100 seconds. Default: 1.0")
    public double dread_fillPerSecond = 1.0;

    @Comment("Multiplier on Dread gain while gripped by Murk's Grasp (1-10). Default: 2.0")
    public double dread_graspedFillMultiplier = 2.0;

    @Comment("Dread lost per second in light, or where the Murk doesn't apply (0.1-50). Default: 2.5")
    public double dread_drainPerSecond = 2.5;

    @Override
    public void validatePostLoad() {
        sanitize();
    }

    public void sanitize() {
        MurkConfig defaults = new MurkConfig();

        general_lightThreshold = Math.clamp(general_lightThreshold, 0, 15);
        general_warningMessageDelay = clampOrDefault("general_warningMessageDelay", general_warningMessageDelay, 1.0, 60.0, defaults.general_warningMessageDelay);
        general_effectDelayAfterWarning = clampOrDefault("general_effectDelayAfterWarning", general_effectDelayAfterWarning, 1.0, 60.0, defaults.general_effectDelayAfterWarning);

        general_dimensions = cleanIds(general_dimensions);
        if (general_dimensions.isEmpty()) {
            TheMurk.LOGGER.warn("general_dimensions was empty; resetting to {}", defaults.general_dimensions);
            general_dimensions = new ArrayList<>(defaults.general_dimensions);
        }
        general_biomeBlacklist = cleanIds(general_biomeBlacklist);
        general_biomeWhitelist = cleanIds(general_biomeWhitelist);

        effect_murksGraspPersistenceTime = clampOrDefault("effect_murksGraspPersistenceTime", effect_murksGraspPersistenceTime, 0.0, 60.0, defaults.effect_murksGraspPersistenceTime);
        effect_baseDamage = (float) clampOrDefault("effect_baseDamage", effect_baseDamage, 0.0, 20.0, defaults.effect_baseDamage);
        effect_maxDamage = (float) clampOrDefault("effect_maxDamage", effect_maxDamage, 0.0, 20.0, defaults.effect_maxDamage);
        if (effect_maxDamage < effect_baseDamage) {
            TheMurk.LOGGER.warn("effect_maxDamage {} is below effect_baseDamage {}; raising it to match", effect_maxDamage, effect_baseDamage);
            effect_maxDamage = effect_baseDamage;
        }
        effect_damageInterval = clampOrDefault("effect_damageInterval", effect_damageInterval, 1.0, 600.0, defaults.effect_damageInterval);

        dread_fillPerSecond = clampOrDefault("dread_fillPerSecond", dread_fillPerSecond, 0.1, 50.0, defaults.dread_fillPerSecond);
        dread_graspedFillMultiplier = clampOrDefault("dread_graspedFillMultiplier", dread_graspedFillMultiplier, 1.0, 10.0, defaults.dread_graspedFillMultiplier);
        dread_drainPerSecond = clampOrDefault("dread_drainPerSecond", dread_drainPerSecond, 0.1, 50.0, defaults.dread_drainPerSecond);

        lightSource_droppedItemRadius = clampOrDefault("lightSource_droppedItemRadius", lightSource_droppedItemRadius, 1.0, 16.0, defaults.lightSource_droppedItemRadius);
        lightSource_nearbyPlayerRadius = clampOrDefault("lightSource_nearbyPlayerRadius", lightSource_nearbyPlayerRadius, 1.0, 16.0, defaults.lightSource_nearbyPlayerRadius);
    }

    private static double clampOrDefault(String name, double value, double min, double max, double fallback) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            TheMurk.LOGGER.warn("Correcting {}: {} is not a number, using {}", name, value, fallback);
            return fallback;
        }
        double clamped = Math.clamp(value, min, max);
        if (clamped != value) {
            TheMurk.LOGGER.warn("Correcting {}: {} to {} (allowed {}-{})", name, value, clamped, min, max);
        }
        return clamped;
    }

    private static List<String> cleanIds(List<String> ids) {
        if (ids == null) {
            return new ArrayList<>();
        }
        LinkedHashSet<String> unique = ids.stream()
                .filter(id -> id != null && !id.trim().isEmpty())
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return new ArrayList<>(unique);
    }
}

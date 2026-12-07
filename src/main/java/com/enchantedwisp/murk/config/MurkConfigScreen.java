package com.enchantedwisp.murk.config;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.MurkClientSettings;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public class MurkConfigScreen {
    public static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("The Murk Config"))
                .setSavingRunnable(() -> {
                    TheMurk.saveConfig();
                    MurkClientSettings.save();
                });

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        MurkConfig config = TheMurk.getConfig();
        MurkConfig defaults = new MurkConfig();
        MurkClientConfig client = MurkClientSettings.get();
        MurkClientConfig clientDefaults = new MurkClientConfig();

        // General Category
        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Enable Dynamic Light Support"),
                        config.general_enableDynamicLightSupport)
                .setTooltip(Component.nullToEmpty("Count light-emitting items (held, worn trinkets, dropped, nearby players) based on JSON definitions.\n" +
                        "This works on the server, independent of client-side dynamic light mods."))
                .setDefaultValue(defaults.general_enableDynamicLightSupport)
                .setSaveConsumer(value -> config.general_enableDynamicLightSupport = value)
                .build());

        general.addEntry(entryBuilder.startIntSlider(
                        Component.literal("Light Threshold"),
                        config.general_lightThreshold,
                        0, 15)
                .setTooltip(Component.nullToEmpty("Light level below which Murk's Grasp effect triggers.\nMust be between 0 and 15."))
                .setDefaultValue(defaults.general_lightThreshold)
                .setSaveConsumer(value -> config.general_lightThreshold = value)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Enable Warning Text"),
                        config.general_enableWarningText)
                .setTooltip(Component.nullToEmpty("Show warning messages in the action bar when nearing darkness or when Murk's Grasp is applied."))
                .setDefaultValue(defaults.general_enableWarningText)
                .setSaveConsumer(value -> config.general_enableWarningText = value)
                .build());

        general.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Warning Delay (seconds)"),
                        config.general_warningMessageDelay)
                .setTooltip(Component.nullToEmpty("Time in seconds before the warning message appears in low light."))
                .setDefaultValue(defaults.general_warningMessageDelay)
                .setMin(1.0)
                .setMax(60.0)
                .setSaveConsumer(value -> config.general_warningMessageDelay = value)
                .build());

        general.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Effect Delay After Warning (seconds)"),
                        config.general_effectDelayAfterWarning)
                .setTooltip(Component.nullToEmpty("Time in seconds after the warning message until Murk's Grasp is applied."))
                .setDefaultValue(defaults.general_effectDelayAfterWarning)
                .setMin(1.0)
                .setMax(60.0)
                .setSaveConsumer(value -> config.general_effectDelayAfterWarning = value)
                .build());

        general.addEntry(entryBuilder.startStrList(
                        Component.literal("Dimensions"),
                        config.general_dimensions)
                .setTooltip(Component.nullToEmpty("Dimensions where Murk's Grasp applies.\nUse IDs like \"minecraft:overworld\", \"minecraft:the_nether\", \"minecraft:the_end\"."))
                .setDefaultValue(new ArrayList<>(defaults.general_dimensions))
                .setSaveConsumer(value -> config.general_dimensions = new ArrayList<>(new LinkedHashSet<>(value)))
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Use Biome Whitelist"),
                        config.general_useBiomeWhitelist)
                .setTooltip(Component.nullToEmpty("If true, Murk's Grasp only applies in biomes listed in Biome Whitelist.\nIf false, it applies everywhere except biomes in Biome Blacklist."))
                .setDefaultValue(defaults.general_useBiomeWhitelist)
                .setSaveConsumer(value -> config.general_useBiomeWhitelist = value)
                .build());

        general.addEntry(entryBuilder.startStrList(
                        Component.literal("Biome Blacklist"),
                        config.general_biomeBlacklist)
                .setTooltip(Component.nullToEmpty("Biomes where Murk's Grasp is disabled when Use Biome Whitelist is false.\n" +
                        "Examples: minecraft:deep_dark, minecraft:plains, minecraft:desert, minecraft:forest"))
                .setDefaultValue(new ArrayList<>(defaults.general_biomeBlacklist))
                .setSaveConsumer(value -> config.general_biomeBlacklist = new ArrayList<>(new LinkedHashSet<>(value)))
                .build());

        general.addEntry(entryBuilder.startStrList(
                        Component.literal("Biome Whitelist"),
                        config.general_biomeWhitelist)
                .setTooltip(Component.nullToEmpty("Biomes where Murk's Grasp is enabled when Use Biome Whitelist is true.\n" +
                        "Examples: minecraft:plains, minecraft:desert, minecraft:forest, minecraft:swamp"))
                .setDefaultValue(new ArrayList<>(defaults.general_biomeWhitelist))
                .setSaveConsumer(value -> config.general_biomeWhitelist = new ArrayList<>(new LinkedHashSet<>(value)))
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Enable Underwater Light Check"),
                        config.general_enableUnderwaterLightCheck)
                .setTooltip(Component.nullToEmpty("Enable light level checks when the player is underwater."))
                .setDefaultValue(defaults.general_enableUnderwaterLightCheck)
                .setSaveConsumer(value -> config.general_enableUnderwaterLightCheck = value)
                .build());

        general.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Affect Creative Players"),
                        config.general_affectCreativePlayers)
                .setTooltip(Component.nullToEmpty("Apply Murk's Grasp effect to players in Creative mode."))
                .setDefaultValue(defaults.general_affectCreativePlayers)
                .setSaveConsumer(value -> config.general_affectCreativePlayers = value)
                .build());

        // Effect Category
        ConfigCategory effect = builder.getOrCreateCategory(Component.literal("Effect"));
        effect.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Effect Persistence Time (seconds)"),
                        config.effect_murksGraspPersistenceTime)
                .setTooltip(Component.nullToEmpty("Duration (in seconds) that effects persist after entering a lit area."))
                .setDefaultValue(defaults.effect_murksGraspPersistenceTime)
                .setMin(0.0)
                .setMax(60.0)
                .setSaveConsumer(value -> config.effect_murksGraspPersistenceTime = value)
                .build());

        effect.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Enable Blindness"),
                        config.effect_blindnessEnabled)
                .setTooltip(Component.nullToEmpty("Apply Blindness effect alongside Murk's Grasp."))
                .setDefaultValue(defaults.effect_blindnessEnabled)
                .setSaveConsumer(value -> config.effect_blindnessEnabled = value)
                .build());

        effect.addEntry(entryBuilder.startFloatField(
                        Component.literal("Base Damage"),
                        config.effect_baseDamage)
                .setTooltip(Component.nullToEmpty("Initial damage per interval from Murk's Grasp (in half-hearts)."))
                .setDefaultValue(defaults.effect_baseDamage)
                .setMin(0.0f)
                .setMax(20.0f)
                .setSaveConsumer(value -> config.effect_baseDamage = value)
                .build());

        effect.addEntry(entryBuilder.startFloatField(
                        Component.literal("Max Damage"),
                        config.effect_maxDamage)
                .setTooltip(Component.nullToEmpty("Maximum damage per interval after 60 seconds (in half-hearts). Raised to Base Damage if lower."))
                .setDefaultValue(defaults.effect_maxDamage)
                .setMin(0.0f)
                .setMax(20.0f)
                .setSaveConsumer(value -> config.effect_maxDamage = value)
                .build());

        effect.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Damage Interval (seconds)"),
                        config.effect_damageInterval)
                .setTooltip(Component.nullToEmpty("Time between damage hits from Murk's Grasp (in seconds)."))
                .setDefaultValue(defaults.effect_damageInterval)
                .setMin(1.0)
                .setMax(600.0)
                .setSaveConsumer(value -> config.effect_damageInterval = value)
                .build());

        // Dread Category
        ConfigCategory dread = builder.getOrCreateCategory(Component.literal("Dread"));
        dread.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Enable Dread"),
                        config.dread_enabled)
                .setTooltip(Component.nullToEmpty("A 0-100 meter that fills in darkness and drains in light.\nHigher Dread intensifies the Murk's presence."))
                .setDefaultValue(defaults.dread_enabled)
                .setSaveConsumer(value -> config.dread_enabled = value)
                .build());

        dread.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Fill Rate (per second)"),
                        config.dread_fillPerSecond)
                .setTooltip(Component.nullToEmpty("Dread gained per second in darkness. 1.0 reaches full Dread after 100 seconds."))
                .setDefaultValue(defaults.dread_fillPerSecond)
                .setMin(0.1)
                .setMax(50.0)
                .setSaveConsumer(value -> config.dread_fillPerSecond = value)
                .build());

        dread.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Grasped Fill Multiplier"),
                        config.dread_graspedFillMultiplier)
                .setTooltip(Component.nullToEmpty("Multiplier on Dread gain while gripped by Murk's Grasp."))
                .setDefaultValue(defaults.dread_graspedFillMultiplier)
                .setMin(1.0)
                .setMax(10.0)
                .setSaveConsumer(value -> config.dread_graspedFillMultiplier = value)
                .build());

        dread.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Drain Rate (per second)"),
                        config.dread_drainPerSecond)
                .setTooltip(Component.nullToEmpty("Dread lost per second in light, or where the Murk doesn't apply."))
                .setDefaultValue(defaults.dread_drainPerSecond)
                .setMin(0.1)
                .setMax(50.0)
                .setSaveConsumer(value -> config.dread_drainPerSecond = value)
                .build());

        // Light Source Category
        ConfigCategory lightSource = builder.getOrCreateCategory(Component.literal("Light Source"));
        lightSource.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Dropped Item Radius (blocks)"),
                        config.lightSource_droppedItemRadius)
                .setTooltip(Component.nullToEmpty("Radius (in blocks) to detect dropped light-emitting items."))
                .setDefaultValue(defaults.lightSource_droppedItemRadius)
                .setMin(1.0)
                .setMax(16.0)
                .setSaveConsumer(value -> config.lightSource_droppedItemRadius = value)
                .build());

        lightSource.addEntry(entryBuilder.startDoubleField(
                        Component.literal("Nearby Player Radius (blocks)"),
                        config.lightSource_nearbyPlayerRadius)
                .setTooltip(Component.nullToEmpty("Radius (in blocks) to detect light from nearby players' items."))
                .setDefaultValue(defaults.lightSource_nearbyPlayerRadius)
                .setMin(1.0)
                .setMax(16.0)
                .setSaveConsumer(value -> config.lightSource_nearbyPlayerRadius = value)
                .build());

        // Client Category (this game only; never affects servers)
        ConfigCategory clientCategory = builder.getOrCreateCategory(Component.literal("Client"));
        clientCategory.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Screen Shake"),
                        client.screenShakeEnabled)
                .setTooltip(Component.nullToEmpty("Shake the camera when Murk's Grasp takes hold, and in pulses while it holds on."))
                .setDefaultValue(clientDefaults.screenShakeEnabled)
                .setSaveConsumer(value -> client.screenShakeEnabled = value)
                .build());

        clientCategory.addEntry(entryBuilder.startFloatField(
                        Component.literal("Screen Shake Strength"),
                        client.screenShakeStrength)
                .setTooltip(Component.nullToEmpty("Strength of the camera shake (0.0-2.0)."))
                .setDefaultValue(clientDefaults.screenShakeStrength)
                .setMin(0.0f)
                .setMax(2.0f)
                .setSaveConsumer(value -> client.screenShakeStrength = value)
                .build());

        clientCategory.addEntry(entryBuilder.startFloatField(
                        Component.literal("Whisper Volume"),
                        client.whisperVolume)
                .setTooltip(Component.nullToEmpty("Volume of the Murk's whispers while grasped (0.0-1.0)."))
                .setDefaultValue(clientDefaults.whisperVolume)
                .setMin(0.0f)
                .setMax(1.0f)
                .setSaveConsumer(value -> client.whisperVolume = value)
                .build());

        clientCategory.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Dread Vignette"),
                        client.vignetteEnabled)
                .setTooltip(Component.nullToEmpty("Darken the screen edges as Dread rises and while the Murk is near."))
                .setDefaultValue(clientDefaults.vignetteEnabled)
                .setSaveConsumer(value -> client.vignetteEnabled = value)
                .build());

        clientCategory.addEntry(entryBuilder.startFloatField(
                        Component.literal("Vignette Strength"),
                        client.vignetteStrength)
                .setTooltip(Component.nullToEmpty("Strength of the darkened screen edges (0.0-1.0)."))
                .setDefaultValue(clientDefaults.vignetteStrength)
                .setMin(0.0f)
                .setMax(1.0f)
                .setSaveConsumer(value -> client.vignetteStrength = value)
                .build());

        clientCategory.addEntry(entryBuilder.startBooleanToggle(
                        Component.literal("Presence Sounds"),
                        client.presenceSoundsEnabled)
                .setTooltip(Component.nullToEmpty("Play directional sounds of something moving nearby as Dread rises."))
                .setDefaultValue(clientDefaults.presenceSoundsEnabled)
                .setSaveConsumer(value -> client.presenceSoundsEnabled = value)
                .build());

        return builder.build();
    }
}

package com.enchantedwisp.murk.config;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.gui.DreadEyePlacementScreen;
import com.enchantedwisp.murk.config.gui.MurkSettingsScreen;
import com.enchantedwisp.murk.config.gui.SettingOption;
import com.enchantedwisp.murk.config.gui.SettingsPage;
import com.enchantedwisp.murk.network.MurkNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.ArrayList;
import java.util.List;

public class MurkConfigScreen {
    private final MurkConfig localEdit;
    private String savedRules;

    private MurkConfigScreen() {
        Minecraft mc = Minecraft.getInstance();
        boolean remote = mc.getConnection() != null && mc.getSingleplayerServer() == null;
        localEdit = remote ? null : ConfigIO.copy(TheMurk.getConfig(), MurkConfig::new);
        savedRules = remote ? null : ConfigIO.toJson(localEdit);
    }

    public static Screen createConfigScreen(Screen parent) {
        return new MurkConfigScreen().create(parent);
    }

    private boolean rulesChanged() {
        return localEdit != null && !ConfigIO.toJson(localEdit).equals(savedRules);
    }

    private void save() {
        if (MurkClientSettings.hasChanges()) MurkClientSettings.save();
        if (!rulesChanged() || !TheMurk.saveConfig(localEdit)) return;
        savedRules = ConfigIO.toJson(localEdit);
        MinecraftServer hosted = Minecraft.getInstance().getSingleplayerServer();
        if (hosted != null) {
            hosted.execute(() -> hosted.getPlayerList().getPlayers().forEach(MurkNetworking::sendServerConfig));
        }
    }

    private Screen create(Screen parent) {
        MurkClientConfig client = MurkClientSettings.get();
        MurkClientConfig clientDefaults = new MurkClientConfig();
        List<SettingsPage> configPages = serverPages();
        MurkSettingsScreen[] settingsScreen = new MurkSettingsScreen[1];

        configPages.add(new SettingsPage("Client", "Visuals", "Only affects your game.")
                .add(SettingOption.toggle("Screen Shake", "Shake the camera when Murk's Grasp takes hold, and in pulses while it holds on.",
                        () -> client.screenShakeEnabled, v -> client.screenShakeEnabled = v, clientDefaults.screenShakeEnabled))
                .add(SettingOption.toggle("Screen Flashes", "Flash the screen dark when the Murk takes hold and red when a swipe lands.",
                        () -> client.screenFlashEnabled, v -> client.screenFlashEnabled = v, clientDefaults.screenFlashEnabled))
                .add(SettingOption.toggle("Dread Hearts", "Turn the health bar into Dread hearts while Murk's Grasp holds on.",
                        () -> client.dreadHeartsEnabled, v -> client.dreadHeartsEnabled = v, clientDefaults.dreadHeartsEnabled))
                .add(SettingOption.toggle("Dread Vignette", "Darken the screen edges as Dread rises and while the Murk is near.",
                        () -> client.vignetteEnabled, v -> client.vignetteEnabled = v, clientDefaults.vignetteEnabled))
                .add(SettingOption.toggle("Vignette Veins", "A vein overlay fades in around the screen edges as Dread rises.",
                        () -> client.vignetteVeins, v -> client.vignetteVeins = v, clientDefaults.vignetteVeins))
                .add(SettingOption.toggle("Dread Eye", "Show a small eye on the HUD that opens as Dread rises.\nOff: Dread is only shown through the vignette, sounds and shakes.",
                        () -> client.dreadEyeEnabled, v -> client.dreadEyeEnabled = v, clientDefaults.dreadEyeEnabled))
                .add(SettingOption.action("Dread Eye Placement", "Open an editor to drag the Dread eye anywhere on the HUD.",
                        "Edit...", "between health and hunger",
                        () -> {
                            if (MurkClientSettings.hasChanges()) MurkClientSettings.save();
                            Minecraft.getInstance().gui.setScreen(new DreadEyePlacementScreen(settingsScreen[0]));
                        },
                        () -> {
                            client.dreadEyeX = clientDefaults.dreadEyeX;
                            client.dreadEyeY = clientDefaults.dreadEyeY;
                        }))
                .add(SettingOption.header("Warnings and Grasp"))
                .add(SettingOption.toggle("Enable Warning Text", "Show a warning message in the action bar when Dread nears the Grasp in darkness.",
                        () -> client.enableWarningText, v -> client.enableWarningText = v, clientDefaults.enableWarningText))
                .add(SettingOption.toggle("Enable Grasp Text", "Show a message in the action bar when Murk's Grasp takes hold.",
                        () -> client.enableGraspText, v -> client.enableGraspText = v, clientDefaults.enableGraspText))
                .add(SettingOption.number("Warning Text Cooldown (seconds)", "Time before the warning text can show again.\nIt also only returns after Dread has dropped below the warning threshold,\nso putting a light away at high Dread doesn't repeat it.",
                        0.0, 600.0, () -> client.warningTextCooldown, v -> client.warningTextCooldown = v, clientDefaults.warningTextCooldown))
                .add(SettingOption.toggle("Show Grasp Icon", "Show the Murk's Grasp effect icon in the top-right of the HUD while grasped.\nThe effect and its slowness still apply when hidden.",
                        () -> client.showGraspIcon, v -> client.showGraspIcon = v, clientDefaults.showGraspIcon))
                .add(SettingOption.header("Intensity"))
                .add(SettingOption.number("Screen Shake Strength", "Strength of the camera shake (0.0-2.0).",
                        0.0, 2.0, () -> client.screenShakeStrength, v -> client.screenShakeStrength = (float) v, clientDefaults.screenShakeStrength))
                .add(SettingOption.number("Vignette Strength", "Strength of the darkened screen edges (0.0-1.0).",
                        0.0, 1.0, () -> client.vignetteStrength, v -> client.vignetteStrength = (float) v, clientDefaults.vignetteStrength)));

        configPages.add(new SettingsPage("Client", "Sounds", "Only affects your game.")
                .add(SettingOption.toggle("Presence Sounds", "Play directional sounds of something moving nearby as Dread rises.",
                        () -> client.presenceSoundsEnabled, v -> client.presenceSoundsEnabled = v, clientDefaults.presenceSoundsEnabled))
                .add(SettingOption.number("Whisper Volume", "Volume of the Murk's whispers while grasped (0.0-1.0).",
                        0.0, 1.0, () -> client.whisperVolume, v -> client.whisperVolume = (float) v, clientDefaults.whisperVolume))
                .add(SettingOption.number("Presence Steps Frequency", "How often presence footsteps start, relative to the original pacing (1.0). Lower = longer quiet stretches.",
                        0.1, 2.0, () -> client.presenceStepFrequency, v -> client.presenceStepFrequency = (float) v, clientDefaults.presenceStepFrequency))
                .add(SettingOption.number("Fast Steps Chance", "Chance (0.0-1.0) that a presence walk is something darting around quickly instead of walking.",
                        0.0, 1.0, () -> client.presenceFastStepChance, v -> client.presenceFastStepChance = (float) v, clientDefaults.presenceFastStepChance))
                .add(SettingOption.number("Distant Whisper Frequency", "How often distant whispers play in the dark (0.0-2.0).\n0 = never. Higher = shorter gaps between them.",
                        0.0, 2.0, () -> client.distantWhisperFrequency, v -> client.distantWhisperFrequency = (float) v, clientDefaults.distantWhisperFrequency))
                .add(SettingOption.integer("Distant Whisper Start Dread", "Dread level (0-100) at which distant whispers start.",
                        0, 100, () -> client.distantWhisperStartDread, v -> client.distantWhisperStartDread = v, clientDefaults.distantWhisperStartDread)));

        settingsScreen[0] = new MurkSettingsScreen(parent, Component.literal("The Murk Settings"), TheMurk.VERSION,
                configPages, () -> MurkClientSettings.hasChanges() || rulesChanged(), this::save) {
            private int revision = TheMurk.syncedRevision();

            @Override
            public void tick() {
                super.tick();
                if (localEdit != null || revision == TheMurk.syncedRevision()) return;
                revision = TheMurk.syncedRevision();
                configPages.removeIf(page -> !page.group().equals("Client"));
                configPages.addAll(0, serverPages());
                rebuildWidgets();
            }
        };
        return settingsScreen[0];
    }

    private List<SettingsPage> serverPages() {
        boolean remote = localEdit == null;
        MurkConfig synced = TheMurk.syncedConfig();
        boolean waiting = remote && synced == null;
        String description = waiting ? "Waiting for server settings" : "Server side settings";
        MurkConfig defaults = new MurkConfig();
        MurkConfig config = !remote ? localEdit : waiting ? defaults : ConfigIO.copy(synced, MurkConfig::new);
        List<SettingsPage> pages = new ArrayList<>();

        pages.add(new SettingsPage("The Murk", "General", description)
                .add(SettingOption.toggle("Enable Dynamic Light Support", "Count light-emitting items (held, worn trinkets, dropped, nearby players) based on JSON definitions.\n" + "This works on the server, independent of client-side dynamic light mods.",
                        () -> config.general_enableDynamicLightSupport, v -> config.general_enableDynamicLightSupport = v, defaults.general_enableDynamicLightSupport))
                .add(SettingOption.integer("Light Threshold", "Light level below which Murk's Grasp effect triggers.\nMust be between 0 and 15.",
                        0, 15, () -> config.general_lightThreshold, v -> config.general_lightThreshold = v, defaults.general_lightThreshold))
                .add(SettingOption.toggle("Affect Creative Players", "Apply Murk's Grasp effect to players in Creative mode.",
                        () -> config.general_affectCreativePlayers, v -> config.general_affectCreativePlayers = v, defaults.general_affectCreativePlayers))
                .add(SettingOption.toggle("Enable Underwater Light Check", "Enable light level checks when the player is underwater.",
                        () -> config.general_enableUnderwaterLightCheck, v -> config.general_enableUnderwaterLightCheck = v, defaults.general_enableUnderwaterLightCheck))
                .add(SettingOption.header("Where the Murk Applies"))
                .add(SettingOption.toggle("Use Biome Whitelist", "If true, Murk's Grasp only applies in biomes listed in Biome Whitelist.\nIf false, it applies everywhere except biomes in Biome Blacklist.",
                        () -> config.general_useBiomeWhitelist, v -> config.general_useBiomeWhitelist = v, defaults.general_useBiomeWhitelist))
                .add(SettingOption.stringList("Dimensions", "Dimensions where Murk's Grasp applies.\nUse IDs like \"minecraft:overworld\", \"minecraft:the_nether\", \"minecraft:the_end\".",
                        () -> config.general_dimensions, v -> config.general_dimensions = v, defaults.general_dimensions))
                .add(SettingOption.stringList("Biome Blacklist", "Biomes where Murk's Grasp is disabled when Use Biome Whitelist is false.\n" + "Examples: minecraft:deep_dark, minecraft:plains, minecraft:desert, minecraft:forest",
                        () -> config.general_biomeBlacklist, v -> config.general_biomeBlacklist = v, defaults.general_biomeBlacklist))
                .add(SettingOption.stringList("Biome Whitelist", "Biomes where Murk's Grasp is enabled when Use Biome Whitelist is true.\n" + "Examples: minecraft:plains, minecraft:desert, minecraft:forest, minecraft:swamp",
                        () -> config.general_biomeWhitelist, v -> config.general_biomeWhitelist = v, defaults.general_biomeWhitelist)));

        pages.add(new SettingsPage("The Murk", "Dread", description)
                .add(SettingOption.toggle("Sleeping Clears Dread", "Sleeping in a bed clears all Dread.",
                        () -> config.dread_sleepClears, v -> config.dread_sleepClears = v, defaults.dread_sleepClears))
                .add(SettingOption.number("Warning Threshold", "Dread at which the warning appears while in darkness.\nKept below the Grasp Threshold.",
                        1.0, 99.0, () -> config.dread_warningThreshold, v -> config.dread_warningThreshold = v, defaults.dread_warningThreshold))
                .add(SettingOption.number("Grasp Threshold", "Dread at which Murk's Grasp takes hold while in darkness.\nAt the default fill rate (1.0/s) that's 70 seconds of darkness from zero Dread.",
                        2.0, 100.0, () -> config.dread_graspThreshold, v -> config.dread_graspThreshold = v, defaults.dread_graspThreshold))
                .add(SettingOption.number("Fill Rate (per second)", "Dread gained per second in darkness. 1.0 reaches full Dread after 100 seconds.",
                        0.1, 50.0, () -> config.dread_fillPerSecond, v -> config.dread_fillPerSecond = v, defaults.dread_fillPerSecond))
                .add(SettingOption.number("Drain Rate (per second)", "Dread lost per second in light, or where the Murk doesn't apply.",
                        0.1, 50.0, () -> config.dread_drainPerSecond, v -> config.dread_drainPerSecond = v, defaults.dread_drainPerSecond))
                .add(SettingOption.number("Grasped Fill Multiplier", "Multiplier on Dread gain while gripped by Murk's Grasp.",
                        1.0, 10.0, () -> config.dread_graspedFillMultiplier, v -> config.dread_graspedFillMultiplier = v, defaults.dread_graspedFillMultiplier))
                .add(SettingOption.header("Warning Surges"))
                .add(SettingOption.number("Minimum Warning Time (seconds)", "The warning lasts at least this long in the dark before Murk's Grasp can take hold,\neven if Dread is already past the Grasp Threshold.",
                        0.0, 120.0, () -> config.dread_warningMinDuration, v -> config.dread_warningMinDuration = v, defaults.dread_warningMinDuration))
                .add(SettingOption.number("Warning Surge Min", "During the warning, Dread arrives in random surges every 1-3 seconds.\nSmallest surge.",
                        0.0, 30.0, () -> config.dread_warningSurgeMin, v -> config.dread_warningSurgeMin = v, defaults.dread_warningSurgeMin))
                .add(SettingOption.number("Warning Surge Max", "Largest warning surge. Raised to the minimum if lower.",
                        0.0, 30.0, () -> config.dread_warningSurgeMax, v -> config.dread_warningSurgeMax = v, defaults.dread_warningSurgeMax))
                .add(SettingOption.header("Caves"))
                .add(SettingOption.integer("Cave Depth (blocks)", "Blocks below the surface, with no sky light, before a place counts as a cave.",
                        1, 64, () -> config.dread_caveMinDepth, v -> config.dread_caveMinDepth = v, defaults.dread_caveMinDepth))
                .add(SettingOption.number("Cave Dread Floor", "Dread you settle at while lit in a cave.\nLight alone can't bring it lower until you leave the cave, sleep, or use a calming item.",
                        0.0, 100.0, () -> config.dread_caveFloor, v -> config.dread_caveFloor = v, defaults.dread_caveFloor))
                .add(SettingOption.number("Cave Fill Rate (per second)", "Dread gained per second while lit in a cave, until it reaches the cave floor.",
                        0.0, 10.0, () -> config.dread_caveFillPerSecond, v -> config.dread_caveFillPerSecond = v, defaults.dread_caveFillPerSecond))
                .add(SettingOption.number("Cave Footsteps Chance (%)", "Chance every 30 seconds of hearing distant footsteps while resting at the cave floor in a lit cave.\n0 turns them off. Needs Presence Sounds on in the client settings.",
                        0.0, 100.0, () -> config.dread_caveStepsChance, v -> config.dread_caveStepsChance = v, defaults.dread_caveStepsChance))
                .add(SettingOption.header("Combat"))
                .add(SettingOption.number("Combat Dread Cap", "Highest Dread that fighting can push you to while lit in a cave.\nIn darkness it can go to 100. Raised to the cave floor if lower.",
                        0.0, 100.0, () -> config.dread_combatCap, v -> config.dread_combatCap = v, defaults.dread_combatCap))
                .add(SettingOption.number("Dread per Hit Dealt", "Dread added when you hit a hostile mob in a cave (at most once per second).",
                        0.0, 20.0, () -> config.dread_combatHitDealt, v -> config.dread_combatHitDealt = v, defaults.dread_combatHitDealt))
                .add(SettingOption.number("Dread per Hit Taken", "Dread added when a hostile mob hits you in a cave (at most once per second).",
                        0.0, 20.0, () -> config.dread_combatHitTaken, v -> config.dread_combatHitTaken = v, defaults.dread_combatHitTaken))
                .add(SettingOption.number("Combat Linger (seconds)", "Seconds after the last hit that Dread is held at the combat cap instead of the cave floor.",
                        0.0, 60.0, () -> config.dread_combatLinger, v -> config.dread_combatLinger = v, defaults.dread_combatLinger)));

        pages.add(new SettingsPage("The Murk", "Effect", description)
                .add(SettingOption.toggle("Enable Blindness", "Apply Blindness effect alongside Murk's Grasp.",
                        () -> config.effect_blindnessEnabled, v -> config.effect_blindnessEnabled = v, defaults.effect_blindnessEnabled))
                .add(SettingOption.number("Effect Persistence Time (seconds)", "Duration (in seconds) that effects persist after entering a lit area.",
                        0.0, 60.0, () -> config.effect_murksGraspPersistenceTime, v -> config.effect_murksGraspPersistenceTime = v, defaults.effect_murksGraspPersistenceTime))
                .add(SettingOption.number("Base Damage", "Damage of each hit when the Grasp first takes hold (in half-hearts).",
                        0.0, 20.0, () -> config.effect_baseDamage, v -> config.effect_baseDamage = (float) v, defaults.effect_baseDamage))
                .add(SettingOption.number("Max Damage", "Damage of each hit after 60 seconds of the Grasp (in half-hearts). Raised to Base Damage if lower.",
                        0.0, 20.0, () -> config.effect_maxDamage, v -> config.effect_maxDamage = (float) v, defaults.effect_maxDamage)));

        pages.add(new SettingsPage("The Murk", "Swipes", description)
                .add(SettingOption.number("First Swipe Delay (seconds)", "Seconds from being gripped to the first swipe.",
                        0.25, 10.0, () -> config.swipe_firstDelay, v -> config.swipe_firstDelay = v, defaults.swipe_firstDelay))
                .add(SettingOption.number("Swipe Interval (seconds)", "Seconds between swipes at zero Dread.",
                        0.5, 60.0, () -> config.swipe_interval, v -> config.swipe_interval = v, defaults.swipe_interval))
                .add(SettingOption.number("Swipe Interval at Max Dread (seconds)", "Seconds between swipes at full Dread. Capped at the normal interval.",
                        0.5, 60.0, () -> config.swipe_intervalAtMaxDread, v -> config.swipe_intervalAtMaxDread = v, defaults.swipe_intervalAtMaxDread))
                .add(SettingOption.number("Random Extra Wait (seconds)", "Up to this many extra seconds, picked at random, added to each gap between swipes so the next one can't be timed.",
                        0.0, 30.0, () -> config.swipe_intervalRandom, v -> config.swipe_intervalRandom = v, defaults.swipe_intervalRandom))
                .add(SettingOption.number("Warning Cue Lead (seconds)", "Seconds before each swipe that a growl and quick steps closing in play. 0 turns the cue off.",
                        0.0, 10.0, () -> config.swipe_tellLead, v -> config.swipe_tellLead = v, defaults.swipe_tellLead))
                .add(SettingOption.header("After a Swipe"))
                .add(SettingOption.number("Slowness After Swipe (seconds)", "Seconds of Slowness II after each swipe. 0 turns it off.",
                        0.0, 5.0, () -> config.swipe_slownessDuration, v -> config.swipe_slownessDuration = v, defaults.swipe_slownessDuration))
                .add(SettingOption.number("Blindness After Swipe (seconds)", "Seconds of Blindness after each swipe, if the player isn't already blinded. 0 turns it off.",
                        0.0, 5.0, () -> config.swipe_blindnessDuration, v -> config.swipe_blindnessDuration = v, defaults.swipe_blindnessDuration)));

        pages.add(new SettingsPage("The Murk", "Entity", description)
                .add(SettingOption.number("Appear Distance (blocks)", "How far away it appears, behind or beside you.",
                        6.0, 32.0, () -> config.entity_spawnDistance, v -> config.entity_spawnDistance = v, defaults.entity_spawnDistance))
                .add(SettingOption.number("Run Speed (blocks/second)", "How fast it runs at you.",
                        2.0, 30.0, () -> config.entity_runSpeed, v -> config.entity_runSpeed = v, defaults.entity_runSpeed))
                .add(SettingOption.number("Group Distance (blocks)", "Grasped players this close share one entity: it hunts one of them\nand the others are struck unseen. 0 = each gets their own.",
                        0.0, 128.0, () -> config.entity_groupRadius, v -> config.entity_groupRadius = v, defaults.entity_groupRadius))
                .add(SettingOption.integer("Appear Max Light", "It only appears in spots with at most this much block light.",
                        0, 15, () -> config.entity_spawnMaxLight, v -> config.entity_spawnMaxLight = v, defaults.entity_spawnMaxLight)));

        pages.add(new SettingsPage("The World", "Penalties", description)
                .add(SettingOption.toggle("Enable Penalties", "High Dread slows your walking, mining, attacks and jumps.\nScales from nothing at the start Dread to the maximums at 100.",
                        () -> config.penalty_enabled, v -> config.penalty_enabled = v, defaults.penalty_enabled))
                .add(SettingOption.number("Penalty Start Dread", "Dread where penalties begin. They reach their maximum at 100.",
                        0.0, 99.0, () -> config.penalty_startDread, v -> config.penalty_startDread = v, defaults.penalty_startDread))
                .add(SettingOption.header("Maximum Slowdowns"))
                .add(SettingOption.number("Max Walk Slowdown (%)", "Most walk speed lost at 100 Dread. Stacks with the slowness from the Grasp effect.",
                        0.0, 90.0, () -> config.penalty_maxMove, v -> config.penalty_maxMove = v, defaults.penalty_maxMove))
                .add(SettingOption.number("Max Mining Slowdown (%)", "Most mining speed lost at 100 Dread.",
                        0.0, 90.0, () -> config.penalty_maxMining, v -> config.penalty_maxMining = v, defaults.penalty_maxMining))
                .add(SettingOption.number("Max Attack Slowdown (%)", "Most attack speed lost at 100 Dread.",
                        0.0, 90.0, () -> config.penalty_maxAttack, v -> config.penalty_maxAttack = v, defaults.penalty_maxAttack))
                .add(SettingOption.number("Max Jump Loss (%)", "Most jump strength lost at 100 Dread.",
                        0.0, 90.0, () -> config.penalty_maxJump, v -> config.penalty_maxJump = v, defaults.penalty_maxJump)));

        pages.add(new SettingsPage("The World", "Cave Comfort", description)
                .add(SettingOption.toggle("Enable Gaze Effects", "Staring into dark stretches of a lit cave adds Dread that lingers.\nBeing near a lit campfire lowers the cave floor for a while.",
                        () -> config.gaze_enabled, v -> config.gaze_enabled = v, defaults.gaze_enabled))
                .add(SettingOption.number("Gaze Range (blocks)", "How far ahead the gaze check looks.",
                        4.0, 32.0, () -> config.gaze_range, v -> config.gaze_range = v, defaults.gaze_range))
                .add(SettingOption.header("Dark Stare"))
                .add(SettingOption.number("Dark Stare Min Distance (blocks)", "Your gaze must travel at least this far to count as staring into the dark.\nA dark wall up close does nothing; looking out to the full gaze range always passes.",
                        1.0, 32.0, () -> config.gaze_darkMinDistance, v -> config.gaze_darkMinDistance = v, defaults.gaze_darkMinDistance))
                .add(SettingOption.integer("Dark Stare Light Level", "Block light where your gaze lands at or below this counts as dark.",
                        0, 15, () -> config.gaze_darkLightLevel, v -> config.gaze_darkLightLevel = v, defaults.gaze_darkLightLevel))
                .add(SettingOption.integer("Dark Stare Max Down Angle", "Looking down more steeply than this (degrees) never counts as staring into the dark.",
                        0, 90, () -> config.gaze_darkMaxDownAngle, v -> config.gaze_darkMaxDownAngle = v, defaults.gaze_darkMaxDownAngle))
                .add(SettingOption.number("Dark Stare Time (seconds)", "How long you stare into the dark before Dread starts rising.",
                        0.0, 30.0, () -> config.gaze_darkStareSeconds, v -> config.gaze_darkStareSeconds = v, defaults.gaze_darkStareSeconds))
                .add(SettingOption.number("Dark Stare Fill (per second)", "Dread added per second while you keep staring into the dark.",
                        0.0, 20.0, () -> config.gaze_darkFillPerSecond, v -> config.gaze_darkFillPerSecond = v, defaults.gaze_darkFillPerSecond))
                .add(SettingOption.number("Dark Stare Max Bonus", "Most Dread staring can add on top of the cave floor.\nWith the defaults (30 + 20) this passes the torch knock-off threshold.",
                        0.0, 100.0, () -> config.gaze_darkMaxBonus, v -> config.gaze_darkMaxBonus = v, defaults.gaze_darkMaxBonus))
                .add(SettingOption.number("Dark Stare Linger (seconds)", "How long the extra Dread stays after you look away, before it fades.",
                        0.0, 300.0, () -> config.gaze_darkLingerSeconds, v -> config.gaze_darkLingerSeconds = v, defaults.gaze_darkLingerSeconds))
                .add(SettingOption.number("Dark Stare Fade (per second)", "How fast the extra Dread fades back down to the cave floor.",
                        0.01, 20.0, () -> config.gaze_darkDecayPerSecond, v -> config.gaze_darkDecayPerSecond = v, defaults.gaze_darkDecayPerSecond))
                .add(SettingOption.header("Campfire"))
                .add(SettingOption.number("Campfire Radius (blocks)", "How close a lit campfire must be to calm you.\nYou don't need to look at it.",
                        1.0, 16.0, () -> config.gaze_campfireRange, v -> config.gaze_campfireRange = v, defaults.gaze_campfireRange))
                .add(SettingOption.number("Campfire Calm Level", "While you stay near the campfire, Dread eases down toward this.",
                        0.0, 100.0, () -> config.gaze_campfireFloor, v -> config.gaze_campfireFloor = v, defaults.gaze_campfireFloor))
                .add(SettingOption.number("Campfire Ease Rate (per second)", "How fast Dread eases down while you are near the campfire.",
                        0.01, 20.0, () -> config.gaze_campfireEasePerSecond, v -> config.gaze_campfireEasePerSecond = v, defaults.gaze_campfireEasePerSecond))
                .add(SettingOption.number("Campfire Grace (seconds)", "After you leave the fire, cave Dread waits this long before rising again.\nStaring into the dark ends it early.",
                        0.0, 600.0, () -> config.gaze_campfireGraceSeconds, v -> config.gaze_campfireGraceSeconds = v, defaults.gaze_campfireGraceSeconds))
                .add(SettingOption.header("Beds"))
                .add(SettingOption.toggle("Underground Beds Need a Campfire", "Underground, a bed only works with a lit campfire nearby.\nBeds in a safe room (lit, enclosed, with a door) always work.",
                        () -> config.sleep_undergroundNeedsCampfire, v -> config.sleep_undergroundNeedsCampfire = v, defaults.sleep_undergroundNeedsCampfire))
                .add(SettingOption.integer("Bed Campfire Radius (blocks)", "How close the lit campfire must be to the bed.",
                        1, 16, () -> config.sleep_campfireRadius, v -> config.sleep_campfireRadius = v, defaults.sleep_campfireRadius))
                .add(SettingOption.header("Safe Rooms"))
                .add(SettingOption.toggle("Enable Safe Rooms", "A well-lit, enclosed room with a door does not count as a cave:\nno cave Dread, no combat Dread, no light disruption, and beds work.",
                        () -> config.safeRoom_enabled, v -> config.safeRoom_enabled = v, defaults.safeRoom_enabled))
                .add(SettingOption.toggle("Safe Room Needs a Door", "The room needs a door, trapdoor or fence gate in its walls.",
                        () -> config.safeRoom_requireDoor, v -> config.safeRoom_requireDoor = v, defaults.safeRoom_requireDoor))
                .add(SettingOption.integer("Safe Room Min Light", "Every floor spot in the room needs at least this much block light.",
                        0, 15, () -> config.safeRoom_minLight, v -> config.safeRoom_minLight = v, defaults.safeRoom_minLight))
                .add(SettingOption.integer("Safe Room Min Size (blocks)", "Smallest room, in open blocks, that counts as a base.",
                        2, 4096, () -> config.safeRoom_minSize, v -> config.safeRoom_minSize = v, defaults.safeRoom_minSize))
                .add(SettingOption.integer("Safe Room Max Size (blocks)", "Biggest room, in open blocks, that counts as a base.\nBigger open spaces count as cave. Higher values cost more to check.",
                        16, 8192, () -> config.safeRoom_maxSize, v -> config.safeRoom_maxSize = v, defaults.safeRoom_maxSize)));

        pages.add(new SettingsPage("The World", "Light Disruption", description)
                .add(SettingOption.toggle("Enable Light Disruption", "At high Dread in caves, the Murk snuffs out held candles, nearby candles and campfires.\n40+: held candle flickers. 70+: candles/campfires go out. 90+: held candle smothered.",
                        () -> config.disruption_enabled, v -> config.disruption_enabled = v, defaults.disruption_enabled))
                .add(SettingOption.toggle("Knock Torches Off Walls", "Once Dread reaches the threshold below, the Murk can knock nearby torches off walls and floors,\nor a torch out of your hand. They drop as items (or rarely break).\nChanges the world, so off by default.",
                        () -> config.disruption_popTorches, v -> config.disruption_popTorches = v, defaults.disruption_popTorches))
                .add(SettingOption.number("Torch Knock-Off Threshold", "Dread needed before torches can be knocked off walls.\nDefault 45 sits between the cave floor (30) and the combat cap (60),\nso constant fighting costs torches while resting keeps them safe.",
                        0.0, 100.0, () -> config.disruption_torchPopThreshold, v -> config.disruption_torchPopThreshold = v, defaults.disruption_torchPopThreshold))
                .add(SettingOption.number("Torch Break Chance (%)", "Chance that a knocked torch, from a wall, the ground or your hand,\nis destroyed instead of dropped.",
                        0.0, 100.0, () -> config.disruption_torchBreakChance, v -> config.disruption_torchBreakChance = v, defaults.disruption_torchBreakChance)));

        pages.add(new SettingsPage("The World", "Flower Charms", description)
                .add(SettingOption.toggle("Enable Flower Charms", "Flower crowns (head) and pendants (necklace slot with Trinkets,\notherwise anywhere in your main inventory).",
                        () -> config.charm_enabled, v -> config.charm_enabled = v, defaults.charm_enabled))
                .add(SettingOption.number("Wear per Damage", "Durability a worn crown or pendant loses per point of damage you take.\nFlower ones hold 240, sunflower ones 480. 0 = damage never wears them.",
                        0.0, 40.0, () -> config.charm_wearPerDamage, v -> config.charm_wearPerDamage = v, defaults.charm_wearPerDamage))
                .add(SettingOption.header("Flower Crown & Pendant"))
                .add(SettingOption.number("Flower Cave Dread Time (minutes)", "With a flower crown or pendant, cave Dread takes this long\nto climb to the full cave floor. 0 = normal speed.",
                        0.0, 60.0, () -> config.charm_flowerCaveMinutes, v -> config.charm_flowerCaveMinutes = v, defaults.charm_flowerCaveMinutes))
                .add(SettingOption.number("Flower Dread Speed", "With a flower crown or pendant, other Dread (darkness, staring, combat)\nrises at this fraction of its normal speed. 0.5 = half as fast.",
                        0.0, 1.0, () -> config.charm_flowerGainMultiplier, v -> config.charm_flowerGainMultiplier = v, defaults.charm_flowerGainMultiplier))
                .add(SettingOption.number("Flower Wilt Time (days)", "Minecraft days a worn flower crown or pendant lasts\nbefore it wilts away on its own. 0 = never wilts.",
                        0.0, 30.0, () -> config.charm_flowerWiltDays, v -> config.charm_flowerWiltDays = v, defaults.charm_flowerWiltDays))
                .add(SettingOption.header("Sunflower Crown & Pendant"))
                .add(SettingOption.toggle("Sunflower Blocks Cave Dread", "A sunflower crown or pendant keeps the cave Dread floor\nand the dark stare bonus away.",
                        () -> config.charm_sunflowerBlocksCaveDread, v -> config.charm_sunflowerBlocksCaveDread = v, defaults.charm_sunflowerBlocksCaveDread))
                .add(SettingOption.toggle("Sunflower Blocks Combat Dread", "A sunflower crown or pendant stops fighting from raising Dread.",
                        () -> config.charm_sunflowerBlocksCombatDread, v -> config.charm_sunflowerBlocksCombatDread = v, defaults.charm_sunflowerBlocksCombatDread))
                .add(SettingOption.number("Sunflower Wilt Time (days)", "Minecraft days a worn sunflower crown or pendant lasts\nbefore it wilts away on its own. 0 = never wilts.",
                        0.0, 30.0, () -> config.charm_sunflowerWiltDays, v -> config.charm_sunflowerWiltDays = v, defaults.charm_sunflowerWiltDays)));

        pages.add(new SettingsPage("The World", "Light Source", description)
                .add(SettingOption.number("Dropped Item Radius (blocks)", "Radius (in blocks) to detect dropped light-emitting items.",
                        1.0, 16.0, () -> config.lightSource_droppedItemRadius, v -> config.lightSource_droppedItemRadius = v, defaults.lightSource_droppedItemRadius))
                .add(SettingOption.number("Nearby Player Radius (blocks)", "Radius (in blocks) to detect light from nearby players' items.",
                        1.0, 16.0, () -> config.lightSource_nearbyPlayerRadius, v -> config.lightSource_nearbyPlayerRadius = v, defaults.lightSource_nearbyPlayerRadius)));

        if (remote) {
            for (SettingsPage page : pages) {
                if (waiting) {
                    page.options().clear();
                } else {
                    for (SettingOption option : page.options()) option.lockedWhen(() -> true);
                }
            }
        }
        return pages;
    }
}

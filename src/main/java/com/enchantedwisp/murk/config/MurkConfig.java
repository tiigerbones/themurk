package com.enchantedwisp.murk.config;

import net.minecraft.util.Mth; // used instead of Math.clamp on 1.20.1 (Java 17)

import com.enchantedwisp.murk.TheMurk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

public class MurkConfig {
    @Comment("Enable support for dynamic light sources (held items, worn trinkets, dropped items, nearby players) based on JSON definitions in data/murk/valid_lights/. This allows the server to count item light levels independently of client mods. Default: true")
    public boolean general_enableDynamicLightSupport = true;

    @Comment("Light level below which Murk's Grasp effect is triggered (0-15). Default: 3")
    public int general_lightThreshold = 3;

    @Comment("Whether to show the warning message in the action bar when Dread nears the Grasp. Default: true")
    public boolean general_enableWarningText = true;

    @Comment("Whether to show the \"gripped by Murk's Grasp\" message in the action bar when the Grasp takes hold. Default: true")
    public boolean general_enableGraspText = true;

    @Comment("Seconds before the warning text can show again. It also only shows again after Dread has dropped below the warning threshold, so putting a light away at high Dread doesn't repeat it (0-600). Default: 60.0")
    public double general_warningTextCooldown = 60.0;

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
    public double effect_murksGraspPersistenceTime = 3.0;

    @Comment("Show the Murk's Grasp effect icon in the top-right of the HUD while grasped. The effect still applies when hidden. Default: false")
    public boolean effect_showGraspIcon = false;

    @Comment("Whether Murk's Grasp effect also applies Blindness. Default: true")
    public boolean effect_blindnessEnabled = true;

    @Comment("Damage of each hit when Murk's Grasp first takes hold (0-20). Default: 3.5")
    public float effect_baseDamage = 3.5f;

    @Comment("Damage of each hit after 60 seconds of Murk's Grasp (0-20, at least base damage). Default: 6.0")
    public float effect_maxDamage = 6.0f;

    @Comment("Radius (in blocks) to detect dropped light-emitting items (1-16). Default: 5.0")
    public double lightSource_droppedItemRadius = 5.0;

    @Comment("Radius (in blocks) to detect light from nearby players' items (1-16). Default: 5.0")
    public double lightSource_nearbyPlayerRadius = 5.0;

    @Comment("Dread at which the warning appears while in darkness (1-99, below the grasp threshold). Default: 50.0")
    public double dread_warningThreshold = 50.0;

    @Comment("Dread at which Murk's Grasp takes hold while in darkness (2-100). Default: 70.0")
    public double dread_graspThreshold = 70.0;

    @Comment("Minimum seconds the warning lasts in the dark before Murk's Grasp can take hold, even if Dread is already high enough (0-120). Default: 15.0")
    public double dread_warningMinDuration = 15.0;

    @Comment("During the warning, Dread arrives in random surges every 1-3 seconds instead of filling steadily. Smallest surge (0-30). Default: 1.0")
    public double dread_warningSurgeMin = 1.0;

    @Comment("Largest warning surge (0-30, at least the smallest surge). Default: 5.0")
    public double dread_warningSurgeMax = 5.0;

    @Comment("Dread gained per second in darkness (0.1-50). 1.0 reaches full Dread after 100 seconds. Default: 1.0")
    public double dread_fillPerSecond = 1.0;

    @Comment("Multiplier on Dread gain while gripped by Murk's Grasp (1-10). Default: 2.0")
    public double dread_graspedFillMultiplier = 2.0;

    @Comment("Dread lost per second in light, or where the Murk doesn't apply (0.1-50). Default: 2.5")
    public double dread_drainPerSecond = 2.5;

    @Comment("Blocks below the surface (with no sky light) before a place counts as a cave (1-64). Default: 8")
    public int dread_caveMinDepth = 8;

    @Comment("Dread you settle at while lit in a cave. Light alone can't bring it lower until you leave (0-100). Default: 30.0")
    public double dread_caveFloor = 30.0;

    @Comment("Dread gained per second while lit in a cave, until it reaches the cave floor (0-10). Default: 0.2")
    public double dread_caveFillPerSecond = 0.05;

    @Comment("Chance (percent) every 30 seconds of hearing distant footsteps while resting at the cave floor in a lit cave (0-100). 0 turns them off. Default: 15")
    public double dread_caveStepsChance = 15.0;

    @Comment("Highest Dread that fighting can push you to while lit in a cave (0-100, at least the cave floor). In darkness it can go to 100. Default: 60.0")
    public double dread_combatCap = 60.0;

    @Comment("Dread added when you hit a hostile mob in a cave, at most once per second (0-20). Default: 2.0")
    public double dread_combatHitDealt = 2.0;

    @Comment("Dread added when a hostile mob hits you in a cave, at most once per second (0-20). Default: 4.0")
    public double dread_combatHitTaken = 4.0;

    @Comment("Seconds after the last hit that Dread is held at the combat cap instead of the cave floor (0-60). Default: 10.0")
    public double dread_combatLinger = 10.0;

    @Comment("Sleeping in a bed clears all Dread. Default: true")
    public boolean dread_sleepClears = true;

    @Comment("Shows what is pushing each player's Dread up or down in their action bar, once a second. For tuning; hides other action bar text while on. Default: false")
    public boolean debug_dreadReadout = false;

    @Comment("At high Dread in caves, the Murk snuffs out held candles, nearby candles and campfires. Default: true")
    public boolean disruption_enabled = true;

    @Comment("The Murk can also knock torches off walls (they drop as items). Changes the world, so off by default. Default: false")
    public boolean disruption_popTorches = false;

    @Comment("Dread needed before torches can be knocked off walls. Sits between the cave floor and the combat cap, so fighting non-stop costs you torches. Default: 45")
    public double disruption_torchPopThreshold = 45.0;

    @Comment("Chance (percent) that a knocked torch, from a wall, the ground or your hand, is destroyed instead of dropped (0-100). Default: 5")
    public double disruption_torchBreakChance = 5.0;

    @Comment("Where you look in a lit cave matters: staring into the dark adds Dread, staring into a campfire eases it. Default: true")
    public boolean gaze_enabled = true;

    @Comment("How far (blocks) the gaze check looks (4-32). Default: 16.0")
    public double gaze_range = 16.0;

    @Comment("The gaze must travel at least this far (blocks) to count as staring into the dark, so a dark wall up close does nothing. Looking out to the full gaze range with nothing in the way always passes (1-32). Default: 8.0")
    public double gaze_darkMinDistance = 8.0;

    @Comment("Block light where the gaze lands at or below which it counts as dark (0-15). Default: 3")
    public int gaze_darkLightLevel = 3;

    @Comment("Looking down more steeply than this many degrees never counts as staring into the dark (0-90). Default: 45")
    public int gaze_darkMaxDownAngle = 45;

    @Comment("Seconds of staring into the dark before Dread starts rising (0-30). Default: 3.0")
    public double gaze_darkStareSeconds = 3.0;

    @Comment("Dread added per second while staring into the dark (0-20). Default: 1.5")
    public double gaze_darkFillPerSecond = 1.5;

    @Comment("Most Dread staring can add on top of the cave floor (0-100). Default: 20.0")
    public double gaze_darkMaxBonus = 20.0;

    @Comment("Seconds the stare Dread stays after you look away, before it starts fading (0-300). Default: 20.0")
    public double gaze_darkLingerSeconds = 20.0;

    @Comment("How fast the stare Dread fades back to the cave floor, per second (0.01-20). Default: 0.25")
    public double gaze_darkDecayPerSecond = 0.25;

    @Comment("A lit campfire must be within this many blocks to calm you when you stare into it (1-16). Default: 6.0")
    public double gaze_campfireRange = 6.0;

    @Comment("Seconds of staring into a campfire before it starts calming you (0-30). Default: 5.0")
    public double gaze_campfireStareSeconds = 5.0;

    @Comment("While you keep staring into the campfire, Dread eases down toward this (0-100). Default: 10.0")
    public double gaze_campfireFloor = 10.0;

    @Comment("How fast Dread eases down while staring into the campfire, per second (0.01-20). Default: 1.0")
    public double gaze_campfireEasePerSecond = 1.0;

    @Comment("Seconds after you look away from the campfire before cave Dread starts rising again (0-600). Staring into the dark ends it early. Default: 20.0")
    public double gaze_campfireGraceSeconds = 20.0;

    @Comment("Underground (outside a safe room) a bed only works with a lit campfire nearby. Default: true")
    public boolean sleep_undergroundNeedsCampfire = true;

    @Comment("How close (blocks) the lit campfire must be to the bed (1-16). Default: 6")
    public int sleep_campfireRadius = 6;

    @Comment("A well-lit, enclosed room underground (a proper base) does not count as a cave. Default: true")
    public boolean safeRoom_enabled = true;

    @Comment("Every floor spot in the room needs at least this block light (0-15). Default: 8")
    public int safeRoom_minLight = 8;

    @Comment("Smallest room (open blocks) that counts (2-4096). Default: 12")
    public int safeRoom_minSize = 12;

    @Comment("Biggest room (open blocks) that counts. Bigger open spaces count as cave. Higher values cost more to check (16-8192). Default: 1024")
    public int safeRoom_maxSize = 1024;

    @Comment("The room needs a door, trapdoor or fence gate in its walls. Default: true")
    public boolean safeRoom_requireDoor = true;

    @Comment("High Dread slows your walking, mining, attacks and jumps, scaling up to the maximums at 100 Dread. Default: true")
    public boolean penalty_enabled = true;

    @Comment("Dread where penalties begin (0-99). Default: 50.0")
    public double penalty_startDread = 50.0;

    @Comment("Most walk speed lost at 100 Dread, in percent (0-90). Default: 20")
    public double penalty_maxMove = 20.0;

    @Comment("Most mining speed lost at 100 Dread, in percent (0-90). Default: 40")
    public double penalty_maxMining = 40.0;

    @Comment("Most attack speed lost at 100 Dread, in percent (0-90). Default: 25")
    public double penalty_maxAttack = 25.0;

    @Comment("Most jump strength lost at 100 Dread, in percent (0-90). Default: 20")
    public double penalty_maxJump = 20.0;

    @Comment("Flower crowns and pendants. Sunflower ones keep cave and combat Dread away; flower ones slow Dread and wear out as you take damage. Default: true")
    public boolean charm_enabled = true;

    @Comment("A sunflower crown or pendant keeps the cave Dread floor and the dark stare bonus away. Default: true")
    public boolean charm_sunflowerBlocksCaveDread = true;

    @Comment("A sunflower crown or pendant stops fighting from raising Dread. Default: true")
    public boolean charm_sunflowerBlocksCombatDread = true;

    @Comment("With a flower crown or pendant, cave Dread takes this many minutes to climb to the full cave floor. 0 = normal speed (0-60). Default: 5.0")
    public double charm_flowerCaveMinutes = 5.0;

    @Comment("With a flower crown or pendant, other Dread (darkness, staring, combat) rises at this fraction of its normal speed (0-1). Default: 0.5")
    public double charm_flowerGainMultiplier = 0.5;

    @Comment("Minecraft days a worn flower crown or pendant lasts before it wilts away on its own. 0 = never wilts (0-30). Default: 1.0")
    public double charm_flowerWiltDays = 1.0;

    @Comment("Minecraft days a worn sunflower crown or pendant lasts before it wilts away on its own. 0 = never wilts (0-30). Default: 2.0")
    public double charm_sunflowerWiltDays = 2.0;

    @Comment("Durability a worn crown or pendant loses per point of damage you take. Flower ones hold 240, sunflower ones 480 (0-40). Default: 4.0")
    public double charm_wearPerDamage = 4.0;

    @Comment("How far away (blocks) it appears, behind or beside you (6-32). Default: 14.0")
    public double entity_spawnDistance = 14.0;

    @Comment("How fast it runs at you, in blocks per second (2-30). Default: 9.0")
    public double entity_runSpeed = 9.0;

    @Comment("Grasped players this close share one entity: it hunts one of them and the others are struck unseen. 0 = each gets their own (0-128). Default: 24.0")
    public double entity_groupRadius = 24.0;

    @Comment("It only appears where block light is at most this (0-15). Default: 7")
    public int entity_spawnMaxLight = 7;

    @Comment("Seconds from being gripped to the first swipe (0.25-10). Default: 3.0")
    public double swipe_firstDelay = 3.0;

    @Comment("Seconds between swipes at zero Dread (0.5-60). Default: 10.0")
    public double swipe_interval = 10.0;

    @Comment("Seconds between swipes at full Dread (0.5-60, at most the normal interval). Being grasped means full Dread, so this is the usual gap. Default: 7.0")
    public double swipe_intervalAtMaxDread = 7.0;

    @Comment("Up to this many extra seconds, picked at random, added to each gap between swipes so the next one can't be timed (0-30). Default: 5.0")
    public double swipe_intervalRandom = 5.0;

    @Comment("Seconds before each swipe that a warning cue plays: a growl and quick steps closing in. 0 turns it off (0-10). Default: 2.0")
    public double swipe_tellLead = 2.0;

    @Comment("Seconds of Slowness II after each swipe (0-5). Default: 1.0")
    public double swipe_slownessDuration = 1.0;

    @Comment("Seconds of Blindness after each swipe, if the player isn't already blinded (0-5). Default: 1.0")
    public double swipe_blindnessDuration = 1.0;

    public void sanitize() {
        MurkConfig defaults = new MurkConfig();

        general_lightThreshold = Math.clamp(general_lightThreshold, 0, 15);
        general_warningTextCooldown = clampOrDefault("general_warningTextCooldown", general_warningTextCooldown, 0.0, 600.0, defaults.general_warningTextCooldown);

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

        dread_fillPerSecond = clampOrDefault("dread_fillPerSecond", dread_fillPerSecond, 0.1, 50.0, defaults.dread_fillPerSecond);
        dread_graspedFillMultiplier = clampOrDefault("dread_graspedFillMultiplier", dread_graspedFillMultiplier, 1.0, 10.0, defaults.dread_graspedFillMultiplier);
        dread_drainPerSecond = clampOrDefault("dread_drainPerSecond", dread_drainPerSecond, 0.1, 50.0, defaults.dread_drainPerSecond);
        dread_graspThreshold = clampOrDefault("dread_graspThreshold", dread_graspThreshold, 2.0, 100.0, defaults.dread_graspThreshold);
        dread_warningThreshold = clampOrDefault("dread_warningThreshold", dread_warningThreshold, 1.0, dread_graspThreshold - 1.0, Math.min(defaults.dread_warningThreshold, dread_graspThreshold - 1.0));
        dread_warningMinDuration = clampOrDefault("dread_warningMinDuration", dread_warningMinDuration, 0.0, 120.0, defaults.dread_warningMinDuration);
        dread_warningSurgeMin = clampOrDefault("dread_warningSurgeMin", dread_warningSurgeMin, 0.0, 30.0, defaults.dread_warningSurgeMin);
        dread_warningSurgeMax = clampOrDefault("dread_warningSurgeMax", dread_warningSurgeMax, dread_warningSurgeMin, 30.0, Math.max(defaults.dread_warningSurgeMax, dread_warningSurgeMin));
        dread_caveMinDepth = Math.clamp(dread_caveMinDepth, 1, 64);
        dread_caveFloor = clampOrDefault("dread_caveFloor", dread_caveFloor, 0.0, 100.0, defaults.dread_caveFloor);
        dread_caveFillPerSecond = clampOrDefault("dread_caveFillPerSecond", dread_caveFillPerSecond, 0.0, 10.0, defaults.dread_caveFillPerSecond);
        dread_caveStepsChance = clampOrDefault("dread_caveStepsChance", dread_caveStepsChance, 0.0, 100.0, defaults.dread_caveStepsChance);
        dread_combatCap = clampOrDefault("dread_combatCap", dread_combatCap, dread_caveFloor, 100.0, defaults.dread_combatCap);
        dread_combatHitDealt = clampOrDefault("dread_combatHitDealt", dread_combatHitDealt, 0.0, 20.0, defaults.dread_combatHitDealt);
        dread_combatHitTaken = clampOrDefault("dread_combatHitTaken", dread_combatHitTaken, 0.0, 20.0, defaults.dread_combatHitTaken);
        dread_combatLinger = clampOrDefault("dread_combatLinger", dread_combatLinger, 0.0, 60.0, defaults.dread_combatLinger);
        disruption_torchPopThreshold = clampOrDefault("disruption_torchPopThreshold", disruption_torchPopThreshold, 0.0, 100.0, defaults.disruption_torchPopThreshold);
        disruption_torchBreakChance = clampOrDefault("disruption_torchBreakChance", disruption_torchBreakChance, 0.0, 100.0, defaults.disruption_torchBreakChance);
        gaze_range = clampOrDefault("gaze_range", gaze_range, 4.0, 32.0, defaults.gaze_range);
        gaze_darkMinDistance = clampOrDefault("gaze_darkMinDistance", gaze_darkMinDistance, 1.0, 32.0, defaults.gaze_darkMinDistance);
        gaze_darkLightLevel = Math.clamp(gaze_darkLightLevel, 0, 15);
        gaze_darkMaxDownAngle = Math.clamp(gaze_darkMaxDownAngle, 0, 90);
        gaze_darkStareSeconds = clampOrDefault("gaze_darkStareSeconds", gaze_darkStareSeconds, 0.0, 30.0, defaults.gaze_darkStareSeconds);
        gaze_darkFillPerSecond = clampOrDefault("gaze_darkFillPerSecond", gaze_darkFillPerSecond, 0.0, 20.0, defaults.gaze_darkFillPerSecond);
        gaze_darkMaxBonus = clampOrDefault("gaze_darkMaxBonus", gaze_darkMaxBonus, 0.0, 100.0, defaults.gaze_darkMaxBonus);
        gaze_darkLingerSeconds = clampOrDefault("gaze_darkLingerSeconds", gaze_darkLingerSeconds, 0.0, 300.0, defaults.gaze_darkLingerSeconds);
        gaze_darkDecayPerSecond = clampOrDefault("gaze_darkDecayPerSecond", gaze_darkDecayPerSecond, 0.01, 20.0, defaults.gaze_darkDecayPerSecond);
        gaze_campfireRange = clampOrDefault("gaze_campfireRange", gaze_campfireRange, 1.0, 16.0, defaults.gaze_campfireRange);
        gaze_campfireStareSeconds = clampOrDefault("gaze_campfireStareSeconds", gaze_campfireStareSeconds, 0.0, 30.0, defaults.gaze_campfireStareSeconds);
        gaze_campfireGraceSeconds = clampOrDefault("gaze_campfireGraceSeconds", gaze_campfireGraceSeconds, 0.0, 600.0, defaults.gaze_campfireGraceSeconds);
        gaze_campfireFloor = clampOrDefault("gaze_campfireFloor", gaze_campfireFloor, 0.0, 100.0, defaults.gaze_campfireFloor);
        gaze_campfireEasePerSecond = clampOrDefault("gaze_campfireEasePerSecond", gaze_campfireEasePerSecond, 0.01, 20.0, defaults.gaze_campfireEasePerSecond);
        sleep_campfireRadius = Math.clamp(sleep_campfireRadius, 1, 16);
        safeRoom_minLight = Math.clamp(safeRoom_minLight, 0, 15);
        safeRoom_minSize = Math.clamp(safeRoom_minSize, 2, 4096);
        safeRoom_maxSize = Math.clamp(safeRoom_maxSize, Math.max(16, safeRoom_minSize), 8192);

        penalty_startDread = clampOrDefault("penalty_startDread", penalty_startDread, 0.0, 99.0, defaults.penalty_startDread);
        penalty_maxMove = clampOrDefault("penalty_maxMove", penalty_maxMove, 0.0, 90.0, defaults.penalty_maxMove);
        penalty_maxMining = clampOrDefault("penalty_maxMining", penalty_maxMining, 0.0, 90.0, defaults.penalty_maxMining);
        penalty_maxAttack = clampOrDefault("penalty_maxAttack", penalty_maxAttack, 0.0, 90.0, defaults.penalty_maxAttack);
        penalty_maxJump = clampOrDefault("penalty_maxJump", penalty_maxJump, 0.0, 90.0, defaults.penalty_maxJump);
        charm_flowerGainMultiplier = clampOrDefault("charm_flowerGainMultiplier", charm_flowerGainMultiplier, 0.0, 1.0, defaults.charm_flowerGainMultiplier);
        charm_flowerCaveMinutes = clampOrDefault("charm_flowerCaveMinutes", charm_flowerCaveMinutes, 0.0, 60.0, defaults.charm_flowerCaveMinutes);
        charm_flowerWiltDays = clampOrDefault("charm_flowerWiltDays", charm_flowerWiltDays, 0.0, 30.0, defaults.charm_flowerWiltDays);
        charm_sunflowerWiltDays = clampOrDefault("charm_sunflowerWiltDays", charm_sunflowerWiltDays, 0.0, 30.0, defaults.charm_sunflowerWiltDays);
        charm_wearPerDamage = clampOrDefault("charm_wearPerDamage", charm_wearPerDamage, 0.0, 40.0, defaults.charm_wearPerDamage);
        entity_spawnDistance = clampOrDefault("entity_spawnDistance", entity_spawnDistance, 6.0, 32.0, defaults.entity_spawnDistance);
        entity_runSpeed = clampOrDefault("entity_runSpeed", entity_runSpeed, 2.0, 30.0, defaults.entity_runSpeed);
        entity_groupRadius = clampOrDefault("entity_groupRadius", entity_groupRadius, 0.0, 128.0, defaults.entity_groupRadius);
        entity_spawnMaxLight = Math.clamp(entity_spawnMaxLight, 0, 15);

        swipe_firstDelay = clampOrDefault("swipe_firstDelay", swipe_firstDelay, 0.25, 10.0, defaults.swipe_firstDelay);
        swipe_interval = clampOrDefault("swipe_interval", swipe_interval, 0.5, 60.0, defaults.swipe_interval);
        swipe_intervalAtMaxDread = clampOrDefault("swipe_intervalAtMaxDread", swipe_intervalAtMaxDread, 0.5, swipe_interval, defaults.swipe_intervalAtMaxDread);
        swipe_intervalRandom = clampOrDefault("swipe_intervalRandom", swipe_intervalRandom, 0.0, 30.0, defaults.swipe_intervalRandom);
        swipe_tellLead = clampOrDefault("swipe_tellLead", swipe_tellLead, 0.0, 10.0, defaults.swipe_tellLead);
        swipe_slownessDuration = clampOrDefault("swipe_slownessDuration", swipe_slownessDuration, 0.0, 5.0, defaults.swipe_slownessDuration);
        swipe_blindnessDuration = clampOrDefault("swipe_blindnessDuration", swipe_blindnessDuration, 0.0, 5.0, defaults.swipe_blindnessDuration);

        lightSource_droppedItemRadius = clampOrDefault("lightSource_droppedItemRadius", lightSource_droppedItemRadius, 1.0, 16.0, defaults.lightSource_droppedItemRadius);
        lightSource_nearbyPlayerRadius = clampOrDefault("lightSource_nearbyPlayerRadius", lightSource_nearbyPlayerRadius, 1.0, 16.0, defaults.lightSource_nearbyPlayerRadius);
    }

    public static int ticks(double seconds) {
        return (int) Math.round(seconds * 20);
    }

    public static int atLeastOneTick(double seconds) {
        return Math.max(1, ticks(seconds));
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

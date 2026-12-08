package com.enchantedwisp.murk.util;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import me.shedaniel.autoconfig.AutoConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ConfigCache {
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_config_cache");
    private static MurkConfig config;
    private static int lightThreshold;
    private static int litAreaDurationTicks;
    private static boolean enableCreativeEffect;
    private static boolean enableUnderwaterLightCheck;
    private static boolean enableWarningText;
    private static int warningTextCooldownTicks;
    private static boolean blindnessEnabled;
    private static boolean useBiomeWhitelist;
    private static boolean enableDynamicLightSupport;
    private static List<String> allowedDimensions;
    private static List<String> biomeBlacklist;
    private static List<String> biomeWhitelist;
    private static double droppedItemRadius;
    private static double nearbyPlayerRadius;
    private static float baseDamage;
    private static float maxDamage;
    private static int swipeFirstDelayTicks;
    private static int swipeIntervalTicks;
    private static int swipeIntervalAtMaxDreadTicks;
    private static int swipeIntervalRandomTicks;
    private static int swipeTellLeadTicks;
    private static int swipeSlownessTicks;
    private static int swipeBlindnessTicks;
    private static float dreadFillPerSecond;
    private static float dreadGraspedFillMultiplier;
    private static float dreadDrainPerSecond;
    private static float dreadWarningThreshold;
    private static float dreadGraspThreshold;
    private static int warningMinTicks;
    private static float warningSurgeMin;
    private static float warningSurgeMax;
    private static int caveMinDepth;
    private static float caveDreadFloor;
    private static float caveFillPerSecond;
    private static float caveStepsChance;
    private static float combatDreadCap;
    private static float combatHitDealtDread;
    private static float combatHitTakenDread;
    private static int combatLingerTicks;
    private static boolean sleepClearsDread;
    private static boolean disruptionEnabled;
    private static boolean disruptionPopTorches;
    private static float torchPopThreshold;
    private static double entitySpawnDistance;
    private static double entityRunSpeed;
    private static double entityGroupRadius;
    private static int entitySpawnMaxLight;
    private static boolean penaltiesEnabled;
    private static float penaltyStartDread;
    private static float penaltyMove;
    private static float penaltyMining;
    private static float penaltyAttack;
    private static float penaltyJump;
    private static boolean charmsEnabled;
    private static boolean sunflowerBlocksCaveDread;
    private static boolean sunflowerBlocksCombatDread;
    private static float flowerGainMultiplier;
    private static float charmWearPerDamage;
    private static float flowerCaveMinutes;
    private static float flowerWiltDays;
    private static float sunflowerWiltDays;
    private static float torchBreakChance;
    private static float campfireEasePerSecond;
    private static boolean gazeEnabled;
    private static double gazeRange;
    private static double darkStareMinDistance;
    private static int darkStareLightLevel;
    private static int darkStareMaxDownAngle;
    private static int darkStareTicks;
    private static float darkStareFillPerSecond;
    private static float darkStareMaxBonus;
    private static int darkStareLingerTicks;
    private static float darkStareDecayPerSecond;
    private static double campfireGazeRange;
    private static int campfireStareTicks;
    private static int campfireGraceTicks;
    private static float campfireFloor;
    private static boolean sleepNeedsCampfire;
    private static int sleepCampfireRadius;
    private static boolean safeRoomEnabled;
    private static int safeRoomMinLight;
    private static int safeRoomMinSize;
    private static int safeRoomMaxSize;
    private static boolean safeRoomRequireDoor;

    public static void initialize() {
        updateConfig();
        AutoConfig.getConfigHolder(MurkConfig.class).registerSaveListener((holder, config) -> {
            LOGGER.info("Config saved, updating cache");
            updateConfig();
            return null;
        });
    }

    private static void updateConfig() {
        config = TheMurk.getConfig();
        config.sanitize();
        lightThreshold = config.general_lightThreshold;
        litAreaDurationTicks = (int) (config.effect_murksGraspPersistenceTime * 20);
        enableCreativeEffect = config.general_affectCreativePlayers;
        enableUnderwaterLightCheck = config.general_enableUnderwaterLightCheck;
        enableWarningText = config.general_enableWarningText;
        warningTextCooldownTicks = (int) Math.round(config.general_warningTextCooldown * 20);
        blindnessEnabled = config.effect_blindnessEnabled;
        useBiomeWhitelist = config.general_useBiomeWhitelist;
        enableDynamicLightSupport = config.general_enableDynamicLightSupport;
        allowedDimensions = config.general_dimensions;
        biomeBlacklist = config.general_biomeBlacklist;
        biomeWhitelist = config.general_biomeWhitelist;
        droppedItemRadius = config.lightSource_droppedItemRadius;
        nearbyPlayerRadius = config.lightSource_nearbyPlayerRadius;
        baseDamage = config.effect_baseDamage;
        maxDamage = config.effect_maxDamage;
        swipeFirstDelayTicks = toTicks(config.swipe_firstDelay);
        swipeIntervalTicks = toTicks(config.swipe_interval);
        swipeIntervalAtMaxDreadTicks = toTicks(config.swipe_intervalAtMaxDread);
        swipeIntervalRandomTicks = (int) Math.round(config.swipe_intervalRandom * 20);
        swipeTellLeadTicks = (int) Math.round(config.swipe_tellLead * 20);
        swipeSlownessTicks = (int) Math.round(config.swipe_slownessDuration * 20);
        swipeBlindnessTicks = (int) Math.round(config.swipe_blindnessDuration * 20);
        dreadFillPerSecond = (float) config.dread_fillPerSecond;
        dreadGraspedFillMultiplier = (float) config.dread_graspedFillMultiplier;
        dreadDrainPerSecond = (float) config.dread_drainPerSecond;
        dreadWarningThreshold = (float) config.dread_warningThreshold;
        dreadGraspThreshold = (float) config.dread_graspThreshold;
        warningMinTicks = (int) Math.round(config.dread_warningMinDuration * 20);
        warningSurgeMin = (float) config.dread_warningSurgeMin;
        warningSurgeMax = (float) config.dread_warningSurgeMax;
        caveMinDepth = config.dread_caveMinDepth;
        caveDreadFloor = (float) config.dread_caveFloor;
        caveFillPerSecond = (float) config.dread_caveFillPerSecond;
        caveStepsChance = (float) (config.dread_caveStepsChance / 100.0);
        combatDreadCap = (float) config.dread_combatCap;
        combatHitDealtDread = (float) config.dread_combatHitDealt;
        combatHitTakenDread = (float) config.dread_combatHitTaken;
        combatLingerTicks = (int) Math.round(config.dread_combatLinger * 20);
        sleepClearsDread = config.dread_sleepClears;
        disruptionEnabled = config.disruption_enabled;
        disruptionPopTorches = config.disruption_popTorches;
        torchPopThreshold = (float) config.disruption_torchPopThreshold;
        entitySpawnDistance = config.entity_spawnDistance;
        entityRunSpeed = config.entity_runSpeed;
        entityGroupRadius = config.entity_groupRadius;
        entitySpawnMaxLight = config.entity_spawnMaxLight;
        penaltiesEnabled = config.penalty_enabled;
        penaltyStartDread = (float) config.penalty_startDread;
        penaltyMove = (float) (config.penalty_maxMove / 100.0);
        penaltyMining = (float) (config.penalty_maxMining / 100.0);
        penaltyAttack = (float) (config.penalty_maxAttack / 100.0);
        penaltyJump = (float) (config.penalty_maxJump / 100.0);
        charmsEnabled = config.charm_enabled;
        sunflowerBlocksCaveDread = config.charm_sunflowerBlocksCaveDread;
        sunflowerBlocksCombatDread = config.charm_sunflowerBlocksCombatDread;
        flowerGainMultiplier = (float) config.charm_flowerGainMultiplier;
        charmWearPerDamage = (float) config.charm_wearPerDamage;
        flowerCaveMinutes = (float) config.charm_flowerCaveMinutes;
        flowerWiltDays = (float) config.charm_flowerWiltDays;
        sunflowerWiltDays = (float) config.charm_sunflowerWiltDays;
        torchBreakChance = (float) (config.disruption_torchBreakChance / 100.0);
        campfireEasePerSecond = (float) config.gaze_campfireEasePerSecond;
        gazeEnabled = config.gaze_enabled;
        gazeRange = config.gaze_range;
        darkStareMinDistance = config.gaze_darkMinDistance;
        darkStareLightLevel = config.gaze_darkLightLevel;
        darkStareMaxDownAngle = config.gaze_darkMaxDownAngle;
        darkStareTicks = toTicks(config.gaze_darkStareSeconds);
        darkStareFillPerSecond = (float) config.gaze_darkFillPerSecond;
        darkStareMaxBonus = (float) config.gaze_darkMaxBonus;
        darkStareLingerTicks = toTicks(config.gaze_darkLingerSeconds);
        darkStareDecayPerSecond = (float) config.gaze_darkDecayPerSecond;
        campfireGazeRange = config.gaze_campfireRange;
        campfireStareTicks = toTicks(config.gaze_campfireStareSeconds);
        campfireGraceTicks = toTicks(config.gaze_campfireGraceSeconds);
        campfireFloor = (float) config.gaze_campfireFloor;
        sleepNeedsCampfire = config.sleep_undergroundNeedsCampfire;
        sleepCampfireRadius = config.sleep_campfireRadius;
        safeRoomEnabled = config.safeRoom_enabled;
        safeRoomMinLight = config.safeRoom_minLight;
        safeRoomMinSize = config.safeRoom_minSize;
        safeRoomMaxSize = config.safeRoom_maxSize;
        safeRoomRequireDoor = config.safeRoom_requireDoor;
    }

    public static int getLightThreshold() {
        return lightThreshold;
    }

    public static int getLitAreaDurationTicks() {
        return litAreaDurationTicks;
    }

    public static boolean isCreativeEffectEnabled() {
        return enableCreativeEffect;
    }

    public static boolean isUnderwaterLightCheckEnabled() {
        return enableUnderwaterLightCheck;
    }

    public static boolean isWarningTextEnabled() {
        return enableWarningText;
    }

    public static int getWarningTextCooldownTicks() {
        return warningTextCooldownTicks;
    }

    public static boolean isBlindnessEnabled() {
        return blindnessEnabled;
    }

    public static boolean useBiomeWhitelist() {
        return useBiomeWhitelist;
    }

    public static boolean isDynamicLightSupportEnabled() {
        return enableDynamicLightSupport;
    }

    public static List<String> getAllowedDimensions() {
        return allowedDimensions;
    }

    public static List<String> getBiomeBlacklist() {
        return biomeBlacklist;
    }

    public static List<String> getBiomeWhitelist() {
        return biomeWhitelist;
    }

    public static double getDroppedItemRadius() {
        return droppedItemRadius;
    }

    public static double getNearbyPlayerRadius() {
        return nearbyPlayerRadius;
    }

    public static float getBaseDamage() {
       return baseDamage;
    }

    public static float getMaxDamage() {
        return maxDamage;
    }

    private static int toTicks(double seconds) {
        return Math.max(1, (int) Math.round(seconds * 20));
    }

    public static int getSwipeFirstDelayTicks() {
        return swipeFirstDelayTicks;
    }

    public static int getSwipeIntervalTicks() {
        return swipeIntervalTicks;
    }

    public static int getSwipeIntervalAtMaxDreadTicks() {
        return swipeIntervalAtMaxDreadTicks;
    }

    public static int getSwipeIntervalRandomTicks() {
        return swipeIntervalRandomTicks;
    }

    public static int getSwipeTellLeadTicks() {
        return swipeTellLeadTicks;
    }

    public static int getSwipeSlownessTicks() {
        return swipeSlownessTicks;
    }

    public static int getSwipeBlindnessTicks() {
        return swipeBlindnessTicks;
    }

    public static float getDreadFillPerSecond() {
        return dreadFillPerSecond;
    }

    public static float getDreadGraspedFillMultiplier() {
        return dreadGraspedFillMultiplier;
    }

    public static float getDreadDrainPerSecond() {
        return dreadDrainPerSecond;
    }

    public static float getDreadWarningThreshold() {
        return dreadWarningThreshold;
    }

    public static float getDreadGraspThreshold() {
        return dreadGraspThreshold;
    }

    public static int getWarningMinTicks() {
        return warningMinTicks;
    }

    public static float getWarningSurgeMin() {
        return warningSurgeMin;
    }

    public static float getWarningSurgeMax() {
        return warningSurgeMax;
    }

    public static int getCaveMinDepth() {
        return caveMinDepth;
    }

    public static float getCaveDreadFloor() {
        return caveDreadFloor;
    }

    public static float getCaveFillPerSecond() {
        return caveFillPerSecond;
    }

    public static float getCaveStepsChance() {
        return caveStepsChance;
    }

    public static float getCombatDreadCap() {
        return combatDreadCap;
    }

    public static float getCombatHitDealtDread() {
        return combatHitDealtDread;
    }

    public static float getCombatHitTakenDread() {
        return combatHitTakenDread;
    }

    public static int getCombatLingerTicks() {
        return combatLingerTicks;
    }

    public static boolean isSleepClearsDread() {
        return sleepClearsDread;
    }

    public static boolean isDisruptionEnabled() {
        return disruptionEnabled;
    }

    public static boolean isDisruptionPopTorches() {
        return disruptionPopTorches;
    }

    public static float getTorchPopThreshold() {
        return torchPopThreshold;
    }

    public static float getTorchBreakChance() {
        return torchBreakChance;
    }

    public static float getCampfireEasePerSecond() {
        return campfireEasePerSecond;
    }

    public static boolean isGazeEnabled() {
        return gazeEnabled;
    }

    public static double getGazeRange() {
        return gazeRange;
    }

    public static double getDarkStareMinDistance() {
        return darkStareMinDistance;
    }

    public static int getDarkStareLightLevel() {
        return darkStareLightLevel;
    }

    public static int getDarkStareMaxDownAngle() {
        return darkStareMaxDownAngle;
    }

    public static int getDarkStareTicks() {
        return darkStareTicks;
    }

    public static float getDarkStareFillPerSecond() {
        return darkStareFillPerSecond;
    }

    public static float getDarkStareMaxBonus() {
        return darkStareMaxBonus;
    }

    public static int getDarkStareLingerTicks() {
        return darkStareLingerTicks;
    }

    public static float getDarkStareDecayPerSecond() {
        return darkStareDecayPerSecond;
    }

    public static double getCampfireGazeRange() {
        return campfireGazeRange;
    }

    public static int getCampfireStareTicks() {
        return campfireStareTicks;
    }

    public static int getCampfireGraceTicks() {
        return campfireGraceTicks;
    }

    public static float getCampfireFloor() {
        return campfireFloor;
    }

    public static boolean isSleepNeedsCampfire() {
        return sleepNeedsCampfire;
    }

    public static int getSleepCampfireRadius() {
        return sleepCampfireRadius;
    }

    public static boolean isSafeRoomEnabled() {
        return safeRoomEnabled;
    }

    public static int getSafeRoomMinLight() {
        return safeRoomMinLight;
    }

    public static int getSafeRoomMinSize() {
        return safeRoomMinSize;
    }

    public static int getSafeRoomMaxSize() {
        return safeRoomMaxSize;
    }

    public static boolean isSafeRoomRequireDoor() {
        return safeRoomRequireDoor;
    }

    public static double getEntitySpawnDistance() {
        return entitySpawnDistance;
    }

    public static double getEntityRunSpeed() {
        return entityRunSpeed;
    }

    public static double getEntityGroupRadius() {
        return entityGroupRadius;
    }

    public static int getEntitySpawnMaxLight() {
        return entitySpawnMaxLight;
    }

    public static boolean isPenaltiesEnabled() {
        return penaltiesEnabled;
    }

    public static float getPenaltyStartDread() {
        return penaltyStartDread;
    }

    public static float getPenaltyMove() {
        return penaltyMove;
    }

    public static float getPenaltyMining() {
        return penaltyMining;
    }

    public static float getPenaltyAttack() {
        return penaltyAttack;
    }

    public static float getPenaltyJump() {
        return penaltyJump;
    }

    public static boolean isCharmsEnabled() {
        return charmsEnabled;
    }

    public static boolean isSunflowerBlocksCaveDread() {
        return sunflowerBlocksCaveDread;
    }

    public static boolean isSunflowerBlocksCombatDread() {
        return sunflowerBlocksCombatDread;
    }

    public static float getFlowerGainMultiplier() {
        return flowerGainMultiplier;
    }

    public static float getCharmWearPerDamage() {
        return charmWearPerDamage;
    }

    public static float getFlowerCaveMinutes() {
        return flowerCaveMinutes;
    }

    public static float getFlowerWiltDays() {
        return flowerWiltDays;
    }

    public static float getSunflowerWiltDays() {
        return sunflowerWiltDays;
    }

}
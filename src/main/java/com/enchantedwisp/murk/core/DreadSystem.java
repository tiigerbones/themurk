package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.util.ConfigCache;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

public final class DreadSystem {
    private static final int SURGE_DELAY_MIN = 20;
    private static final int SURGE_DELAY_MAX = 60;
    private static final int CAVE_STEPS_INTERVAL = 30 * 20;

    private DreadSystem() {}

    public static MurkState tick(ServerPlayer player, Phases phase, MurkState state) {
        float dread = state.dread();
        DreadContext ctx = DreadContext.get(player);
        float drain = ConfigCache.getDreadDrainPerSecond() / 20.0f;
        int warningTicks = ctx.trackWarning(phase == Phases.WARNING);
        FlowerCharms.refresh(player, ctx);
        FlowerCharms.tickWilt(player, ctx);
        float gainScale = FlowerCharms.gainScale(ctx);
        boolean noCaveDread = FlowerCharms.blocksCaveDread(ctx);

        if (ConfigCache.isSleepClearsDread() && player.isSleepingLongEnough()) {
            dread = 0.0f;
        } else if (state.isInDarkness(ConfigCache.getLightThreshold())) {
            float fill = ConfigCache.getDreadFillPerSecond() / 20.0f;
            if (phase == Phases.GRASPED) {
                fill *= ConfigCache.getDreadGraspedFillMultiplier();
            } else if (phase == Phases.WARNING) {
                // During the warning Dread comes in unpredictable surges instead of a steady climb.
                fill = warningSurge(player, ctx, warningTicks);
            }
            dread += fill * gainScale;
        } else if (state.validEnv() && ctx.isUnderground()) {
            // Lit, but still in a cave: Dread settles at the cave floor instead of draining away.
            // Staring into the dark adds a slowly fading bonus on top. Staring into a campfire eases
            float floor = ctx.isCalm() || noCaveDread ? 0.0f : ConfigCache.getCaveDreadFloor();
            float target = noCaveDread ? floor : floor + ctx.stareBonus;
            if (ctx.isCampfireCalming()) {
                float calm = Math.min(floor, ConfigCache.getCampfireFloor());
                if (dread > calm) {
                    dread = Math.max(calm, dread - ConfigCache.getCampfireEasePerSecond() / 20.0f);
                }
            } else if (dread < target) {
                if (!ctx.isWarmed()) {
                    // A flower charm stretches the climb to the cave floor out to several minutes.
                    float rate = dread < floor
                            ? FlowerCharms.caveFillRate(ctx, ConfigCache.getCaveFillPerSecond(), floor)
                            : ConfigCache.getDarkStareFillPerSecond() * gainScale;
                    dread = Math.min(target, dread + rate / 20.0f);
                }
            } else {
                if (floor > 0.0f && !ctx.inCombat()) {
                    tickCaveSteps(player, ctx);
                }
                // Follows a fading stare bonus down slowly; anything above it drains at the normal rate.
                float hold = ctx.inCombat() && !FlowerCharms.blocksCombatDread(ctx)
                        ? Math.max(target, ConfigCache.getCombatDreadCap())
                        : target;
                if (dread > hold) {
                    dread = Math.max(hold, dread - drain);
                }
            }
        } else {
            dread -= drain;
        }

        state = state.withDread(dread);
        syncIfChanged(player, state.dread());
        return state;
    }

    // Resting at the cave floor: now and then something walks by in the distance.
    private static void tickCaveSteps(ServerPlayer player, DreadContext ctx) {
        if (ctx.ticks < ctx.nextCaveStepsRoll) {
            return;
        }
        ctx.nextCaveStepsRoll = ctx.ticks + CAVE_STEPS_INTERVAL;
        float chance = ConfigCache.getCaveStepsChance();
        if (chance > 0.0f && player.getRandom().nextFloat() < chance) {
            ServerPlayNetworking.send(player, CaveStepsPayload.INSTANCE);
        }
    }

    private static float warningSurge(ServerPlayer player, DreadContext ctx, int warningTicks) {
        RandomSource random = player.getRandom();
        if (warningTicks <= 1) {
            ctx.surgeCooldown = nextSurgeDelay(random);
            return 0.0f;
        }
        if (--ctx.surgeCooldown > 0) {
            return 0.0f;
        }
        ctx.surgeCooldown = nextSurgeDelay(random);
        float min = ConfigCache.getWarningSurgeMin();
        float max = ConfigCache.getWarningSurgeMax();
        return min + random.nextFloat() * (max - min);
    }

    private static int nextSurgeDelay(RandomSource random) {
        return SURGE_DELAY_MIN + random.nextInt(SURGE_DELAY_MAX - SURGE_DELAY_MIN + 1);
    }

    // For changes outside the tick (combat, calming items). Saves the state and syncs the meter.
    public static void setDread(ServerPlayer player, MurkState state, float dread) {
        MurkState updated = state.withDread(dread);
        player.setAttached(MurkAttachments.STATE, updated);
        syncIfChanged(player, updated.dread());
    }

    public static int displayValue(float dread) {
        return (int) Math.floor(dread);
    }

    private static void syncIfChanged(ServerPlayer player, float dread) {
        int display = displayValue(dread);
        if (MurkAttachments.getDread(player) != display) {
            player.setAttached(MurkAttachments.DREAD, display);
        }
    }
}

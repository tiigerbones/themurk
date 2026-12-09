package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.effect.CalmEffect;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.registry.Effects;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.RandomSource;

public final class DreadSystem {
    private static final int SURGE_DELAY_MIN = 20;
    private static final int SURGE_DELAY_MAX = 60;
    private static final int CAVE_STEPS_INTERVAL = 30 * 20;
    private static final int CALM_SYNC_SLACK = 20;

    private DreadSystem() {}

    public static MurkState tick(ServerPlayer player, Phases phase, MurkState state) {
        float dread = state.dread();
        DreadContext ctx = DreadContext.get(player);
        float drain = ((float) TheMurk.getConfig().dread_drainPerSecond) / 20.0f;
        int warningTicks = ctx.trackWarning(phase == Phases.WARNING);
        FlowerCharms.refresh(player, ctx);
        FlowerCharms.tickWilt(player, ctx);
        float gainScale = FlowerCharms.gainScale(ctx);
        boolean noCaveDread = FlowerCharms.blocksCaveDread(ctx);
        // Calm (from calming items): no cave or combat Dread while it lasts. Darkness still fills Dread.
        boolean calm = syncCalm(player, ctx);

        if (TheMurk.getConfig().dread_sleepClears && player.isSleepingLongEnough()) {
            dread = 0.0f;
        } else if (state.isInDarkness(TheMurk.getConfig().general_lightThreshold)) {
            float fill = ((float) TheMurk.getConfig().dread_fillPerSecond) / 20.0f;
            if (phase == Phases.GRASPED) {
                fill *= ((float) TheMurk.getConfig().dread_graspedFillMultiplier);
            } else if (phase == Phases.WARNING) {
                // During the warning Dread comes in unpredictable surges instead of a steady climb.
                fill = warningSurge(player, ctx, warningTicks);
            }
            dread += fill * gainScale;
        } else if (state.validEnv() && ctx.isUnderground()) {
            // Lit, but still in a cave: Dread settles at the cave floor instead of draining away.
            // Staring into the dark adds a slowly fading bonus on top. Staring into a campfire eases
            float floor = calm || noCaveDread ? 0.0f : ((float) TheMurk.getConfig().dread_caveFloor);
            float target = calm || noCaveDread ? floor : floor + ctx.stareBonus;
            if (ctx.isCampfireCalming()) {
                float campfireTarget = Math.min(floor, ((float) TheMurk.getConfig().gaze_campfireFloor));
                if (dread > campfireTarget) {
                    dread = Math.max(campfireTarget, dread - ((float) TheMurk.getConfig().gaze_campfireEasePerSecond) / 20.0f);
                }
            } else if (dread < target) {
                if (!ctx.isWarmed()) {
                    // A flower charm stretches the climb to the cave floor out to several minutes.
                    float rate = dread < floor
                            ? FlowerCharms.caveFillRate(ctx, ((float) TheMurk.getConfig().dread_caveFillPerSecond), floor)
                            : ((float) TheMurk.getConfig().gaze_darkFillPerSecond) * gainScale;
                    dread = Math.min(target, dread + rate / 20.0f);
                }
            } else {
                if (floor > 0.0f && !ctx.inCombat()) {
                    tickCaveSteps(player, ctx);
                }
                // Follows a fading stare bonus down slowly; anything above it drains at the normal rate.
                float hold = ctx.inCombat() && !calm && !FlowerCharms.blocksCombatDread(ctx)
                        ? Math.max(target, ((float) TheMurk.getConfig().dread_combatCap))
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
        float chance = ((float) (TheMurk.getConfig().dread_caveStepsChance / 100.0));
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
        float min = ((float) TheMurk.getConfig().dread_warningSurgeMin);
        float max = ((float) TheMurk.getConfig().dread_warningSurgeMax);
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
            if (display > 0) {
                MurkAdvancements.award(player, MurkAdvancements.ROOT);
            }
            if (display >= (int) MurkState.MAX_DREAD) {
                MurkAdvancements.award(player, MurkAdvancements.CONSUMED);
            }
        }
    }

    // Keeps the Calm effect and the calm timer in step. The timer is the source of truth, except when the
    // effect outlasts it (rejoining, /effect give), then the timer follows the effect. Milk clearing the
    // effect early just puts it back.
    private static boolean syncCalm(ServerPlayer player, DreadContext ctx) {
        MobEffectInstance effect = player.getEffect(Effects.CALM);
        int shown = effect == null ? 0
                : effect.isInfiniteDuration() ? Integer.MAX_VALUE / 2 : effect.getDuration();
        if (shown > ctx.calmTicks + CALM_SYNC_SLACK) {
            ctx.calmTicks = shown;
        } else if (ctx.calmTicks > 0 && shown < ctx.calmTicks - CALM_SYNC_SLACK) {
            player.addEffect(CalmEffect.instance(ctx.calmTicks));
        }
        return ctx.calmTicks > 0;
    }
}

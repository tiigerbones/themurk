package com.enchantedwisp.murk.core.dread;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.charm.FlowerCharms;
import com.enchantedwisp.murk.core.phase.Phases;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

// The built-in influences, in the order they run. A new mechanic (depth, companions, ...) is one more
// entry here, or a register() call from elsewhere.
public final class DreadInfluences {
    private static final int SURGE_DELAY_MIN = 20;
    private static final int SURGE_DELAY_MAX = 60;

    // Sleeping long enough clears all Dread.
    public static final DreadInfluence SLEEP = (player, phase, state, ctx, tally) -> {
        if (TheMurk.getConfig().dread_sleepClears && player.isSleepingLongEnough()) {
            tally.reset("sleep");
        }
    };

    // Darkness: steady fill, doubled while grasped, random surges during the warning.
    public static final DreadInfluence DARKNESS = (player, phase, state, ctx, tally) -> {
        if (tally.isReset() || !state.isInDarkness(config().general_lightThreshold)) {
            return;
        }
        float fill = ((float) config().dread_fillPerSecond) / 20.0f;
        if (phase == Phases.GRASPED) {
            fill *= ((float) config().dread_graspedFillMultiplier);
        } else if (phase == Phases.WARNING) {
            fill = warningSurge(player, ctx, ctx.warningTicks());
        }
        tally.dark(fill);
    };

    // Lit, but in a cave: Dread settles at the cave floor.
    public static final DreadInfluence CAVE = (player, phase, state, ctx, tally) -> {
        if (state.validEnv() && ctx.isUnderground()) {
            tally.cave(((float) config().dread_caveFloor), ((float) config().dread_caveFillPerSecond));
        }
    };

    // Cave comfort in a lit cave: staring into the dark adds a fading bonus, being near a campfire eases Dread down.
    public static final DreadInfluence GAZE = (player, phase, state, ctx, tally) -> {
        tally.stare(ctx.stareBonus, ((float) config().gaze_darkFillPerSecond));
        if (ctx.isCampfireCalming()) {
            tally.easeTo(((float) config().gaze_campfireFloor), ((float) config().gaze_campfireEasePerSecond));
        } else if (ctx.isWarmed()) {
            tally.warm();
        }
    };

    // Recent fighting holds Dread up at the combat cap in a lit cave.
    public static final DreadInfluence COMBAT = (player, phase, state, ctx, tally) -> {
        if (ctx.inCombat()) {
            tally.combat(((float) config().dread_combatCap));
        }
    };

    // Calm (from calming items): no cave or combat Dread while it lasts. Darkness still fills Dread.
    public static final DreadInfluence CALM = (player, phase, state, ctx, tally) -> {
        if (ctx.isCalm()) {
            tally.blockCave("calm");
            tally.blockCombat("calm");
        }
    };

    // Flower charms slow gains and the cave climb; sunflower charms block cave and combat Dread.
    public static final DreadInfluence CHARMS = (player, phase, state, ctx, tally) -> {
        if (ctx.flowerCharm) {
            tally.scaleGains(FlowerCharms.gainScale(ctx), "flower charm");
            float minutes = ((float) config().charm_flowerCaveMinutes);
            if (minutes > 0.0f) {
                tally.slowCaveClimb(minutes);
            }
        }
        if (FlowerCharms.blocksCaveDread(ctx)) {
            tally.blockCave("sunflower charm");
        }
        if (FlowerCharms.blocksCombatDread(ctx)) {
            tally.blockCombat("sunflower charm");
        }
    };

    // Whatever isn't held up drains away at the normal rate.
    public static final DreadInfluence DRAIN = (player, phase, state, ctx, tally) ->
            tally.drain(((float) config().dread_drainPerSecond));

    private static final List<DreadInfluence> ALL = new ArrayList<>(List.of(
            SLEEP, DARKNESS, CAVE, GAZE, COMBAT, CALM, CHARMS, DRAIN));

    private DreadInfluences() {}

    public static void register(DreadInfluence influence) {
        ALL.add(influence);
    }

    public static DreadTally tally(ServerPlayer player, Phases phase, MurkState state, DreadContext ctx) {
        DreadTally tally = new DreadTally();
        for (DreadInfluence influence : ALL) {
            influence.apply(player, phase, state, ctx, tally);
        }
        return tally;
    }

    private static MurkConfig config() {
        return TheMurk.getConfig();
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
        float min = ((float) config().dread_warningSurgeMin);
        float max = ((float) config().dread_warningSurgeMax);
        return min + random.nextFloat() * (max - min);
    }

    private static int nextSurgeDelay(RandomSource random) {
        return SURGE_DELAY_MIN + random.nextInt(SURGE_DELAY_MAX - SURGE_DELAY_MIN + 1);
    }
}

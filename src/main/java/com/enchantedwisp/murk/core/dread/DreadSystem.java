package com.enchantedwisp.murk.core.dread;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAdvancements;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.charm.FlowerCharms;
import com.enchantedwisp.murk.core.phase.Phases;
import com.enchantedwisp.murk.effect.CalmEffect;
import com.enchantedwisp.murk.network.CaveStepsPayload;
import com.enchantedwisp.murk.registry.Effects;
import com.enchantedwisp.murk.platform.MurkPlatform;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

public final class DreadSystem {
    private static final int CAVE_STEPS_INTERVAL = 30 * 20;
    private static final int CALM_SYNC_SLACK = 20;
    private static final int READOUT_INTERVAL = 20;

    private DreadSystem() {}

    public static MurkState tick(ServerPlayer player, Phases phase, MurkState state) {
        DreadContext ctx = DreadContext.get(player);
        // Upkeep first, so the influences below read this tick's values.
        ctx.trackWarning(phase == Phases.WARNING);
        FlowerCharms.refresh(player, ctx);
        FlowerCharms.tickWilt(player, ctx);
        syncCalm(player, ctx);

        // Every influence (DreadInfluences) has its say, then the tally decides the new Dread.
        DreadTally tally = DreadInfluences.tally(player, phase, state, ctx);
        float dread = tally.resolve(state.dread());
        if (tally.restingAtFloor()) {
            tickCaveSteps(player, ctx);
        }
        if (TheMurk.getConfig().debug_dreadReadout && ctx.ticks % READOUT_INTERVAL == 0) {
            player.sendSystemMessage(Component.literal(tally.describe()), true);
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
            MurkPlatform.send(player, CaveStepsPayload.INSTANCE);
        }
    }

    // For changes outside the tick (combat, calming items). Saves the state and syncs the meter.
    public static void setDread(ServerPlayer player, MurkState state, float dread) {
        MurkState updated = state.withDread(dread);
        MurkAttachments.setState(player, updated);
        syncIfChanged(player, updated.dread());
    }

    public static int displayValue(float dread) {
        return (int) Math.floor(dread);
    }

    private static void syncIfChanged(ServerPlayer player, float dread) {
        int display = displayValue(dread);
        DreadContext ctx = DreadContext.get(player);
        if (ctx.shownDread != display) {
            ctx.shownDread = display;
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
    private static void syncCalm(ServerPlayer player, DreadContext ctx) {
        MobEffectInstance effect = player.getEffect(Effects.CALM);
        int shown = effect == null ? 0
                : effect.isInfiniteDuration() ? Integer.MAX_VALUE / 2 : effect.getDuration();
        if (shown > ctx.calmTicks + CALM_SYNC_SLACK) {
            ctx.calmTicks = shown;
        } else if (ctx.calmTicks > 0 && shown < ctx.calmTicks - CALM_SYNC_SLACK) {
            player.addEffect(CalmEffect.instance(ctx.calmTicks));
        }
    }
}

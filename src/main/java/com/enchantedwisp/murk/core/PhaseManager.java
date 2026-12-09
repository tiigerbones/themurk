package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.phases.GraspedPhase;
import com.enchantedwisp.murk.core.phases.LowPhase;
import com.enchantedwisp.murk.core.phases.RecoveryPhase;
import com.enchantedwisp.murk.core.phases.SafePhase;
import com.enchantedwisp.murk.core.phases.WarningPhase;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumMap;

public final class PhaseManager {
    private static final EnumMap<Phases, PhaseHandler> HANDLERS = new EnumMap<>(Phases.class);

    static {
        HANDLERS.put(Phases.SAFE, new SafePhase());
        HANDLERS.put(Phases.LOW_LIGHT, new LowPhase());
        HANDLERS.put(Phases.WARNING, new WarningPhase());
        HANDLERS.put(Phases.GRASPED, new GraspedPhase());
        HANDLERS.put(Phases.RECOVERY, new RecoveryPhase());
    }

    private PhaseManager() {}

    public static void updatePlayer(ServerPlayer player, ServerLevel level, MurkState state) {
        Phases current = MurkAttachments.getPhase(player);
        Phases next = determineNextPhase(current, state, DreadContext.get(player));

        if (next != current) {
            state = HANDLERS.get(current).onExit(player, state);
            state = HANDLERS.get(next).onEnter(player, state);
            player.setAttached(MurkAttachments.PHASE, next);
            TheMurk.LOGGER.debug("Phase transition for {}: {} -> {} (light={}, validEnv={})",
                    player.getName().getString(), current, next, state.cachedLight(), state.validEnv());
        }

        state = HANDLERS.get(next).tick(player, level, state);
        state = DreadSystem.tick(player, next, state);
        player.setAttached(MurkAttachments.STATE, state);

        // Dread fell below the warning level: a later warning is a fresh one and may show its text again.
        if (state.dread() < ((float) TheMurk.getConfig().dread_warningThreshold)) {
            DreadContext.get(player).rearmWarningText();
        }
    }

    static Phases determineNextPhase(Phases current, MurkState state, DreadContext ctx) {
        boolean safeHere = !state.validEnv() || state.cachedLight() >= TheMurk.getConfig().general_lightThreshold;

        if (safeHere) {
            return switch (current) {
                case GRASPED -> Phases.RECOVERY;
                case RECOVERY -> state.recoveryTicks() > 0 ? Phases.RECOVERY : Phases.SAFE;
                default -> Phases.SAFE;
            };
        }

        // In the dark, Dread drives it: warning at one threshold, grasped at the next.
        boolean warn = state.dread() >= ((float) TheMurk.getConfig().dread_warningThreshold);
        // The warning always lasts at least the minimum time, however fast Dread got there.
        boolean grasp = state.dread() >= ((float) TheMurk.getConfig().dread_graspThreshold)
                && ctx.warningTicks() >= MurkConfig.ticks(TheMurk.getConfig().dread_warningMinDuration);

        return switch (current) {
            case SAFE -> Phases.LOW_LIGHT;
            case LOW_LIGHT -> warn ? Phases.WARNING : Phases.LOW_LIGHT;
            case WARNING -> grasp ? Phases.GRASPED : Phases.WARNING;
            // Back in the dark during RECOVERY: the Murk takes hold again, ramp is kept.
            case GRASPED, RECOVERY -> Phases.GRASPED;
        };
    }
}

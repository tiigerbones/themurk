package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.util.ConfigCache;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * Glitchy warning text while the player lingers in the dark.
 * Frames are derived from {@link MurkState#darkTicks()}, so no extra per-player state is needed.
 * TODO: move the animation client-side behind a single "warning started" packet
 * and translation keys.
 */
public class WarningPhase implements PhaseHandler {
    private static final String MESSAGE = "An evil presence lurks in the dark nearby...";
    private static final int FRAME_INTERVAL = 2;
    private static final int ANIMATION_FRAMES = 28;
    private static final int ANIMATION_TICKS = ANIMATION_FRAMES * FRAME_INTERVAL;
    private static final int GLITCH_TICKS = (int) (ANIMATION_TICKS * 0.4f);
    /** Action-bar text fades after roughly 3 s; resend the steady message before that. */
    private static final int REPEAT_INTERVAL = 40;

    @Override
    public MurkState tick(ServerPlayer player, ServerLevel level, MurkState state) {
        state = state.withDarkTicks(state.darkTicks() + 1);

        if (ConfigCache.isWarningTextEnabled()) {
            int ticksInWarning = state.darkTicks() - ConfigCache.getTicksUntilWarning();
            if (shouldSendFrame(ticksInWarning)) {
                boolean glitch = ticksInWarning < GLITCH_TICKS;
                player.sendSystemMessage(buildMessage(glitch, player.getRandom()), true);
            }
        }
        return state;
    }

    private static boolean shouldSendFrame(int ticksInWarning) {
        if (ticksInWarning < 0) return false;
        if (ticksInWarning < ANIMATION_TICKS) return ticksInWarning % FRAME_INTERVAL == 0;
        return (ticksInWarning - ANIMATION_TICKS) % REPEAT_INTERVAL == 0;
    }

    private static Component buildMessage(boolean glitch, RandomSource random) {
        StringBuilder sb = new StringBuilder();
        for (char c : MESSAGE.toCharArray()) {
            if (c != ' ' && glitch && random.nextFloat() < 0.2f) {
                sb.append("§k").append(c).append("§r");
            } else {
                sb.append(c);
            }
        }
        return Component.literal(sb.toString()).withStyle(style -> style.withColor(0xFF5555));
    }
}

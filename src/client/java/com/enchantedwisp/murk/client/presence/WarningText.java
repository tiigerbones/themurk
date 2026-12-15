package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.phase.Phases;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

// Glitchy action-bar warning, animated on the client from a single WarningPayload.
// Plays the glitch-in animation once (~2.8 s); vanilla then keeps the last frame up for its
// usual ~3 s and fades it, so the warning shows for about 6 s instead of the whole WARNING phase.
public final class WarningText {
    private static final int FRAME_INTERVAL = 2;
    private static final int ANIMATION_TICKS = 56;
    private static final int GLITCH_TICKS = 22;
    private static final int COLOR = 0xFF5555;
    private static final RandomSource RANDOM = RandomSource.create();

    private static String key;
    private static int ticks;
    private static int lastWarningTick = -1;

    private WarningText() {}

    public static void start(int line, int playerTick) {
        MurkClientConfig config = MurkClientSettings.get();
        if (!config.enableWarningText) return;
        if (lastWarningTick >= 0 && playerTick >= lastWarningTick
                && playerTick - lastWarningTick < MurkConfig.ticks(config.warningTextCooldown)) return;
        lastWarningTick = playerTick;
        key = "message.murk.warning." + line;
        ticks = 0;
    }

    public static void grasp(Minecraft client) {
        stop();
        if (MurkClientSettings.get().enableGraspText) {
            client.gui.hud.setOverlayMessage(Component.translatable("message.murk.grasped")
                    .withStyle(style -> style.withColor(COLOR)), false);
        }
    }

    public static void reset() {
        stop();
        lastWarningTick = -1;
    }

    private static void stop() {
        key = null;
    }

    public static void tick(Minecraft client, Phases phase) {
        if (key == null) return;
        // The packet can arrive a tick before the phase sync, so only SAFE or grasped ends it.
        if (!MurkClientSettings.get().enableWarningText || phase == Phases.SAFE || phase.isGrasped()) {
            stop();
            return;
        }

        if (ticks >= ANIMATION_TICKS) {
            // Done: stop re-sending and let the action bar fade on its own.
            stop();
            return;
        }
        if (ticks % FRAME_INTERVAL == 0) {
            boolean glitch = ticks < GLITCH_TICKS;
            client.gui.hud.setOverlayMessage(build(glitch), false);
        }
        ticks++;
    }

    private static Component build(boolean glitch) {
        if (!glitch) {
            return Component.translatable(key).withStyle(style -> style.withColor(COLOR));
        }
        String text = Component.translatable(key).getString();
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c != ' ' && RANDOM.nextFloat() < 0.2f) {
                sb.append("§k").append(c).append("§r");
            } else {
                sb.append(c);
            }
        }
        return Component.literal(sb.toString()).withStyle(style -> style.withColor(COLOR));
    }
}

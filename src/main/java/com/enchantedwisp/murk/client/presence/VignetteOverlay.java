package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Dark screen-edge vignette drawn as concentric bands of fills, so it needs no texture.
 * Registered as a HUD element below the rest of the HUD.
 */
@Environment(EnvType.CLIENT)
public final class VignetteOverlay {
    private static final int BANDS = 16;
    private static final int COLOR_RGB = 0x05000A; // near-black with a hint of purple

    private VignetteOverlay() {}

    public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        MurkClientConfig settings = MurkClientSettings.get();
        if (!settings.vignetteEnabled || settings.vignetteStrength <= 0.0f) return;

        float strength = PresenceEffects.getVignette(deltaTracker.getGameTimeDeltaPartialTick(true)) * settings.vignetteStrength;
        if (strength < 0.01f) return;

        var window = Minecraft.getInstance().getWindow();
        int width = window.getGuiScaledWidth();
        int height = window.getGuiScaledHeight();
        int band = Math.max(1, (Math.min(width, height) / 3) / BANDS);

        for (int i = 0; i < BANDS; i++) {
            int inner = i * band;
            int outer = inner + band;
            if (outer * 2 >= width || outer * 2 >= height) break;

            float falloff = 1.0f - (float) i / BANDS;
            int alpha = (int) (Math.clamp(strength * falloff * falloff, 0.0f, 1.0f) * 255.0f);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | COLOR_RGB;

            graphics.fill(inner, inner, width - inner, outer, color);                 // top
            graphics.fill(inner, height - outer, width - inner, height - inner, color); // bottom
            graphics.fill(inner, outer, outer, height - outer, color);                 // left
            graphics.fill(width - outer, outer, width - inner, height - outer, color); // right
        }
    }
}

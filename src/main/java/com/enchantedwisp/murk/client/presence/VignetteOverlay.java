package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class VignetteOverlay {
    private static final int BANDS = 16;
    private static final int EDGE_RGB = 0x12001C;  // deep purple

    private VignetteOverlay() {}

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        extractVignette(graphics, partialTick);

        int flash = PresenceEffects.getFlashColor(partialTick);
        if (flash != 0) {
            var window = Minecraft.getInstance().getWindow();
            graphics.fill(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), flash);
        }
    }

    private static void extractVignette(GuiGraphics graphics, float partialTick) {
        MurkClientConfig settings = MurkClientSettings.get();
        // Dark edges and veins are separate toggles; the strength slider scales both.
        if ((!settings.vignetteEnabled && !settings.vignetteVeins) || settings.vignetteStrength <= 0.0f) return;

        float strength = PresenceEffects.getVignette(partialTick) * settings.vignetteStrength;
        if (strength < 0.01f) return;

        var window = Minecraft.getInstance().getWindow();
        int width = window.getGuiScaledWidth();
        int height = window.getGuiScaledHeight();

        if (settings.vignetteEnabled) {
            extractEdges(graphics, width, height, strength);
        }
        if (settings.vignetteVeins) {
            extractVeinTextures(graphics, width, height, strength, partialTick);
        }
    }

    private static void extractEdges(GuiGraphics graphics, int width, int height, float strength) {
        int band = Math.max(1, (Math.min(width, height) / 3) / BANDS);

        for (int i = 0; i < BANDS; i++) {
            int inner = i * band;
            int outer = inner + band;
            if (outer * 2 >= width || outer * 2 >= height) break;

            float falloff = 1.0f - (float) i / BANDS;
            int alpha = (int) (Math.clamp(strength * falloff * falloff, 0.0f, 1.0f) * 255.0f);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | EDGE_RGB;

            graphics.fill(inner, inner, width - inner, outer, color);                 // top
            graphics.fill(inner, height - outer, width - inner, height - inner, color); // bottom
            graphics.fill(inner, outer, outer, height - outer, color);                 // left
            graphics.fill(width - outer, outer, width - inner, height - outer, color); // right
        }
    }

    // Vein art: dread_veins_1..4, each stage a fuller version of the one before. The current stage is
    // drawn fully and the next one fades in on top, stretched over the whole screen.
    private static void extractVeinTextures(GuiGraphics graphics, int width, int height, float strength, float partialTick) {
        float reach = (float) Math.pow(Math.clamp((strength - 0.02f) / 0.6f, 0.0f, 1.0f), 0.7);
        if (reach <= 0.0f) return;

        float alpha = Math.clamp(0.45f + strength * 1.1f, 0.0f, 1.0f);
        float stageProgress = reach * MurkTextures.VEIN_STAGES;
        int stage = (int) stageProgress;
        float blend = stageProgress - stage;

        float time = PresenceEffects.getTicks() + partialTick;
        if (stage >= 1) {
            blitStage(graphics, stage, width, height, alpha, time);
        }
        if (stage < MurkTextures.VEIN_STAGES && blend > 0.0f) {
            blitStage(graphics, stage + 1, width, height, alpha * blend, time);
        }
    }

    // Draws one vein stage stretched over the screen, cycling through its animation frames if it has any.
    private static void blitStage(GuiGraphics graphics, int stage, int width, int height, float alpha, float time) {
        if (alpha <= 0.0f) return;
        Identifier texture = MurkTextures.veinTexture(stage);
        MurkTextures.Animation anim = MurkTextures.veinAnimation(stage);

        if (anim.frames() <= 1) {
            blitFrame(graphics, texture, anim, 0, width, height, alpha);
            return;
        }

        float framePos = time / anim.frametime();
        int frame = Mth.floor(framePos) % anim.frames();
        if (anim.interpolate()) {
            float blend = framePos - Mth.floor(framePos);
            int next = (frame + 1) % anim.frames();
            blitFrame(graphics, texture, anim, frame, width, height, alpha * (1.0f - blend));
            blitFrame(graphics, texture, anim, next, width, height, alpha * blend);
        } else {
            blitFrame(graphics, texture, anim, frame, width, height, alpha);
        }
    }

    private static void blitFrame(GuiGraphics graphics, Identifier texture, MurkTextures.Animation anim,
                                  int frame, int width, int height, float alpha) {
        if (alpha <= 0.004f) return;
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0,
                0.0f, (float) (frame * anim.frameHeight()),
                width, height,
                anim.textureWidth(), anim.frameHeight(),
                anim.textureWidth(), anim.textureHeight(),
                ARGB.white(alpha));
    }
}

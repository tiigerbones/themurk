package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public final class VignetteOverlay {
    private static final int BANDS = 16;
    private static final int EDGE_RGB = 0x12001C;  // deep purple

    private VignetteOverlay() {}

    public static void render(GuiGraphics graphics, float partialTick) {
        if (Minecraft.getInstance().player == null) return;
        // Like vanilla's own vignette: no depth writes, or the full-screen layers hide the hotbar
        // (it is drawn further back, at z -90).
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        extractVignette(graphics, partialTick);

        int flash = PresenceEffects.getFlashColor(partialTick);
        if (flash != 0) {
            var window = Minecraft.getInstance().getWindow();
            graphics.fill(RenderType.guiOverlay(), 0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), flash);
        }
        graphics.flush();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private static void extractVignette(GuiGraphics graphics, float partialTick) {
        MurkClientConfig settings = MurkClientSettings.get();
        if ((!settings.vignetteEnabled && !settings.vignetteVeins) || settings.vignetteStrength <= 0.0f) return;

        float strength = PresenceEffects.getVignette(partialTick) * settings.vignetteStrength;
        if (strength < 0.01f) return;

        var window = Minecraft.getInstance().getWindow();
        int width = window.getGuiScaledWidth();
        int height = window.getGuiScaledHeight();

        // Edges and veins are separate toggles: either can show without the other.
        if (settings.vignetteEnabled) {
            extractEdges(graphics, width, height, strength);
        }
        if (settings.vignetteVeins) {
            // The 1.20.1 hotbar texture is see-through, so leave the veins out of its area
            // (drawn as three scissored strips around it).
            int barLeft = width / 2 - 91;
            int barRight = width / 2 + 91;
            int barTop = height - 22;
            drawVeinsIn(graphics, 0, 0, width, barTop, width, height, strength, partialTick);
            drawVeinsIn(graphics, 0, barTop, barLeft, height, width, height, strength, partialTick);
            drawVeinsIn(graphics, barRight, barTop, width, height, width, height, strength, partialTick);
        }
    }

    private static void extractEdges(GuiGraphics graphics, int width, int height, float strength) {
        int band = Math.max(1, (Math.min(width, height) / 3) / BANDS);

        for (int i = 0; i < BANDS; i++) {
            int inner = i * band;
            int outer = inner + band;
            if (outer * 2 >= width || outer * 2 >= height) break;

            float falloff = 1.0f - (float) i / BANDS;
            int alpha = (int) (Mth.clamp(strength * falloff * falloff, 0.0f, 1.0f) * 255.0f);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | EDGE_RGB;

            graphics.fill(RenderType.guiOverlay(), inner, inner, width - inner, outer, color);                 // top
            graphics.fill(RenderType.guiOverlay(), inner, height - outer, width - inner, height - inner, color); // bottom
            graphics.fill(RenderType.guiOverlay(), inner, outer, outer, height - outer, color);                 // left
            graphics.fill(RenderType.guiOverlay(), width - outer, outer, width - inner, height - outer, color); // right
        }
    }

    private static void drawVeinsIn(GuiGraphics graphics, int x0, int y0, int x1, int y1,
                                    int width, int height, float strength, float partialTick) {
        if (x1 <= x0 || y1 <= y0) return;
        graphics.enableScissor(x0, y0, x1, y1);
        extractVeinTextures(graphics, width, height, strength, partialTick);
        graphics.disableScissor();
    }

    // Vein art: dread_veins_1..4, each stage a fuller version of the one before. The current stage is
    // drawn fully and the next one fades in on top, stretched over the whole screen.
    private static void extractVeinTextures(GuiGraphics graphics, int width, int height, float strength, float partialTick) {
        float reach = (float) Math.pow(Mth.clamp((strength - 0.02f) / 0.6f, 0.0f, 1.0f), 0.7);
        if (reach <= 0.0f) return;

        float alpha = Mth.clamp(0.45f + strength * 1.1f, 0.0f, 1.0f);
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
        ResourceLocation texture = MurkTextures.veinTexture(stage);
        MurkTextures.Animation anim = MurkTextures.veinAnimation(stage);

        if (anim.frames() <= 1) {
            blitFrame(graphics, texture, anim, 0, width, height, alpha);
            return;
        }

        int frame = anim.frameAt(time);
        if (anim.interpolate()) {
            float blend = anim.blendAt(time);
            blitFrame(graphics, texture, anim, frame, width, height, alpha * (1.0f - blend));
            blitFrame(graphics, texture, anim, anim.nextFrameAt(time), width, height, alpha * blend);
        } else {
            blitFrame(graphics, texture, anim, frame, width, height, alpha);
        }
    }

    private static void blitFrame(GuiGraphics graphics, ResourceLocation texture, MurkTextures.Animation anim,
                                  int frame, int width, int height, float alpha) {
        if (alpha <= 0.004f) return;
        blitTinted(graphics, texture, 0, 0, width, height,
                0.0f, (float) (frame * anim.frameHeight()),
                anim.textureWidth(), anim.frameHeight(),
                anim.textureWidth(), anim.textureHeight(),
                alpha);
    }

    // blit with an alpha fade (1.20.1 GuiGraphics has no color argument on blit).
    static void blitTinted(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height,
                           float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
        graphics.blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight);
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }
}

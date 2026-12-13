package com.enchantedwisp.murk.client.presence;

//? if >=1.21 {
import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.minecraft.client.Minecraft;
//? if <26.4 {
/*import net.minecraft.client.DeltaTracker;
*///?}
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class VignetteOverlay {
    private static final int BANDS = 16;
    private static final int EDGE_RGB = 0x12001C;  // deep purple

    private VignetteOverlay() {}

    //? if >=26.4 {
    public static void extract(GuiGraphicsExtractor graphics) {
        float partialTick = graphics.deltaTracker().getGameTimeDeltaPartialTick(true);
    //?} else {
    /*public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
    *///?}
        extractVignette(graphics, partialTick);

        int flash = PresenceEffects.getFlashColor(partialTick);
        if (flash != 0) {
            var window = Minecraft.getInstance().getWindow();
            graphics.fill(0, 0, window.getGuiScaledWidth(), window.getGuiScaledHeight(), flash);
        }
    }

    private static void extractVignette(GuiGraphicsExtractor graphics, float partialTick) {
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

    private static void extractEdges(GuiGraphicsExtractor graphics, int width, int height, float strength) {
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
    private static void extractVeinTextures(GuiGraphicsExtractor graphics, int width, int height, float strength, float partialTick) {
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
    private static void blitStage(GuiGraphicsExtractor graphics, int stage, int width, int height, float alpha, float time) {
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

    private static void blitFrame(GuiGraphicsExtractor graphics, Identifier texture, MurkTextures.Animation anim,
                                  int frame, int width, int height, float alpha) {
        if (alpha <= 0.004f) return;
        graphics.blit(GuiPipeline.TEXTURED, texture, 0, 0,
                0.0f, (float) (frame * anim.frameHeight()),
                width, height,
                anim.textureWidth(), anim.frameHeight(),
                anim.textureWidth(), anim.textureHeight(),
                ARGB.white(alpha));
    }
}
//?} else {
/*import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class VignetteOverlay {
    private static final int BANDS = 16;
    private static final int EDGE_RGB = 0x12001C;  // deep purple

    private VignetteOverlay() {}

    public static void render(GuiGraphicsExtractor graphics, float partialTick) {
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

    private static void extractVignette(GuiGraphicsExtractor graphics, float partialTick) {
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

    private static void extractEdges(GuiGraphicsExtractor graphics, int width, int height, float strength) {
        int band = Math.max(1, (Math.min(width, height) / 3) / BANDS);

        for (int i = 0; i < BANDS; i++) {
            int inner = i * band;
            int outer = inner + band;
            if (outer * 2 >= width || outer * 2 >= height) break;

            float falloff = 1.0f - (float) i / BANDS;
            int alpha = (int) (Math.clamp(strength * falloff * falloff, 0.0f, 1.0f) * 255.0f);
            if (alpha <= 0) continue;
            int color = (alpha << 24) | EDGE_RGB;

            graphics.fill(RenderType.guiOverlay(), inner, inner, width - inner, outer, color);                 // top
            graphics.fill(RenderType.guiOverlay(), inner, height - outer, width - inner, height - inner, color); // bottom
            graphics.fill(RenderType.guiOverlay(), inner, outer, outer, height - outer, color);                 // left
            graphics.fill(RenderType.guiOverlay(), width - outer, outer, width - inner, height - outer, color); // right
        }
    }

    private static void drawVeinsIn(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                    int width, int height, float strength, float partialTick) {
        if (x1 <= x0 || y1 <= y0) return;
        graphics.enableScissor(x0, y0, x1, y1);
        extractVeinTextures(graphics, width, height, strength, partialTick);
        graphics.disableScissor();
    }

    // Vein art: dread_veins_1..4, each stage a fuller version of the one before. The current stage is
    // drawn fully and the next one fades in on top, stretched over the whole screen.
    private static void extractVeinTextures(GuiGraphicsExtractor graphics, int width, int height, float strength, float partialTick) {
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
    private static void blitStage(GuiGraphicsExtractor graphics, int stage, int width, int height, float alpha, float time) {
        if (alpha <= 0.0f) return;
        Identifier texture = MurkTextures.veinTexture(stage);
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

    private static void blitFrame(GuiGraphicsExtractor graphics, Identifier texture, MurkTextures.Animation anim,
                                  int frame, int width, int height, float alpha) {
        if (alpha <= 0.004f) return;
        blitTinted(graphics, texture, 0, 0, width, height,
                0.0f, (float) (frame * anim.frameHeight()),
                anim.textureWidth(), anim.frameHeight(),
                anim.textureWidth(), anim.textureHeight(),
                alpha);
    }

    // blit with an alpha fade (1.20.1 GuiGraphicsExtractor has no color argument on blit).
    static void blitTinted(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height,
                           float u, float v, int uWidth, int vHeight, int textureWidth, int textureHeight, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0f, 1.0f, 1.0f, alpha);
        graphics.blit(texture, x, y, width, height, u, v, uWidth, vHeight, textureWidth, textureHeight);
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }
}
*///?}

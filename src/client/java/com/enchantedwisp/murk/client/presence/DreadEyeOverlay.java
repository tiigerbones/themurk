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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * Optional Dread indicator: an eye on the HUD that opens as Dread rises.
 * Hidden at 0, fully open and twitching near 100.
 * Its spot comes from the client config (dreadEyeX/Y, set in the Eye Placement editor);
 * the default sits between the health and hunger bars.
 * Drawn from the sprites murk:hud/dread_eye_0..6.
 */
public final class DreadEyeOverlay {
    // True while the placement editor is open, so the live eye does not draw twice.
    private static boolean editing;

    private DreadEyeOverlay() {}

    public static void setEditing(boolean value) {
        editing = value;
    }

    // Left edge of the eye for a center offset from the middle of the screen, kept on screen.
    public static int eyeLeft(int screenWidth, int offsetX) {
        int size = MurkTextures.EYE_SIZE;
        return Math.clamp(screenWidth / 2 + offsetX - size / 2, 0, Math.max(0, screenWidth - size));
    }

    // Top edge of the eye for a center offset from the bottom of the screen, kept on screen.
    public static int eyeTop(int screenHeight, int offsetY) {
        int size = MurkTextures.EYE_SIZE;
        return Math.clamp(screenHeight + offsetY - size / 2, 0, Math.max(0, screenHeight - size));
    }

    //? if >=26.4 {
    public static void extract(GuiGraphicsExtractor graphics) {
    //?} else {
    /*public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    *///?}
        MurkClientConfig config = MurkClientSettings.get();
        if (!config.dreadEyeEnabled || editing) return;

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || player.isSpectator()) return;

        //? if >=26.4 {
        float partialTick = graphics.deltaTracker().getGameTimeDeltaPartialTick(true);
        //?} else {
        /*float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        *///?}
        float open = PresenceEffects.getEyeOpenness(partialTick);
        float fade = Math.clamp(open * 20.0f, 0.0f, 1.0f);
        if (fade <= 0.0f) return;

        var window = client.getWindow();
        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft(window.getGuiScaledWidth(), config.dreadEyeX);
        int y = eyeTop(window.getGuiScaledHeight(), config.dreadEyeY);

        float time = PresenceEffects.getTicks() + partialTick;
        int twitchX = 0;
        int twitchY = 0;
        if (open > 0.85f) {
            // Darting glances near full Dread.
            int phase = (int) (time / 7.0f);
            twitchX = Mth.floor(Mth.sin(phase * 12.9898f) * 1.5f);
            twitchY = (phase % 5 == 0) ? 1 : 0;
        }

        int frame = Math.min(MurkTextures.EYE_FRAMES - 1, (int) (open * MurkTextures.EYE_FRAMES));
        graphics.blitSprite(GuiPipeline.TEXTURED, MurkTextures.eyeSprite(frame),
                x + twitchX, y + twitchY, size, size, ARGB.white(fade));
    }
}
//?} else {
/*import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.config.MurkClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class DreadEyeOverlay {
    // True while the placement editor is open, so the live eye does not draw twice.
    private static boolean editing;

    private DreadEyeOverlay() {}

    public static void setEditing(boolean value) {
        editing = value;
    }

    // Left edge of the eye for a center offset from the middle of the screen, kept on screen.
    public static int eyeLeft(int screenWidth, int offsetX) {
        int size = MurkTextures.EYE_SIZE;
        return Math.clamp(screenWidth / 2 + offsetX - size / 2, 0, Math.max(0, screenWidth - size));
    }

    // Top edge of the eye for a center offset from the bottom of the screen, kept on screen.
    public static int eyeTop(int screenHeight, int offsetY) {
        int size = MurkTextures.EYE_SIZE;
        return Math.clamp(screenHeight + offsetY - size / 2, 0, Math.max(0, screenHeight - size));
    }

    public static void render(GuiGraphicsExtractor graphics, float partialTick) {
        MurkClientConfig config = MurkClientSettings.get();
        if (!config.dreadEyeEnabled || editing) return;

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || player.isSpectator()) return;

        float open = PresenceEffects.getEyeOpenness(partialTick);
        float fade = Math.clamp(open * 20.0f, 0.0f, 1.0f);
        if (fade <= 0.0f) return;

        var window = client.getWindow();
        int size = MurkTextures.EYE_SIZE;
        int x = eyeLeft(window.getGuiScaledWidth(), config.dreadEyeX);
        int y = eyeTop(window.getGuiScaledHeight(), config.dreadEyeY);

        float time = PresenceEffects.getTicks() + partialTick;
        int twitchX = 0;
        int twitchY = 0;
        if (open > 0.85f) {
            // Darting glances near full Dread.
            int phase = (int) (time / 7.0f);
            twitchX = Mth.floor(Mth.sin(phase * 12.9898f) * 1.5f);
            twitchY = (phase % 5 == 0) ? 1 : 0;
        }

        int frame = Math.min(MurkTextures.EYE_FRAMES - 1, (int) (open * MurkTextures.EYE_FRAMES));
        drawEye(graphics, frame, x + twitchX, y + twitchY, fade, time);
    }

    // One eye frame at its current animation step, scaled to EYE_SIZE.
    public static void drawEye(GuiGraphicsExtractor graphics, int frame, int x, int y, float alpha, float time) {
        MurkTextures.Animation anim = MurkTextures.eyeAnimation(frame);
        int size = MurkTextures.EYE_SIZE;
        VignetteOverlay.blitTinted(graphics, MurkTextures.eyeTexture(frame), x, y, size, size,
                0.0f, (float) (anim.frameAt(time) * anim.frameHeight()),
                anim.textureWidth(), anim.frameHeight(),
                anim.textureWidth(), anim.textureHeight(),
                alpha);
    }
}
*///?}

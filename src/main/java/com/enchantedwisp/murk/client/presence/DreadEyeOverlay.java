package com.enchantedwisp.murk.client.presence;

import com.enchantedwisp.murk.client.MurkClientSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Optional Dread indicator: an eye left of the hotbar that opens as Dread rises.
 * Hidden at 0, fully open and twitching near 100.
 * Drawn from the sprites murk:hud/dread_eye_0..7.
 */
@Environment(EnvType.CLIENT)
public final class DreadEyeOverlay {
    private static final int GAP = 4;
    private static final int OFFHAND_SLOT_WIDTH = 29;

    private DreadEyeOverlay() {}

    public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!MurkClientSettings.get().dreadEyeEnabled) return;

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || player.isSpectator()) return;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
        float open = PresenceEffects.getEyeOpenness(partialTick);
        float fade = Math.clamp(open * 20.0f, 0.0f, 1.0f);
        if (fade <= 0.0f) return;

        var window = client.getWindow();
        int size = MurkTextures.EYE_SIZE;
        // Left of the hotbar, and left of the offhand slot when it sits on that side.
        int right = window.getGuiScaledWidth() / 2 - 91 - GAP;
        if (player.getMainArm() == HumanoidArm.RIGHT && !player.getOffhandItem().isEmpty()) {
            right -= OFFHAND_SLOT_WIDTH;
        }
        int x = right - size;
        int y = window.getGuiScaledHeight() - 11 - size / 2;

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
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, MurkTextures.eyeSprite(frame),
                x + twitchX, y + twitchY, size, size, ARGB.white(fade));
    }
}

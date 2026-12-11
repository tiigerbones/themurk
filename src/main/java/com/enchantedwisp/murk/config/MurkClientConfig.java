package com.enchantedwisp.murk.config;

import net.minecraft.util.Mth;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "murk-client")
public class MurkClientConfig implements ConfigData {
    @Comment("Shake the camera when Murk's Grasp takes hold, and in pulses while it holds on. Default: true")
    public boolean screenShakeEnabled = true;

    @Comment("Strength of the camera shake (0.0-2.0). Default: 1.0")
    public float screenShakeStrength = 1.0f;

    @Comment("Volume of the Murk's whispers while grasped (0.0-1.0). Default: 1.0")
    public float whisperVolume = 1.0f;

    @Comment("Darken the screen edges as Dread rises and while the Murk is near. Default: true")
    public boolean vignetteEnabled = true;

    @Comment("Strength of the darkened screen edges (0.0-1.0). Default: 1.0")
    public float vignetteStrength = 1.0f;

    @Comment("Draw thin purple veins creeping in from the screen edges as Dread rises. Default: true")
    public boolean vignetteVeins = true;

    @Comment("Show a small eye on the HUD that opens as Dread rises. Off = Dread is only shown through the vignette, sounds and shakes. Default: false")
    public boolean dreadEyeEnabled = true;

    @Comment("Horizontal position of the Dread eye's center, in GUI pixels from the middle of the screen (negative = left). Set it with the Eye Placement editor. Default: 0")
    public int dreadEyeX = 0;

    @Comment("Vertical position of the Dread eye's center, in GUI pixels from the bottom of the screen (negative = up). Default: -35, between the health and hunger bars")
    public int dreadEyeY = -35;

    @Comment("Play directional sounds of something moving nearby as Dread rises. Default: true")
    public boolean presenceSoundsEnabled = true;

    @Comment("How often presence footsteps start, relative to the original pacing (0.1-2.0). Lower = longer quiet stretches between walks. Default: 0.6")
    public float presenceStepFrequency = 0.6f;

    @Comment("Chance (0.0-1.0) that a presence walk is something darting around quickly instead of walking. Default: 0.12")
    public float presenceFastStepChance = 0.12f;

    @Comment("Flash the screen dark when the Murk takes hold and red when a swipe lands. Default: true")
    public boolean screenFlashEnabled = true;

    @Override
    public void validatePostLoad() {
        sanitize();
    }

    public void sanitize() {
        MurkClientConfig defaults = new MurkClientConfig();
        screenShakeStrength = clampOrDefault(screenShakeStrength, 0.0f, 2.0f, defaults.screenShakeStrength);
        whisperVolume = clampOrDefault(whisperVolume, 0.0f, 1.0f, defaults.whisperVolume);
        vignetteStrength = clampOrDefault(vignetteStrength, 0.0f, 1.0f, defaults.vignetteStrength);
        presenceStepFrequency = clampOrDefault(presenceStepFrequency, 0.1f, 2.0f, defaults.presenceStepFrequency);
        presenceFastStepChance = clampOrDefault(presenceFastStepChance, 0.0f, 1.0f, defaults.presenceFastStepChance);
        dreadEyeX = Mth.clamp(dreadEyeX, -4000, 4000);
        dreadEyeY = Mth.clamp(dreadEyeY, -4000, 0);
    }

    private static float clampOrDefault(float value, float min, float max, float fallback) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return fallback;
        return Mth.clamp(value, min, max);
    }
}

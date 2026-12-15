package com.enchantedwisp.murk.config;

import net.minecraft.util.Mth; // used instead of Math.clamp on 1.20.1 (Java 17)

public class MurkClientConfig {
    @Comment("Whether to show the warning message in the action bar when Dread nears the Grasp. Default: true")
    public boolean enableWarningText = true;

    @Comment("Whether to show the \"gripped by Murk's Grasp\" message in the action bar when the Grasp takes hold. Default: true")
    public boolean enableGraspText = true;

    @Comment("Seconds before the warning text can show again. It also only shows again after Dread has dropped below the warning threshold, so putting a light away at high Dread doesn't repeat it (0-600). Default: 60.0")
    public double warningTextCooldown = 60.0;

    @Comment("Show the Murk's Grasp effect icon in the top-right of the HUD while grasped. The effect still applies when hidden. Default: false")
    public boolean showGraspIcon = false;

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

    @Comment("Fade in a vein overlay around the screen edges as Dread rises. Default: true")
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

    @Comment("How often distant whispers play in the dark (0.0-2.0). 0 = never. Higher = shorter gaps between them. Default: 0.45")
    public float distantWhisperFrequency = 0.45f;

    @Comment("Dread level (0-100) at which distant whispers start. Default: 25")
    public int distantWhisperStartDread = 25;

    @Comment("Flash the screen dark when the Murk takes hold and red when a swipe lands. Default: true")
    public boolean screenFlashEnabled = true;

    @Comment("Turn the health bar into Dread hearts while Murk's Grasp holds on. Default: true")
    public boolean dreadHeartsEnabled = true;

    public void sanitize() {
        MurkClientConfig defaults = new MurkClientConfig();
        warningTextCooldown = Double.isFinite(warningTextCooldown)
                ? Math.clamp(warningTextCooldown, 0.0, 600.0) : defaults.warningTextCooldown;
        screenShakeStrength = clampOrDefault(screenShakeStrength, 0.0f, 2.0f, defaults.screenShakeStrength);
        whisperVolume = clampOrDefault(whisperVolume, 0.0f, 1.0f, defaults.whisperVolume);
        vignetteStrength = clampOrDefault(vignetteStrength, 0.0f, 1.0f, defaults.vignetteStrength);
        presenceStepFrequency = clampOrDefault(presenceStepFrequency, 0.1f, 2.0f, defaults.presenceStepFrequency);
        presenceFastStepChance = clampOrDefault(presenceFastStepChance, 0.0f, 1.0f, defaults.presenceFastStepChance);
        distantWhisperFrequency = clampOrDefault(distantWhisperFrequency, 0.0f, 2.0f, defaults.distantWhisperFrequency);
        distantWhisperStartDread = Math.clamp(distantWhisperStartDread, 0, 100);
        dreadEyeX = Math.clamp(dreadEyeX, -4000, 4000);
        dreadEyeY = Math.clamp(dreadEyeY, -4000, 0);
    }

    private static float clampOrDefault(float value, float min, float max, float fallback) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return fallback;
        return Math.clamp(value, min, max);
    }
}

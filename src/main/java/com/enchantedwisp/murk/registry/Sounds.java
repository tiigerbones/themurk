package com.enchantedwisp.murk.registry;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class Sounds {
    public static final SoundEvent MURK_WHISPERS = register("murk_whispers");
    public static final SoundEvent MURK_VANISH = register("murk_vanish");
    public static final SoundEvent DISTANT_WHISPERS = register("distant_whispers");

    public static final SoundEvent PRESENCE_STEP = register("presence_step");
    public static final SoundEvent PRESENCE_CLOTH = register("presence_cloth");
    public static final SoundEvent PRESENCE_WET = register("presence_wet");
    public static final SoundEvent PRESENCE_GROWL = register("presence_growl");
    public static final SoundEvent APPROACH = register("approach");
    public static final SoundEvent SWIPE = register("swipe");
    public static final SoundEvent TORCH_KNOCK = register("torch_knock");

    private static SoundEvent register(String id) {
        ResourceLocation identifier = new ResourceLocation(TheMurk.MOD_ID, id);
        SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(identifier);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, soundEvent);
    }

    public static void init() {
        TheMurk.LOGGER.info("Registering sounds for The Murk");
    }
}

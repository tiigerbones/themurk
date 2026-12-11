package com.enchantedwisp.murk.registry;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class Entities {
    private static final ResourceLocation MURK_STALKER_ID = new ResourceLocation(TheMurk.MOD_ID, "murk_stalker");

    // Never saved with the world: it only exists while it is hunting someone.
    public static final EntityType<MurkStalker> MURK_STALKER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            MURK_STALKER_ID,
            EntityType.Builder.<MurkStalker>of(MurkStalker::new, MobCategory.MISC)
                    .sized(0.8f, 3.0f)
                    .noSave()
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build(MURK_STALKER_ID.toString())
    );

    private Entities() {}

    public static void init() {}
}

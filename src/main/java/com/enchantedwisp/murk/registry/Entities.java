package com.enchantedwisp.murk.registry;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class Entities {
    private static final ResourceKey<EntityType<?>> MURK_STALKER_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "murk_stalker"));

    // Never saved with the world: it only exists while it is hunting someone.
    public static final EntityType<MurkStalker> MURK_STALKER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            MURK_STALKER_KEY,
            EntityType.Builder.of(MurkStalker::new, MobCategory.MISC)
                    .sized(0.8f, 3.0f)
                    .noSave()
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build(MURK_STALKER_KEY)
    );

    private Entities() {}

    public static void init() {}
}
//?} else {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class Entities {
    private static final Identifier MURK_STALKER_ID = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "murk_stalker");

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
*///?}

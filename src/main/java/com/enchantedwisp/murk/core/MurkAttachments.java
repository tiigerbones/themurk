package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.phase.Phases;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

//? if fabric {
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
//?} else if forge {
/*import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
*///?} else {
/*import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;
*///?}

// Saved per-player data. The client is kept up to date through SyncPayload, not through
// attachment syncing, so this works the same on every loader and version.
public final class MurkAttachments {
    //? if fabric {
    //? if >=1.21 {
    private static final AttachmentType<Phases> PHASE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "phase"),
            builder -> builder.initializer(() -> Phases.SAFE).persistent(Phases.CODEC));
    private static final AttachmentType<MurkState> STATE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "state"),
            builder -> builder.initializer(() -> MurkState.DEFAULT).persistent(MurkState.CODEC));
    //?} else {
    /*private static final AttachmentType<Phases> PHASE = AttachmentRegistry.<Phases>builder()
            .initializer(() -> Phases.SAFE)
            .persistent(Phases.CODEC)
            .buildAndRegister(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "phase"));
    private static final AttachmentType<MurkState> STATE = AttachmentRegistry.<MurkState>builder()
            .initializer(() -> MurkState.DEFAULT)
            .persistent(MurkState.CODEC)
            .buildAndRegister(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "state"));
    *///?}
    //?} else if forge {
    /*// Forge 1.20.1 keeps it in the player's persistent NBT (saved with the player, not copied on death,
    // like the attachments on the other loaders). Decoded values are cached per player object.
    private static final String TAG = TheMurk.MOD_ID;
    private static final Map<Player, Phases> PHASES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Player, MurkState> STATES = Collections.synchronizedMap(new WeakHashMap<>());
    *///?} else {
    /*private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, TheMurk.MOD_ID);
    private static final Supplier<AttachmentType<Phases>> PHASE = TYPES.register("phase",
            () -> AttachmentType.builder(() -> Phases.SAFE).serialize(Phases.CODEC.fieldOf("phase")).build());
    private static final Supplier<AttachmentType<MurkState>> STATE = TYPES.register("state",
            () -> AttachmentType.builder(() -> MurkState.DEFAULT).serialize(MurkState.CODEC.fieldOf("state")).build());
    *///?}

    private MurkAttachments() {}

    //? if fabric || forge {
    public static void init() {}
    //?} else {
    /*public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
    *///?}

    public static Phases getPhase(Player player) {
        //? if fabric {
        return player.getAttachedOrElse(PHASE, Phases.SAFE);
        //?} else if forge {
        /*return PHASES.computeIfAbsent(player, p -> read(p, "phase", Phases.CODEC, Phases.SAFE));
        *///?} else {
        /*return player.getData(PHASE);
        *///?}
    }

    public static void setPhase(Player player, Phases phase) {
        //? if fabric {
        player.setAttached(PHASE, phase);
        //?} else if forge {
        /*PHASES.put(player, phase);
        write(player, "phase", Phases.CODEC, phase);
        *///?} else {
        /*player.setData(PHASE, phase);
        *///?}
    }

    public static MurkState getState(Player player) {
        //? if fabric {
        return player.getAttachedOrElse(STATE, MurkState.DEFAULT);
        //?} else if forge {
        /*return STATES.computeIfAbsent(player, p -> read(p, "state", MurkState.CODEC, MurkState.DEFAULT));
        *///?} else {
        /*return player.getData(STATE);
        *///?}
    }

    public static void setState(Player player, MurkState state) {
        //? if fabric {
        player.setAttached(STATE, state);
        //?} else if forge {
        /*STATES.put(player, state);
        write(player, "state", MurkState.CODEC, state);
        *///?} else {
        /*player.setData(STATE, state);
        *///?}
    }

    //? if forge {
    /*private static <T> T read(Player player, String key, Codec<T> codec, T fallback) {
        CompoundTag data = player.getPersistentData().getCompound(TAG);
        if (!data.contains(key)) {
            return fallback;
        }
        return codec.parse(NbtOps.INSTANCE, data.get(key)).result().orElse(fallback);
    }

    private static <T> void write(Player player, String key, Codec<T> codec, T value) {
        CompoundTag root = player.getPersistentData();
        CompoundTag data = root.getCompound(TAG);
        codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(tag -> data.put(key, tag));
        root.put(TAG, data);
    }
    *///?}
}

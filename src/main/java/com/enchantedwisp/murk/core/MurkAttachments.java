package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// Server-side per-player data. The client gets phase and Dread through SyncPayload (1.20.1 attachments don't sync).
public final class MurkAttachments {
    public static final AttachmentType<Phases> PHASE = AttachmentRegistry.<Phases>builder()
            .initializer(() -> Phases.SAFE)
            .persistent(Phases.CODEC)
            .buildAndRegister(new ResourceLocation(TheMurk.MOD_ID, "phase"));
    public static final AttachmentType<Integer> DREAD = AttachmentRegistry.<Integer>builder()
            .initializer(() -> 0)
            .persistent(Codec.INT)
            .buildAndRegister(new ResourceLocation(TheMurk.MOD_ID, "dread"));
    public static final AttachmentType<MurkState> STATE = AttachmentRegistry.<MurkState>builder()
            .initializer(() -> MurkState.DEFAULT)
            .persistent(MurkState.CODEC)
            .buildAndRegister(new ResourceLocation(TheMurk.MOD_ID, "state"));

    private MurkAttachments() {}

    public static void init() {}

    public static Phases getPhase(Player player) {
        return player.getAttachedOrElse(PHASE, Phases.SAFE);
    }

    public static int getDread(Player player) {
        return player.getAttachedOrElse(DREAD, 0);
    }

    public static MurkState getState(Player player) {
        return player.getAttachedOrElse(STATE, MurkState.DEFAULT);
    }
}

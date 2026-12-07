package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public final class MurkAttachments {
    public static final AttachmentType<Phases> PHASE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "phase"),
            builder -> builder
                    .initializer(() -> Phases.SAFE)
                    .persistent(Phases.CODEC)
                    .syncWith(Phases.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
    );
    public static final AttachmentType<Integer> DREAD = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "dread"),
            builder -> builder
                    .initializer(() -> 0)
                    .persistent(Codec.INT)
                    .syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
    );
    public static final AttachmentType<MurkState> STATE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "state"),
            builder -> builder
                    .initializer(() -> MurkState.DEFAULT)
                    .persistent(MurkState.CODEC)
    );

    private MurkAttachments() {}

    /** Forces class loading so the attachments register during mod init. */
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

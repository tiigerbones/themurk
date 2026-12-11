package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.core.DreadContext;
import com.enchantedwisp.murk.core.MurkAttachments;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class MurkNetworking {
    private MurkNetworking() {}

    // Sends phase, Dread and penalties when they differ from what this player's client last got.
    public static void sync(ServerPlayer player, DreadContext ctx) {
        SyncPayload payload = new SyncPayload(
                MurkAttachments.getPhase(player).ordinal(),
                MurkAttachments.getDread(player),
                ctx.minePenalty(),
                ctx.jumpPenalty());
        if (!payload.equals(ctx.lastSync())) {
            ctx.setLastSync(payload);
            ServerPlayNetworking.send(player, payload);
        }
    }
}

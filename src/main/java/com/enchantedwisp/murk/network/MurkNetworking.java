package com.enchantedwisp.murk.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class MurkNetworking {
    private MurkNetworking() {}

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(WarningPayload.TYPE, WarningPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SwipePayload.TYPE, SwipePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CaveStepsPayload.TYPE, CaveStepsPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AttackTellPayload.TYPE, AttackTellPayload.CODEC);
    }
}

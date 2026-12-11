package com.enchantedwisp.murk.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class MurkNetworking {
    private MurkNetworking() {}

    public static void registerPayloads() {
        PayloadTypeRegistry.playS2C().register(WarningPayload.TYPE, WarningPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SwipePayload.TYPE, SwipePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CaveStepsPayload.TYPE, CaveStepsPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(AttackTellPayload.TYPE, AttackTellPayload.CODEC);
    }
}

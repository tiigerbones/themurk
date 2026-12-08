package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record AttackTellPayload() implements CustomPacketPayload {
    public static final AttackTellPayload INSTANCE = new AttackTellPayload();

    public static final CustomPacketPayload.Type<AttackTellPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "attack_tell"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AttackTellPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SwipePayload(float yaw, float strength) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SwipePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "swipe"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SwipePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SwipePayload::yaw,
            ByteBufCodecs.FLOAT, SwipePayload::strength,
            SwipePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

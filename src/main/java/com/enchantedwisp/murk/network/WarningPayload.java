package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WarningPayload(int line) implements CustomPacketPayload {
    public static final int LINE_COUNT = 5;

    public static final CustomPacketPayload.Type<WarningPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "warning"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WarningPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WarningPayload::line,
            WarningPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

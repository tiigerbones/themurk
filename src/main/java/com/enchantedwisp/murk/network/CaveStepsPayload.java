package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CaveStepsPayload() implements CustomPacketPayload {
    public static final CaveStepsPayload INSTANCE = new CaveStepsPayload();

    public static final CustomPacketPayload.Type<CaveStepsPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "cave_steps"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CaveStepsPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

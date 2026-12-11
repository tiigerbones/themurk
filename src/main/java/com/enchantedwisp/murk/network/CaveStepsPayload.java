package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record CaveStepsPayload() implements FabricPacket {
    public static final CaveStepsPayload INSTANCE = new CaveStepsPayload();

    public static final PacketType<CaveStepsPayload> TYPE =
            PacketType.create(new ResourceLocation(TheMurk.MOD_ID, "cave_steps"), buf -> INSTANCE);

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}

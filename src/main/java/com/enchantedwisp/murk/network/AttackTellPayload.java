package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record AttackTellPayload() implements FabricPacket {
    public static final AttackTellPayload INSTANCE = new AttackTellPayload();

    public static final PacketType<AttackTellPayload> TYPE =
            PacketType.create(new ResourceLocation(TheMurk.MOD_ID, "attack_tell"), buf -> INSTANCE);

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}

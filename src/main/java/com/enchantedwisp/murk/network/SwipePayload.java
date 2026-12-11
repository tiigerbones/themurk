package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record SwipePayload(float yaw, float strength) implements FabricPacket {
    public static final PacketType<SwipePayload> TYPE =
            PacketType.create(new ResourceLocation(TheMurk.MOD_ID, "swipe"), SwipePayload::new);

    private SwipePayload(FriendlyByteBuf buf) {
        this(buf.readFloat(), buf.readFloat());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(yaw);
        buf.writeFloat(strength);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}

package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record WarningPayload(int line) implements FabricPacket {
    public static final int LINE_COUNT = 5;

    public static final PacketType<WarningPayload> TYPE =
            PacketType.create(new ResourceLocation(TheMurk.MOD_ID, "warning"), WarningPayload::new);

    private WarningPayload(FriendlyByteBuf buf) {
        this(buf.readVarInt());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(line);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}

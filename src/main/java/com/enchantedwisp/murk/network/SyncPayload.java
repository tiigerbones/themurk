package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

// Phase, shown Dread and the mining/jump penalties for the client. Sent when any of them changes.
public record SyncPayload(int phase, int dread, float minePenalty, float jumpPenalty) implements FabricPacket {
    public static final PacketType<SyncPayload> TYPE =
            PacketType.create(new ResourceLocation(TheMurk.MOD_ID, "sync"), SyncPayload::new);

    private SyncPayload(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readFloat());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(phase);
        buf.writeVarInt(dread);
        buf.writeFloat(minePenalty);
        buf.writeFloat(jumpPenalty);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}

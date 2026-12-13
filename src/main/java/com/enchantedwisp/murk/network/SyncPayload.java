package com.enchantedwisp.murk.network;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

// The local player's phase (ordinal) and shown Dread. Sent when either changes.
public record SyncPayload(int phase, int dread) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SyncPayload::phase,
            ByteBufCodecs.VAR_INT, SyncPayload::dread,
            SyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?} else if fabric {
/*import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

// Phase, shown Dread and the mining/jump penalties for the client. Sent when any of them changes.
public record SyncPayload(int phase, int dread, float minePenalty, float jumpPenalty) implements FabricPacket {
    public static final PacketType<SyncPayload> TYPE =
            PacketType.create(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "sync"), SyncPayload::new);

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
*///?} else {
/*// Forge 1.20.1: sent over MurkNetworking.CHANNEL.
import net.minecraft.network.FriendlyByteBuf;

// Phase, shown Dread and the mining/jump penalties for the client. Sent when any of them changes.
public record SyncPayload(int phase, int dread, float minePenalty, float jumpPenalty) {
    public SyncPayload(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readVarInt(), buf.readFloat(), buf.readFloat());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(phase);
        buf.writeVarInt(dread);
        buf.writeFloat(minePenalty);
        buf.writeFloat(jumpPenalty);
    }
}
*///?}

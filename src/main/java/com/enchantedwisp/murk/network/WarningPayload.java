package com.enchantedwisp.murk.network;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record WarningPayload(int line) implements CustomPacketPayload {
    public static final int GRASP = -1;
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
//?} else if fabric {
/*import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public record WarningPayload(int line) implements FabricPacket {
    public static final int GRASP = -1;
    public static final int LINE_COUNT = 5;

    public static final PacketType<WarningPayload> TYPE =
            PacketType.create(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "warning"), WarningPayload::new);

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
*///?} else {
/*// Forge 1.20.1: sent over MurkNetworking.CHANNEL.
import net.minecraft.network.FriendlyByteBuf;

public record WarningPayload(int line) {
    public static final int GRASP = -1;
    public static final int LINE_COUNT = 5;

    public WarningPayload(FriendlyByteBuf buf) {
        this(buf.readVarInt());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(line);
    }
}
*///?}

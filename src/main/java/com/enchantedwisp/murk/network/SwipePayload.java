package com.enchantedwisp.murk.network;

//? if >=1.21 {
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
//?} else if fabric {
/*import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public record SwipePayload(float yaw, float strength) implements FabricPacket {
    public static final PacketType<SwipePayload> TYPE =
            PacketType.create(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "swipe"), SwipePayload::new);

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
*///?} else {
/*// Forge 1.20.1: sent over MurkNetworking.CHANNEL.
import net.minecraft.network.FriendlyByteBuf;

public record SwipePayload(float yaw, float strength) {
    public SwipePayload(FriendlyByteBuf buf) {
        this(buf.readFloat(), buf.readFloat());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(yaw);
        buf.writeFloat(strength);
    }
}
*///?}

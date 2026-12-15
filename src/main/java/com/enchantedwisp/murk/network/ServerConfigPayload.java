package com.enchantedwisp.murk.network;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ServerConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ServerConfigPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "server_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(262144), ServerConfigPayload::json, ServerConfigPayload::new);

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

public record ServerConfigPayload(String json) implements FabricPacket {
    public static final PacketType<ServerConfigPayload> TYPE =
            PacketType.create(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "server_config"), ServerConfigPayload::new);

    private ServerConfigPayload(FriendlyByteBuf buf) {
        this(buf.readUtf(262144));
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(json, 262144);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
*///?} else {
/*import net.minecraft.network.FriendlyByteBuf;

public record ServerConfigPayload(String json) {
    public ServerConfigPayload(FriendlyByteBuf buf) {
        this(buf.readUtf(262144));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(json, 262144);
    }
}
*///?}

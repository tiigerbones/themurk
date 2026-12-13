package com.enchantedwisp.murk.network;

//? if >=1.21 {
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
//?} else if fabric {
/*import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public record CaveStepsPayload() implements FabricPacket {
    public static final CaveStepsPayload INSTANCE = new CaveStepsPayload();

    public static final PacketType<CaveStepsPayload> TYPE =
            PacketType.create(Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "cave_steps"), buf -> INSTANCE);

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
*///?} else {
/*// Forge 1.20.1: sent over MurkNetworking.CHANNEL.
import net.minecraft.network.FriendlyByteBuf;

public record CaveStepsPayload() {
    public static final CaveStepsPayload INSTANCE = new CaveStepsPayload();

    public CaveStepsPayload(FriendlyByteBuf buf) {
        this();
    }

    public void write(FriendlyByteBuf buf) {
    }
}
*///?}

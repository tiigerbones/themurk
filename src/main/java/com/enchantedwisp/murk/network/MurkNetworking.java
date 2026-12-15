package com.enchantedwisp.murk.network;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.core.dread.DreadSystem;
import com.enchantedwisp.murk.platform.MurkPlatform;
import net.minecraft.server.level.ServerPlayer;

//? if fabric && >=1.21 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else if neoforge {
/*import net.neoforged.neoforge.network.registration.PayloadRegistrar;
*///?} else if forge {
/*import net.minecraft.resources.Identifier;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Consumer;
import java.util.function.Supplier;
*///?}

public final class MurkNetworking {
    private MurkNetworking() {}

    //? if fabric {
    public static void registerPayloads() {
        //? if >=1.21 {
        //? if >=26.1 {
        var registry = PayloadTypeRegistry.clientboundPlay();
        //?} else {
        /*var registry = PayloadTypeRegistry.playS2C();
        *///?}
        registry.register(SyncPayload.TYPE, SyncPayload.CODEC);
        registry.register(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
        registry.register(WarningPayload.TYPE, WarningPayload.CODEC);
        registry.register(SwipePayload.TYPE, SwipePayload.CODEC);
        registry.register(CaveStepsPayload.TYPE, CaveStepsPayload.CODEC);
        registry.register(AttackTellPayload.TYPE, AttackTellPayload.CODEC);
        //?}
        // 1.20.1 FabricPackets need no registration.
    }
    //?} else if forge {
    /*private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    // Set by the client entrypoint; the dedicated server never receives these packets.
    private static Consumer<Object> clientHandler = payload -> {};

    public static void setClientHandler(Consumer<Object> handler) {
        clientHandler = handler;
    }

    public static void registerPayloads() {
        int id = 0;
        CHANNEL.messageBuilder(SyncPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPayload::write).decoder(SyncPayload::new).consumerMainThread(MurkNetworking::handle).add();
        CHANNEL.messageBuilder(WarningPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WarningPayload::write).decoder(WarningPayload::new).consumerMainThread(MurkNetworking::handle).add();
        CHANNEL.messageBuilder(SwipePayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SwipePayload::write).decoder(SwipePayload::new).consumerMainThread(MurkNetworking::handle).add();
        CHANNEL.messageBuilder(CaveStepsPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CaveStepsPayload::write).decoder(CaveStepsPayload::new).consumerMainThread(MurkNetworking::handle).add();
        CHANNEL.messageBuilder(AttackTellPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AttackTellPayload::write).decoder(AttackTellPayload::new).consumerMainThread(MurkNetworking::handle).add();
        CHANNEL.messageBuilder(ServerConfigPayload.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ServerConfigPayload::write).decoder(ServerConfigPayload::new).consumerMainThread(MurkNetworking::handle).add();
    }

    private static void handle(Object payload, Supplier<NetworkEvent.Context> context) {
        clientHandler.accept(payload);
    }
    *///?} else {
    /*public static void registerPayloads(PayloadRegistrar registrar) {
        registrar.playToClient(SyncPayload.TYPE, SyncPayload.CODEC);
        registrar.playToClient(ServerConfigPayload.TYPE, ServerConfigPayload.CODEC);
        registrar.playToClient(WarningPayload.TYPE, WarningPayload.CODEC);
        registrar.playToClient(SwipePayload.TYPE, SwipePayload.CODEC);
        registrar.playToClient(CaveStepsPayload.TYPE, CaveStepsPayload.CODEC);
        registrar.playToClient(AttackTellPayload.TYPE, AttackTellPayload.CODEC);
    }
    *///?}

    public static void sendServerConfig(ServerPlayer player) {
        MurkPlatform.send(player, new ServerConfigPayload(TheMurk.configJson()));
    }

    // Sends the phase and shown Dread to the player when either changed since the last send.
    public static void syncClient(ServerPlayer player, DreadContext ctx) {
        int phase = MurkAttachments.getPhase(player).ordinal();
        int dread = DreadSystem.displayValue(MurkAttachments.getState(player).dread());
        //? if >=1.21 {
        if (phase != ctx.sentPhase || dread != ctx.sentDread) {
            ctx.sentPhase = phase;
            ctx.sentDread = dread;
            MurkPlatform.send(player, new SyncPayload(phase, dread));
        }
        //?} else {
        /*float mine = ctx.minePenalty();
        float jump = ctx.jumpPenalty();
        if (phase != ctx.sentPhase || dread != ctx.sentDread || mine != ctx.sentMinePenalty || jump != ctx.sentJumpPenalty) {
            ctx.sentPhase = phase;
            ctx.sentDread = dread;
            ctx.sentMinePenalty = mine;
            ctx.sentJumpPenalty = jump;
            MurkPlatform.send(player, new SyncPayload(phase, dread, mine, jump));
        }
        *///?}
    }
}

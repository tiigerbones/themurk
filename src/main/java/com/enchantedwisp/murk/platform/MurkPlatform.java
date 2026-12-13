package com.enchantedwisp.murk.platform;

//? if >=1.21 {
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else if fabric {
/*import net.fabricmc.fabric.api.networking.v1.FabricPacket;
*///?}
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

//? if fabric {
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
//?} else if neoforge {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
*///?} else {
/*import com.enchantedwisp.murk.network.MurkNetworking;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
*///?}

// The few things the shared code needs from the mod loader.
public final class MurkPlatform {
    private MurkPlatform() {}

    public static String loaderName() {
        //? if fabric {
        return "Fabric";
        //?} else if neoforge {
        /*return "NeoForge";
        *///?} else {
        /*return "Forge";
        *///?}
    }

    public static Path configDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return FMLPaths.CONFIGDIR.get(); // same class on Forge and NeoForge
        *///?}
    }

    public static boolean isModLoaded(String id) {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded(id);
        //?} else {
        /*return ModList.get().isLoaded(id);
        *///?}
    }

    //? if >=1.21 {
    public static void send(ServerPlayer player, CustomPacketPayload payload) {
    //?} else if fabric {
    /*public static void send(ServerPlayer player, FabricPacket payload) {
    *///?} else {
    /*public static void send(ServerPlayer player, Object payload) {
    *///?}
        //? if fabric {
        ServerPlayNetworking.send(player, payload);
        //?} else if neoforge {
        /*PacketDistributor.sendToPlayer(player, payload);
        *///?} else {
        /*MurkNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
        *///?}
    }
}

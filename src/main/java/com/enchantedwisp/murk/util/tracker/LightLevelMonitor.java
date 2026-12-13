package com.enchantedwisp.murk.util.tracker;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.cave.CaveDetector;
import com.enchantedwisp.murk.core.cave.CaveGaze;
import com.enchantedwisp.murk.core.cave.LightDisruption;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.core.dread.PenaltySystem;
import com.enchantedwisp.murk.core.phase.PhaseManager;
import com.enchantedwisp.murk.network.MurkNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class LightLevelMonitor {
    private static final int EVAL_INTERVAL = 5;

    private LightLevelMonitor() {}

    public static void tick(MinecraftServer server) {
        int tick = server.getTickCount();

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isAlive()) continue;

            //? if >=1.21 {
            ServerLevel level = player.level();
            //?} else {
            /*ServerLevel level = player.serverLevel();
            *///?}
            MurkState state = MurkAttachments.getState(player);
            DreadContext ctx = DreadContext.get(player);
            ctx.tick();
            CaveDetector.update(player, ctx);

            if (state.cachedLight() < 0 || ctx.consumeLightDirty() || (tick + player.getId()) % EVAL_INTERVAL == 0) {
                boolean valid = isValidEnvironment(player, level);
                int light = valid ? LightLevelEvaluator.getEffectiveLightLevel(player) : 15;
                state = state.withEvaluation(light, valid);
            }

            CaveGaze.tick(player, level, state, ctx);
            PhaseManager.updatePlayer(player, level, state);
            MurkState updated = MurkAttachments.getState(player);
            LightDisruption.tick(player, level, updated, ctx);
            PenaltySystem.tick(player, updated, ctx);
            MurkNetworking.syncClient(player, ctx);
        }
    }

    private static boolean isValidEnvironment(ServerPlayer player, ServerLevel level) {
        if (player.isSpectator()) return false;
        if (player.isCreative() && !TheMurk.getConfig().general_affectCreativePlayers) return false;
        if (!TheMurk.getConfig().general_enableUnderwaterLightCheck && player.isUnderWater()) return false;

        //? if >=1.21 {
        String dimension = level.dimension().identifier().toString();
        //?} else {
        /*String dimension = level.dimension().location().toString();
        *///?}
        if (!TheMurk.getConfig().general_dimensions.contains(dimension)) return false;

        //? if >=1.21 {
        Identifier biomeId = level.registryAccess()
                .lookupOrThrow(Registries.BIOME)
                .getKey(level.getBiome(player.blockPosition()).value());
        //?} else {
        /*Identifier biomeId = level.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getKey(level.getBiome(player.blockPosition()).value());
        *///?}
        if (TheMurk.getConfig().general_useBiomeWhitelist) {
            return biomeId != null && TheMurk.getConfig().general_biomeWhitelist.contains(biomeId.toString());
        }
        return biomeId == null || !TheMurk.getConfig().general_biomeBlacklist.contains(biomeId.toString());
    }
}

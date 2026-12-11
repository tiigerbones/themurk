package com.enchantedwisp.murk.util.tracker;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.CaveDetector;
import com.enchantedwisp.murk.core.CaveGaze;
import com.enchantedwisp.murk.core.DreadContext;
import com.enchantedwisp.murk.core.LightDisruption;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PenaltySystem;
import com.enchantedwisp.murk.core.PhaseManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.registries.Registries;
import com.enchantedwisp.murk.network.MurkNetworking;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LightLevelMonitor {
    private static final Logger LOGGER = LoggerFactory.getLogger(TheMurk.MOD_ID + "_light_monitor");
    private static final int EVAL_INTERVAL = 5;

    private LightLevelMonitor() {}

    public static void register() {
        LOGGER.info("Registering LightLevelMonitor");

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int tick = server.getTickCount();

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isAlive()) continue;

                ServerLevel level = player.serverLevel();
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
                MurkNetworking.sync(player, ctx);
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> DreadContext.remove(handler.player.getUUID()));
    }

    private static boolean isValidEnvironment(ServerPlayer player, ServerLevel level) {
        if (player.isSpectator()) return false;
        if (player.isCreative() && !TheMurk.getConfig().general_affectCreativePlayers) return false;
        if (!TheMurk.getConfig().general_enableUnderwaterLightCheck && player.isUnderWater()) return false;

        String dimension = level.dimension().location().toString();
        if (!TheMurk.getConfig().general_dimensions.contains(dimension)) return false;

        ResourceLocation biomeId = level.registryAccess()
                .registryOrThrow(Registries.BIOME)
                .getKey(level.getBiome(player.blockPosition()).value());
        if (TheMurk.getConfig().general_useBiomeWhitelist) {
            return biomeId != null && TheMurk.getConfig().general_biomeWhitelist.contains(biomeId.toString());
        }
        return biomeId == null || !TheMurk.getConfig().general_biomeBlacklist.contains(biomeId.toString());
    }
}

package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.core.DreadContext;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.util.ConfigCache;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class WarningPhase implements PhaseHandler {

    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        if (ConfigCache.isWarningTextEnabled()
                && DreadContext.get(player).tryShowWarningText(ConfigCache.getWarningTextCooldownTicks())) {
            int line = player.getRandom().nextInt(WarningPayload.LINE_COUNT);
            ServerPlayNetworking.send(player, new WarningPayload(line));
        }
        return state;
    }
}

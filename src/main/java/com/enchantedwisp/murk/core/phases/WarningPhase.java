package com.enchantedwisp.murk.core.phases;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import com.enchantedwisp.murk.core.DreadContext;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.PhaseHandler;
import com.enchantedwisp.murk.network.WarningPayload;
import com.enchantedwisp.murk.platform.MurkPlatform;
import net.minecraft.server.level.ServerPlayer;

public class WarningPhase implements PhaseHandler {

    @Override
    public MurkState onEnter(ServerPlayer player, MurkState state) {
        if (TheMurk.getConfig().general_enableWarningText
                && DreadContext.get(player).tryShowWarningText(MurkConfig.ticks(TheMurk.getConfig().general_warningTextCooldown))) {
            int line = player.getRandom().nextInt(WarningPayload.LINE_COUNT);
            MurkPlatform.send(player, new WarningPayload(line));
        }
        return state;
    }
}

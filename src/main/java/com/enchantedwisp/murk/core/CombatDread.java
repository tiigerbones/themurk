package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.config.MurkConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;

public final class CombatDread {
    private static final int GAIN_COOLDOWN = 20;

    private CombatDread() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (damageTaken <= 0.0f && !blocked) {
                return;
            }
            if (entity instanceof ServerPlayer player && source.getEntity() instanceof Enemy) {
                onCombat(player, ((float) TheMurk.getConfig().dread_combatHitTaken));
            } else if (entity instanceof Enemy && source.getEntity() instanceof ServerPlayer player) {
                onCombat(player, ((float) TheMurk.getConfig().dread_combatHitDealt));
            }
        });
    }

    private static void onCombat(ServerPlayer player, float amount) {
        MurkState state = MurkAttachments.getState(player);
        DreadContext ctx = DreadContext.get(player);
        if (!state.validEnv() || !ctx.isUnderground()) {
            return;
        }

        ctx.combatTicks = MurkConfig.ticks(TheMurk.getConfig().dread_combatLinger);

        FlowerCharms.refresh(player, ctx);
        if (ctx.isCalm() || FlowerCharms.blocksCombatDread(ctx)) {
            return;
        }
        amount *= FlowerCharms.gainScale(ctx);

        if (amount <= 0.0f || ctx.ticks - ctx.lastCombatGainTick < GAIN_COOLDOWN) {
            return;
        }
        ctx.lastCombatGainTick = ctx.ticks;

        float limit = state.isInDarkness(TheMurk.getConfig().general_lightThreshold)
                ? MurkState.MAX_DREAD
                : ((float) TheMurk.getConfig().dread_combatCap);
        if (state.dread() >= limit) {
            return;
        }
        DreadSystem.setDread(player, state, Math.min(limit, state.dread() + amount));
    }
}

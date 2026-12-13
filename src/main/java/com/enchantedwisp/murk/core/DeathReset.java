package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.core.phase.Phases;
import com.enchantedwisp.murk.registry.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;

public final class DeathReset {
    private DeathReset() {}

    public static void afterDeath(LivingEntity entity, DamageSource source) {
        if (entity instanceof ServerPlayer player) {
            if (source.is(DamageTypes.MURKS_GRASP_DAMAGE)) {
                MurkAdvancements.award(player, MurkAdvancements.TAKEN);
            }
            reset(player);
        }
    }

    private static void reset(ServerPlayer player) {
        DreadContext ctx = DreadContext.get(player);
        if (ctx.stalker != null) {
            ctx.stalker.discard();
            ctx.stalker = null;
        }
        DreadContext.remove(player.getUUID());
        MurkAttachments.setState(player, MurkAttachments.getState(player).withDread(0.0f));
        MurkAttachments.setPhase(player, Phases.SAFE);
    }
}

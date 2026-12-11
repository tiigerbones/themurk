package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.registry.DamageTypes;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.level.ServerPlayer;

public final class DeathReset {
    private DeathReset() {}

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                if (source.is(DamageTypes.MURKS_GRASP_DAMAGE)) {
                    MurkAdvancements.award(player, MurkAdvancements.TAKEN);
                }
                reset(player);
            }
        });
    }

    private static void reset(ServerPlayer player) {
        DreadContext ctx = DreadContext.get(player);
        if (ctx.stalker != null) {
            ctx.stalker.discard();
            ctx.stalker = null;
        }
        DreadContext.remove(player.getUUID());
        player.setAttached(MurkAttachments.STATE, MurkAttachments.getState(player).withDread(0.0f));
        player.setAttached(MurkAttachments.PHASE, Phases.SAFE);
        player.setAttached(MurkAttachments.DREAD, 0);
        // The client gets the cleared values from the next sync (a fresh context always sends).
    }
}

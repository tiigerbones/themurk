package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.core.charm.FlowerCharms;
import com.enchantedwisp.murk.core.dread.CombatDread;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.util.tracker.LightLevelMonitor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

// Game events, called by each loader's own event listeners.
public final class MurkEvents {
    private MurkEvents() {}

    public static void onServerTick(MinecraftServer server) {
        LightLevelMonitor.tick(server);
    }

    public static void onPlayerLeave(ServerPlayer player) {
        DreadContext.remove(player.getUUID());
    }

    public static void onAfterDamage(LivingEntity entity, DamageSource source, float damageTaken, boolean blocked) {
        CombatDread.afterDamage(entity, source, damageTaken, blocked);
        FlowerCharms.afterDamage(entity, damageTaken);
    }

    public static void onDeath(LivingEntity entity, DamageSource source) {
        DeathReset.afterDeath(entity, source);
    }
}

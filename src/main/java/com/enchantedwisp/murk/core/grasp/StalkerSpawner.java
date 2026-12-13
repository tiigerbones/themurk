package com.enchantedwisp.murk.core.grasp;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.entity.MurkStalker;
import com.enchantedwisp.murk.registry.Entities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class StalkerSpawner {
    private static final int SPOT_ATTEMPTS = 24;

    private StalkerSpawner() {}

    // True while this player's entity is still on its way or striking.
    public static boolean isBusy(ServerPlayer player) {
        MurkStalker stalker = DreadContext.get(player).stalker;
        return stalker != null && stalker.isHunting();
    }

    // Tries to send the entity to deliver this swipe. False means: swipe.
    public static boolean trySend(ServerPlayer player, ServerLevel level, float damage) {
        if (isHuntingNearby(player, level)) {
            return false;
        }
        Vec3 spot = findSpot(player, level);
        if (spot == null) {
            return false;
        }
        MurkStalker stalker = new MurkStalker(Entities.MURK_STALKER, level);
        stalker.snapTo(spot.x, spot.y, spot.z, 0.0f, 0.0f);
        stalker.setup(player, damage);
        if (!level.addFreshEntity(stalker)) {
            return false;
        }
        DreadContext.get(player).stalker = stalker;
        return true;
    }

    // True if the entity is already out for another player within the group distance.
    private static boolean isHuntingNearby(ServerPlayer player, ServerLevel level) {
        double radius = TheMurk.getConfig().entity_groupRadius;
        if (radius <= 0.0) {
            return false;
        }
        double radiusSq = radius * radius;
        for (ServerPlayer other : level.players()) {
            if (other != player && other.distanceToSqr(player) <= radiusSq && isBusy(other)) {
                return true;
            }
        }
        return false;
    }

    // A dark, 3-high open spot with solid ground, behind or beside the player.
    private static Vec3 findSpot(ServerPlayer player, ServerLevel level) {
        RandomSource random = player.getRandom();
        double distance = TheMurk.getConfig().entity_spawnDistance;
        int maxLight = TheMurk.getConfig().entity_spawnMaxLight;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int attempt = 0; attempt < SPOT_ATTEMPTS; attempt++) {
            float yaw = (player.getYRot() + 180.0f + (random.nextFloat() - 0.5f) * 200.0f) * Mth.DEG_TO_RAD;
            double d = distance * (0.8 + random.nextDouble() * 0.4);
            double x = player.getX() - Mth.sin(yaw) * d;
            double z = player.getZ() + Mth.cos(yaw) * d;

            for (int dy = 4; dy >= -6; dy--) {
                pos.set(x, player.getY() + dy, z);
                if (isOpen(level, pos) && isOpen(level, pos.above()) && isOpen(level, pos.above(2))
                        && !isOpen(level, pos.below())
                        && level.getBrightness(LightLayer.BLOCK, pos) <= maxLight) {
                    return new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                }
            }
        }
        return null;
    }

    private static boolean isOpen(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty();
    }
}

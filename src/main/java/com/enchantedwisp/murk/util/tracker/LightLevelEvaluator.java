package com.enchantedwisp.murk.util.tracker;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.compat.AccessoryCompat;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.util.lighting.LightSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class LightLevelEvaluator {

    private LightLevelEvaluator() {}

    public static int getEffectiveLightLevel(ServerPlayer player) {
        int threshold = TheMurk.getConfig().general_lightThreshold;
        int light = player.level().getMaxLocalRawBrightness(player.blockPosition());
        if (light >= threshold || !TheMurk.getConfig().general_enableDynamicLightSupport) {
            return light;
        }

        light = Math.max(light, getPlayerItemLightLevel(player));
        if (light >= threshold) return light;

        light = Math.max(light, getDroppedItemLightLevel(player));
        if (light >= threshold) return light;

        return Math.max(light, getNearbyPlayerLightLevel(player));
    }

    /**
     * Light from a player's main hand, off-hand and trinket slots.
     */
    public static int getPlayerItemLightLevel(Player player) {
        if (DreadContext.isHeldLightSuppressed(player)) {
            return 0;
        }
        return getRawPlayerItemLightLevel(player);
    }

    // Ignores the Murk's light disruption; used to check whether there is a light to snuff out.
    public static int getRawPlayerItemLightLevel(Player player) {
        if (!TheMurk.getConfig().general_enableDynamicLightSupport) {
            return 0;
        }
        boolean underwater = player.isUnderWater();
        if (underwater && !TheMurk.getConfig().general_enableUnderwaterLightCheck) {
            return 0;
        }

        int max = Math.max(
                luminanceOf(player.getMainHandItem(), underwater),
                luminanceOf(player.getOffhandItem(), underwater)
        );

        if (AccessoryCompat.isLoaded()) {
            max = Math.max(max, AccessoryCompat.getMaxLight(player, stack -> luminanceOf(stack, underwater)));
        }
        return max;
    }

    private static int luminanceOf(ItemStack stack, boolean underwater) {
        if (stack.isEmpty()) return 0;
        LightSource source = LightSource.get(stack.getItem());
        if (source == null || (source.waterSensitive() && underwater)) return 0;
        return source.luminance();
    }

    private static int getDroppedItemLightLevel(ServerPlayer player) {
        //? if >=1.21 {
        ServerLevel level = player.level();
        //?} else {
        /*ServerLevel level = player.serverLevel();
        *///?}
        AABB box = player.getBoundingBox().inflate(TheMurk.getConfig().lightSource_droppedItemRadius);
        Vec3 eyePos = player.getEyePosition();
        int max = 0;

        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box, e -> !e.getItem().isEmpty())) {
            int luminance = luminanceOf(item.getItem(), item.isUnderWater());
            if (luminance <= max) continue;

            Vec3 itemPos = new Vec3(item.getX(), item.getY() + 0.5, item.getZ());
            if (RaycastUtil.hasLineOfSight(level, player, eyePos, itemPos)) {
                max = luminance;
            }
        }
        return max;
    }

    private static int getNearbyPlayerLightLevel(ServerPlayer player) {
        //? if >=1.21 {
        ServerLevel level = player.level();
        //?} else {
        /*ServerLevel level = player.serverLevel();
        *///?}
        AABB box = player.getBoundingBox().inflate(TheMurk.getConfig().lightSource_nearbyPlayerRadius);
        Vec3 eyePos = player.getEyePosition();
        int max = 0;

        for (ServerPlayer other : level.getEntitiesOfClass(ServerPlayer.class, box,
                p -> p != player && !p.isSpectator())) {
            int luminance = getPlayerItemLightLevel(other);
            if (luminance <= max) continue;

            if (RaycastUtil.hasLineOfSight(level, player, eyePos, other.getEyePosition())) {
                max = luminance;
            }
        }
        return max;
    }
}

package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.compat.AccessoryCompat;
import com.enchantedwisp.murk.registry.MurkItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

// Flower crowns (worn on the head) and pendants (Trinkets necklace slot, or the main inventory
// without Trinkets). Sunflower: no cave or combat Dread underground. Flower: cave Dread builds slowly
// and other Dread rises slower. Both wilt over time while worn and wear down as the wearer takes damage.
public final class FlowerCharms {
    private static final int REFRESH_INTERVAL = 10;
    private static final int WILT_STEP = 20;
    private static final float TICKS_PER_DAY = 24000.0f;

    private record Worn(ItemStack stack, boolean head, boolean sunflower) {}

    private FlowerCharms() {}

    public static void afterDamage(LivingEntity entity, float damageTaken) {
        if (damageTaken > 0.0f && entity instanceof ServerPlayer player) {
            onDamaged(player, damageTaken);
        }
    }

    // Looks up what the player is wearing every half second and keeps it on the context.
    static void refresh(ServerPlayer player, DreadContext ctx) {
        if (ctx.ticks - ctx.charmsCheckedAt < REFRESH_INTERVAL) {
            return;
        }
        ctx.charmsCheckedAt = ctx.ticks;
        ctx.sunflowerCharm = false;
        ctx.flowerCharm = false;
        if (!TheMurk.getConfig().charm_enabled) {
            return;
        }
        for (Worn worn : collect(player)) {
            if (worn.sunflower()) {
                ctx.sunflowerCharm = true;
            } else {
                ctx.flowerCharm = true;
            }
        }
    }

    static void tickWilt(ServerPlayer player, DreadContext ctx) {
        if (ctx.ticks % WILT_STEP != 0 || !TheMurk.getConfig().charm_enabled || player.isCreative()
                || !(ctx.flowerCharm || ctx.sunflowerCharm)) {
            return;
        }
        List<Worn> worn = collect(player);
        boolean anyFlower = false;
        boolean anySunflower = false;
        for (Worn w : worn) {
            if (w.sunflower()) anySunflower = true; else anyFlower = true;
        }
        int flowerWilt = anyFlower ? stepWilt(ctx, false, ((float) TheMurk.getConfig().charm_flowerWiltDays), MurkItems.FLOWER_DURABILITY) : 0;
        int sunflowerWilt = anySunflower ? stepWilt(ctx, true, ((float) TheMurk.getConfig().charm_sunflowerWiltDays), MurkItems.SUNFLOWER_DURABILITY) : 0;
        boolean changed = false;
        for (Worn w : worn) {
            int amount = w.sunflower() ? sunflowerWilt : flowerWilt;
            if (amount > 0) {
                damage(player, w, amount);
                changed = true;
            }
        }
        if (changed) {
            ctx.charmsCheckedAt = -1000;
        }
    }

    // Adds this step's share of wilting and returns the whole points that are due.
    private static int stepWilt(DreadContext ctx, boolean sunflower, float days, int durability) {
        if (days <= 0.0f) {
            return 0;
        }
        float add = durability * WILT_STEP / (days * TICKS_PER_DAY);
        float total = (sunflower ? ctx.sunflowerWilt : ctx.flowerWilt) + add;
        int due = (int) total;
        total -= due;
        if (sunflower) ctx.sunflowerWilt = total; else ctx.flowerWilt = total;
        return due;
    }

    // Multiplier for Dread gains other than the cave floor while a flower charm is worn.
    static float gainScale(DreadContext ctx) {
        return ctx.flowerCharm ? ((float) TheMurk.getConfig().charm_flowerGainMultiplier) : 1.0f;
    }

    // Cave Dread rate per second toward the floor. With a flower charm it takes the configured
    // number of minutes to reach the full floor.
    static float caveFillRate(DreadContext ctx, float normalRate, float floor) {
        float minutes = ((float) TheMurk.getConfig().charm_flowerCaveMinutes);
        if (!ctx.flowerCharm || minutes <= 0.0f) {
            return normalRate;
        }
        return Math.min(normalRate, floor / (minutes * 60.0f));
    }

    static boolean blocksCaveDread(DreadContext ctx) {
        return ctx.sunflowerCharm && TheMurk.getConfig().charm_sunflowerBlocksCaveDread;
    }

    static boolean blocksCombatDread(DreadContext ctx) {
        return ctx.sunflowerCharm && TheMurk.getConfig().charm_sunflowerBlocksCombatDread;
    }

    private static void onDamaged(ServerPlayer player, float damage) {
        if (!TheMurk.getConfig().charm_enabled || player.isCreative()) {
            return;
        }
        int amount = Math.round(damage * ((float) TheMurk.getConfig().charm_wearPerDamage));
        if (amount <= 0) {
            return;
        }
        List<Worn> worn = collect(player);
        for (Worn w : worn) {
            damage(player, w, amount);
        }
        if (!worn.isEmpty()) {
            DreadContext.get(player).charmsCheckedAt = -1000;
        }
    }

    private static void damage(ServerPlayer player, Worn worn, int amount) {
        //? if >=1.21 {
        if (worn.head()) {
            worn.stack().hurtAndBreak(amount, player, EquipmentSlot.HEAD);
            return;
        }
        worn.stack().hurtAndBreak(amount, player.level(), player, broken -> player.level().playSound(null,
                player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS,
                0.8f, 0.8f + player.getRandom().nextFloat() * 0.4f));
        //?} else {
        /*if (worn.head()) {
            worn.stack().hurtAndBreak(amount, player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
            return;
        }
        worn.stack().hurtAndBreak(amount, player, p -> p.level().playSound(null,
                p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS,
                0.8f, 0.8f + p.getRandom().nextFloat() * 0.4f));
        *///?}
    }

    private static List<Worn> collect(Player player) {
        List<Worn> worn = new ArrayList<>(3);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(MurkItems.FLOWER_CROWN)) {
            worn.add(new Worn(head, true, false));
        } else if (head.is(MurkItems.SUNFLOWER_CROWN)) {
            worn.add(new Worn(head, true, true));
        }
        ItemStack flower = findPendant(player, MurkItems.FLOWER_PENDANT);
        if (!flower.isEmpty()) {
            worn.add(new Worn(flower, false, false));
        }
        ItemStack sunflower = findPendant(player, MurkItems.SUNFLOWER_PENDANT);
        if (!sunflower.isEmpty()) {
            worn.add(new Worn(sunflower, false, true));
        }
        return worn;
    }

    // With Trinkets or Curios a pendant only counts in an accessory slot (the necklace slot is the only one that takes it).
    // Without either it has to sit in the player's own inventory, not inside a bag or backpack.
    private static ItemStack findPendant(Player player, Item pendant) {
        if (AccessoryCompat.isLoaded()) {
            return AccessoryCompat.find(player, stack -> stack.is(pendant));
        }
        //? if >=1.21 {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
        //?} else {
        /*for (ItemStack stack : player.getInventory().items) {
        *///?}
            if (stack.is(pendant)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}

package com.enchantedwisp.murk.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;
import java.util.function.ToIntFunction;

// Accessory slots from whichever mods are installed: Trinkets (Fabric, and NeoForge on 26.x) and Curios (NeoForge).
public final class AccessoryCompat {
    private AccessoryCompat() {}

    public static boolean isLoaded() {
        return TrinketsCompat.isLoaded() || CuriosCompat.isLoaded();
    }

    public static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
        return Math.max(TrinketsCompat.getMaxLight(player, lightOf), CuriosCompat.getMaxLight(player, lightOf));
    }

    public static ItemStack find(Player player, Predicate<ItemStack> test) {
        ItemStack found = TrinketsCompat.find(player, test);
        return found.isEmpty() ? CuriosCompat.find(player, test) : found;
    }
}

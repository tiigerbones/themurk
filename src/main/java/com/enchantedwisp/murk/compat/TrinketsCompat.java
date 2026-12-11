package com.enchantedwisp.murk.compat;

import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

public final class TrinketsCompat {
    private static final boolean LOADED = detect();

    private TrinketsCompat() {}

    public static boolean isLoaded() {
        return LOADED;
    }

    public static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
        return LOADED ? Impl.getMaxLight(player, lightOf) : 0;
    }

    public static ItemStack find(Player player, Predicate<ItemStack> test) {
        return LOADED ? Impl.find(player, test) : ItemStack.EMPTY;
    }

    private static boolean detect() {
        try {
            Class.forName("dev.emi.trinkets.api.TrinketsApi", false, TrinketsCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            Optional<TrinketComponent> component = TrinketsApi.getTrinketComponent(player);
            if (component.isEmpty()) {
                return 0;
            }
            int[] max = {0};
            component.get().forEach((slot, stack) -> {
                if (!stack.isEmpty()) {
                    max[0] = Math.max(max[0], lightOf.applyAsInt(stack));
                }
            });
            return max[0];
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            Optional<TrinketComponent> component = TrinketsApi.getTrinketComponent(player);
            if (component.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack[] found = {ItemStack.EMPTY};
            component.get().forEach((slot, stack) -> {
                if (found[0].isEmpty() && !stack.isEmpty() && test.test(stack)) {
                    found[0] = stack;
                }
            });
            return found[0];
        }
    }
}

package com.enchantedwisp.murk.compat;

//? if >=26.1 {
import eu.pb4.trinkets.api.TrinketsApi;
//?} else if fabric {
/*import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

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

    // trinkets-updated 4.x (26.x) runs on Fabric and NeoForge. Older Fabric versions use the dev.emi API,
    // older NeoForge versions have no Trinkets.
    private static boolean detect() {
        //? if >=26.1 {
        String apiClass = "eu.pb4.trinkets.api.TrinketsApi";
        //?} else {
        /*String apiClass = "dev.emi.trinkets.api.TrinketsApi";
        *///?}
        try {
            Class.forName(apiClass, false, TrinketsCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    //? if >=26.1 {
    private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            var attachment = TrinketsApi.getAttachment(player);
            if (attachment == null) {
                return 0;
            }
            int[] max = {0};
            attachment.forEach((slotAccess, stack) -> {
                if (!stack.isEmpty()) {
                    max[0] = Math.max(max[0], lightOf.applyAsInt(stack));
                }
            });
            return max[0];
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            var attachment = TrinketsApi.getAttachment(player);
            if (attachment == null) {
                return ItemStack.EMPTY;
            }
            ItemStack[] found = {ItemStack.EMPTY};
            attachment.forEach((slotAccess, stack) -> {
                if (found[0].isEmpty() && !stack.isEmpty() && test.test(stack)) {
                    found[0] = stack;
                }
            });
            return found[0];
        }
    }
    //?} else if fabric {
    /*private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            TrinketComponent component = TrinketsApi.getTrinketComponent(player).orElse(null);
            if (component == null) {
                return 0;
            }
            int[] max = {0};
            component.forEach((slot, stack) -> {
                if (!stack.isEmpty()) {
                    max[0] = Math.max(max[0], lightOf.applyAsInt(stack));
                }
            });
            return max[0];
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            TrinketComponent component = TrinketsApi.getTrinketComponent(player).orElse(null);
            if (component == null) {
                return ItemStack.EMPTY;
            }
            ItemStack[] found = {ItemStack.EMPTY};
            component.forEach((slot, stack) -> {
                if (found[0].isEmpty() && !stack.isEmpty() && test.test(stack)) {
                    found[0] = stack;
                }
            });
            return found[0];
        }
    }
    *///?} else {
    /*private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            return 0;
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            return ItemStack.EMPTY;
        }
    }
    *///?}
}

package com.enchantedwisp.murk.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;
import java.util.function.ToIntFunction;

//? if !fabric {
/*import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
*///?}

// Curios API (Forge and NeoForge). Pendants go in the necklace slot (data/curios/tags/item/necklace.json,
// slot given to players by data/murk/curios/entities/murk.json).
public final class CuriosCompat {
    private static final boolean LOADED = detect();

    private CuriosCompat() {}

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
        //? if !fabric {
        /*try {
            Class.forName("top.theillusivec4.curios.api.CuriosApi", false, CuriosCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
        *///?} else {
        return false;
        //?}
    }

    //? if !fabric {
    /*private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            int max = 0;
            for (SlotResult result : CuriosApi.getCuriosInventory(player)
                    //? if forge {
                    /^.resolve()
                    ^///?}
                    .map(handler -> handler.findCurios(stack -> !stack.isEmpty()))
                    .orElse(java.util.List.of())) {
                max = Math.max(max, lightOf.applyAsInt(result.stack()));
            }
            return max;
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            return CuriosApi.getCuriosInventory(player)
                    //? if forge {
                    /^.resolve()
                    ^///?}
                    .flatMap(handler -> handler.findFirstCurio(stack -> !stack.isEmpty() && test.test(stack)))
                    .map(SlotResult::stack)
                    .orElse(ItemStack.EMPTY);
        }
    }
    *///?} else {
    private static final class Impl {
        static int getMaxLight(Player player, ToIntFunction<ItemStack> lightOf) {
            return 0;
        }

        static ItemStack find(Player player, Predicate<ItemStack> test) {
            return ItemStack.EMPTY;
        }
    }
    //?}
}

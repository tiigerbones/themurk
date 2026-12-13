package com.enchantedwisp.murk.util.calming;

import com.enchantedwisp.murk.core.MurkAdvancements;
import com.enchantedwisp.murk.core.MurkAttachments;
import com.enchantedwisp.murk.core.MurkState;
import com.enchantedwisp.murk.core.dread.DreadContext;
import com.enchantedwisp.murk.core.dread.DreadSystem;
import com.enchantedwisp.murk.effect.CalmEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public record CalmingItem(float dread, int calmTicks) {
    private static volatile Map<Item, CalmingItem> items = Map.of();

    @Nullable
    public static CalmingItem get(Item item) {
        return items.get(item);
    }

    static void replaceAll(Map<Item, CalmingItem> loaded) {
        items = Map.copyOf(loaded);
    }

    public static void onConsumed(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        CalmingItem calming = get(stack.getItem());
        if (calming == null) {
            return;
        }

        MurkState state = MurkAttachments.getState(player);
        if (calming.dread() > 0.0f) {
            DreadSystem.setDread(player, state, state.dread() - calming.dread());
        }
        if (calming.calmTicks() > 0) {
            DreadContext ctx = DreadContext.get(player);
            ctx.calm(calming.calmTicks());
            player.addEffect(CalmEffect.instance(ctx.calmTicks()));
        }
        MurkAdvancements.award(player, MurkAdvancements.CALMED);
    }
}

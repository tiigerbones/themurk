package com.enchantedwisp.murk.core;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

// Advancements in data/murk/advancements/murk/ that use a "minecraft:impossible" criterion named "triggered"
// are granted from code here. Crown and pendant ones use vanilla recipe_crafted and need nothing.
// The root (and so the tab) unlocks with your first Dread or any of the code-driven ones.
public final class MurkAdvancements {
    public static final String ROOT = "root";
    public static final String CALMED = "calmed";
    public static final String CONSUMED = "consumed";
    public static final String TAKEN = "taken";

    private static final String CRITERION = "triggered";

    private MurkAdvancements() {}

    public static void award(ServerPlayer player, String name) {
        if (!ROOT.equals(name)) {
            award(player, ROOT);
        }
        Advancement advancement = player.server.getAdvancements()
                .getAdvancement(new ResourceLocation(TheMurk.MOD_ID, "murk/" + name));
        if (advancement != null) {
            player.getAdvancements().award(advancement, CRITERION);
        }
    }
}

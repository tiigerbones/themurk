package com.enchantedwisp.murk.registry;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.item.CharmItem;
import com.enchantedwisp.murk.item.CrownItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class MurkItems {
    public static final int FLOWER_DURABILITY = 240;
    public static final int SUNFLOWER_DURABILITY = 480;

    public static final Item FLOWER_CROWN = register("flower_crown",
            new CrownItem(new Item.Properties().durability(FLOWER_DURABILITY), "tooltip.murk.flower_charm"));
    public static final Item SUNFLOWER_CROWN = register("sunflower_crown",
            new CrownItem(new Item.Properties().durability(SUNFLOWER_DURABILITY), "tooltip.murk.sunflower_charm"));
    public static final Item FLOWER_PENDANT = register("flower_pendant",
            new CharmItem(new Item.Properties().durability(FLOWER_DURABILITY), "tooltip.murk.flower_charm"));
    public static final Item SUNFLOWER_PENDANT = register("sunflower_pendant",
            new CharmItem(new Item.Properties().durability(SUNFLOWER_DURABILITY), "tooltip.murk.sunflower_charm"));

    // Icons for the advancement tab (no item components in 1.20.1). Not in any creative tab.
    private static final String[] ADVANCEMENT_ICONS = {"root", "calmed", "consumed", "crown", "pendant", "taken"};

    private MurkItems() {}

    private static Item register(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(TheMurk.MOD_ID, name), item);
    }

    public static void init() {
        for (String icon : ADVANCEMENT_ICONS) {
            register("advancement/" + icon, new Item(new Item.Properties().stacksTo(1)));
        }

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(FLOWER_CROWN);
            entries.accept(SUNFLOWER_CROWN);
            entries.accept(FLOWER_PENDANT);
            entries.accept(SUNFLOWER_PENDANT);
        });
    }
}

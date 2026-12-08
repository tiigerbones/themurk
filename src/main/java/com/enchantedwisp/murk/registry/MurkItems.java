package com.enchantedwisp.murk.registry;

import com.enchantedwisp.murk.TheMurk;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;

public final class MurkItems {
    public static final int FLOWER_DURABILITY = 240;
    public static final int SUNFLOWER_DURABILITY = 480;

    public static final Item FLOWER_CROWN = register("flower_crown",
            crown("flower_crown").durability(FLOWER_DURABILITY), "tooltip.murk.flower_charm");
    public static final Item SUNFLOWER_CROWN = register("sunflower_crown",
            crown("sunflower_crown").durability(SUNFLOWER_DURABILITY), "tooltip.murk.sunflower_charm");
    public static final Item FLOWER_PENDANT = register("flower_pendant",
            new Item.Properties().durability(FLOWER_DURABILITY), "tooltip.murk.flower_charm");
    public static final Item SUNFLOWER_PENDANT = register("sunflower_pendant",
            new Item.Properties().durability(SUNFLOWER_DURABILITY), "tooltip.murk.sunflower_charm");

    private MurkItems() {}

    private static Item.Properties crown(String name) {
        ResourceKey<EquipmentAsset> asset = ResourceKey.create(
                EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, name));
        return new Item.Properties().component(DataComponents.EQUIPPABLE,
                Equippable.builder(EquipmentSlot.HEAD)
                        .setAsset(asset)
                        .setDamageOnHurt(false)
                        .build());
    }

    private static Item register(String name, Item.Properties properties, String tooltipKey) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, name));
        Component line = Component.translatable(tooltipKey)
                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false));
        properties.component(DataComponents.LORE, new ItemLore(List.of(line)));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }

    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
            output.accept(FLOWER_CROWN);
            output.accept(SUNFLOWER_CROWN);
            output.accept(FLOWER_PENDANT);
            output.accept(SUNFLOWER_PENDANT);
        });
    }
}

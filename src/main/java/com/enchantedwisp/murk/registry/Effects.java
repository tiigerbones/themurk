package com.enchantedwisp.murk.registry;

import com.enchantedwisp.murk.effect.CalmEffect;
import com.enchantedwisp.murk.effect.MurkGraspEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

public class Effects {
    public static MobEffect MURKS_GRASP;
    public static MobEffect CALM;

    public static void register() {
        MURKS_GRASP = Registry.register(
                BuiltInRegistries.MOB_EFFECT,
                new ResourceLocation("murk", "murks_grasp"),
                new MurkGraspEffect()
        );
        CALM = Registry.register(
                BuiltInRegistries.MOB_EFFECT,
                new ResourceLocation("murk", "calm"),
                new CalmEffect()
        );
    }
}

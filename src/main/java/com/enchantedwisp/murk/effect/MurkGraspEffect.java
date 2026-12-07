package com.enchantedwisp.murk.effect;

import com.enchantedwisp.murk.TheMurk;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MurkGraspEffect extends MobEffect {
    public static final Identifier SLOWNESS_ID = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "grasp_slowness");

    public MurkGraspEffect() {
        super(MobEffectCategory.HARMFUL, 0x1A1A1A); // Near-black
        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                SLOWNESS_ID,
                -0.15, // 15% speed reduction
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }
}

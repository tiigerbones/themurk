package com.enchantedwisp.murk.effect;

import com.enchantedwisp.murk.registry.Effects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

// Shows the calm timer from calming items. Does nothing by itself: DreadSystem keeps it in step with DreadContext.
public class CalmEffect extends MobEffect {
    public CalmEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE8C46A); // Warm honey
    }

    // No particles, icon only.
    public static MobEffectInstance instance(int durationTicks) {
        return new MobEffectInstance(Effects.CALM, durationTicks, 0, false, false, true);
    }
}

package com.enchantedwisp.murk.client.mixin;

import com.enchantedwisp.murk.client.MurkClientSettings;
import com.enchantedwisp.murk.registry.Effects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public abstract class GraspIconMixin {
    // Only override the local player's copy. The integrated server uses the same class.
    @Inject(method = "showIcon", at = @At("HEAD"), cancellable = true)
    private void murk$showGraspIcon(CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client != null && client.isSameThread() && client.player != null
                && client.player.getEffect(Effects.MURKS_GRASP) == (Object) this) {
            cir.setReturnValue(MurkClientSettings.get().showGraspIcon);
        }
    }
}

package com.enchantedwisp.murk.client.mixin;

import com.enchantedwisp.murk.client.sound.MusicSilence;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Keeps vanilla music from playing or starting while Dread holds the player in silence.
@Mixin(MusicManager.class)
public class MusicManagerMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void murk$holdSilence(CallbackInfo ci) {
        if (MusicSilence.isSilenced()) {
            ci.cancel();
        }
    }

    @Inject(method = "startPlaying", at = @At("HEAD"), cancellable = true)
    private void murk$blockStart(CallbackInfo ci) {
        if (MusicSilence.isSilenced()) {
            ci.cancel();
        }
    }
}

package com.enchantedwisp.murk.mixin;

import com.enchantedwisp.murk.client.ScreenEffectManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {

    @Shadow
    protected void setRotation(float yaw, float pitch) {}

    @Shadow
    public float yRot() {
        return 0;
    }

    @Shadow
    public float xRot() {
        return 0;
    }

    @Inject(
            method = "setup",
            at = @At("TAIL")
    )
    private void murk$applyScreenShake(Level level, Entity entity, boolean detached, boolean thirdPersonReverse,
                                       float partialTick, CallbackInfo ci) {
        float[] offsets = ScreenEffectManager.getCameraShakeOffsets(partialTick);
        if (offsets[0] == 0.0f && offsets[1] == 0.0f) {
            return;
        }

        this.setRotation(
                this.yRot() + offsets[0],
                this.xRot() + offsets[1]
        );
    }
}

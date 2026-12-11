package com.enchantedwisp.murk.mixin;

import com.enchantedwisp.murk.client.ScreenEffectManager;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Shadow
    public abstract float getYRot();

    @Shadow
    public abstract float getXRot();

    @Inject(
            method = "setup",
            at = @At("TAIL")
    )
    private void murk$applyScreenShake(BlockGetter level, Entity entity, boolean detached, boolean mirrored,
                                       float partialTick, CallbackInfo ci) {
        float[] offsets = ScreenEffectManager.getCameraShakeOffsets(partialTick);
        if (offsets[0] == 0.0f && offsets[1] == 0.0f) {
            return;
        }

        this.setRotation(
                this.getYRot() + offsets[0],
                this.getXRot() + offsets[1]
        );
    }
}

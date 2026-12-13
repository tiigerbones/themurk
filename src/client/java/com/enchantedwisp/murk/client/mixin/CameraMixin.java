package com.enchantedwisp.murk.client.mixin;

//? if >=1.21 {
import com.enchantedwisp.murk.client.ScreenEffectManager;
import net.minecraft.client.Camera;
//? if >=26.1 {
import net.minecraft.client.DeltaTracker;
//?} else {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
*///?}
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

    //? if >=26.1 {
    @Inject(method = "update", at = @At("TAIL"))
    private void murk$applyScreenShake(DeltaTracker deltaTracker, CallbackInfo ci) {
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
    //?} else {
    /*@Inject(method = "setup", at = @At("TAIL"))
    private void murk$applyScreenShake(Level level, Entity entity, boolean detached, boolean thirdPersonReverse,
                                       float partialTick, CallbackInfo ci) {
    *///?}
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
//?} else {
/*import com.enchantedwisp.murk.client.ScreenEffectManager;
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
*///?}

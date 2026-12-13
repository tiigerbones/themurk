package com.enchantedwisp.murk.mixin;

import com.enchantedwisp.murk.util.calming.CalmingItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if <1.21 {
/*import com.enchantedwisp.murk.core.MurkEvents;
import com.enchantedwisp.murk.core.dread.PenaltySystem;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    protected ItemStack useItem;

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void murk$onCompleteUsingItem(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player && !this.useItem.isEmpty()) {
            CalmingItem.onConsumed(player, this.useItem);
        }
    }

    //? if <1.21 {
    /*// Stands in for Fabric's AFTER_DAMAGE (not in 1.20.1). Like the newer versions it reports the damage left
    // after armor and enchantments, and counts a hit fully stopped by a shield as blocked.
    @Unique
    private float murk$damageTaken;
    @Unique
    private boolean murk$blocked;

    @Inject(method = "hurt", at = @At("HEAD"))
    private void murk$beforeHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        this.murk$damageTaken = 0.0f;
        this.murk$blocked = false;
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
    private void murk$onShieldBlock(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        this.murk$blocked = true;
    }

    // Called from actuallyHurt (LivingEntity and Player) once armor and enchantment reductions are applied.
    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private void murk$captureDamageTaken(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        this.murk$damageTaken = cir.getReturnValueF();
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void murk$afterHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide() || (!cir.getReturnValueZ() && !this.murk$blocked)) {
            return;
        }
        MurkEvents.onAfterDamage(self, source, this.murk$damageTaken, this.murk$blocked);
    }

    // Dread jump penalty (1.20.1 has no player jump strength attribute).
    @Inject(method = "getJumpPower", at = @At("RETURN"), cancellable = true)
    private void murk$dreadJumpPenalty(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof Player player) {
            float factor = PenaltySystem.jumpFactor(player);
            if (factor < 1.0f) {
                cir.setReturnValue(cir.getReturnValueF() * factor);
            }
        }
    }
    *///?}
}

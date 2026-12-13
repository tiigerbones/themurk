package com.enchantedwisp.murk.mixin;

//? if fabric && <1.21 {
/*import com.enchantedwisp.murk.core.dread.PenaltySystem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Dread mining penalty (1.20.1 has no block break speed attribute). Runs on both sides so they agree.
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void murk$dreadMiningPenalty(BlockState state, CallbackInfoReturnable<Float> cir) {
        float factor = PenaltySystem.mineFactor((Player) (Object) this);
        if (factor < 1.0f) {
            cir.setReturnValue(cir.getReturnValueF() * factor);
        }
    }
}
*///?}

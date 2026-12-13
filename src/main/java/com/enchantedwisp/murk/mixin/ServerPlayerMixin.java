package com.enchantedwisp.murk.mixin;

import com.enchantedwisp.murk.core.cave.UndergroundSleep;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
//? if >=26.1 {
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
//?}
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    //? if >=26.1 {
    private void murk$checkUndergroundBed(AbstractBedBlock bed, BlockState bedState, BedRule rule, BlockPos pos,
                                          CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
    //?} else {
    /*private void murk$checkUndergroundBed(BlockPos pos, CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir) {
    *///?}
        Player.BedSleepingProblem problem = UndergroundSleep.check((ServerPlayer) (Object) this, pos);
        if (problem != null) {
            cir.setReturnValue(Either.left(problem));
        }
    }
}

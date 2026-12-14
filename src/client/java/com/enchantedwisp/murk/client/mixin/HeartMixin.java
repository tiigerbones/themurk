package com.enchantedwisp.murk.client.mixin;

import com.enchantedwisp.murk.client.presence.DreadHearts;
//? if >=1.21 {
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Swaps the player's health hearts for Dread hearts while grasped (see DreadHearts).
// HeartType is package-private, so the mixin names it by string and checks the constant by ordinal:
// CONTAINER (0, the empty outlines) and ABSORBING (4, the golden extra hearts) keep their vanilla look.
// Normal, poisoned, withered and frozen hearts all turn into Dread hearts.
//? if >=26.1 {
@Mixin(targets = "net.minecraft.client.gui.Hud$HeartType")
//?} else {
/*@Mixin(targets = "net.minecraft.client.gui.Gui$HeartType")
*///?}
public abstract class HeartMixin {
    private static final int CONTAINER = 0;
    private static final int ABSORBING = 4;

    @Inject(method = "getSprite", at = @At("HEAD"), cancellable = true)
    private void murk$dreadHeart(boolean hardcore, boolean half, boolean blinking, CallbackInfoReturnable<Identifier> cir) {
        int type = ((Enum<?>) (Object) this).ordinal();
        if (type == CONTAINER || type == ABSORBING || !DreadHearts.active()) return;
        cir.setReturnValue(DreadHearts.sprite(hardcore, half, blinking));
    }
}
//?} else {
/*import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Swaps the player's health hearts for Dread hearts while grasped (see DreadHearts).
// 1.20.1 draws every heart from icons.png with one blit in Gui.renderHeart, and HeartType is
// package-private, so this redirects that blit and reads the heart type back from its u offset:
// u = 16 + (index * 2 + i) * 9 with index CONTAINER 0, NORMAL 2, POISONED 4, WITHERED 6, ABSORBING 8, FROZEN 9,
// and i = half (+1) + blinking (+2, only for normal/poisoned/withered). v is 45 on hardcore worlds.
// Also runs on Forge: ForgeGui draws the health bar through Gui.renderHearts -> renderHeart.
@Mixin(Gui.class)
public abstract class HeartMixin {
    @Redirect(method = "renderHeart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/resources/Identifier;IIIIII)V"))
    private void murk$dreadHeart(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int u, int v, int width, int height) {
        // slot = index * 2 + i: 0-1 container, 4-7 normal, 8-11 poisoned, 12-15 withered, 16-17 absorbing, 18-19 frozen
        int slot = (u - 16) / 9;
        boolean container = slot < 2;
        boolean absorbing = slot == 16 || slot == 17;
        if (container || absorbing || !DreadHearts.active()) {
            graphics.blit(texture, x, y, u, v, width, height);
            return;
        }
        boolean half = (slot & 1) != 0;
        boolean blinking = slot < 16 && (slot & 2) != 0;
        boolean hardcore = v != 0;
        graphics.blit(DreadHearts.sprite(hardcore, half, blinking), x, y, 0.0f, 0.0f, width, height, 9, 9);
    }
}
*///?}

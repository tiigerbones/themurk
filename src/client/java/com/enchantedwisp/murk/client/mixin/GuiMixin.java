package com.enchantedwisp.murk.client.mixin;

//? if fabric && <1.21 {
/*import com.enchantedwisp.murk.client.presence.VignetteOverlay;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Draws the Dread vignette before the rest of the HUD, so the hotbar and bars stay on top of it.
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void murk$renderVignette(GuiGraphicsExtractor graphics, float partialTick, CallbackInfo ci) {
        VignetteOverlay.render(graphics, partialTick);
    }
}
*///?}

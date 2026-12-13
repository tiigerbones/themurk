package com.enchantedwisp.murk.client.mixin;

//? if >=1.21 {
import com.enchantedwisp.murk.client.render.PendantRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public abstract class AvatarRenderStateMixin implements PendantRenderState {
    @Unique
    private int murk$pendant;

    @Override
    public int murk$getPendant() {
        return murk$pendant;
    }

    @Override
    public void murk$setPendant(int pendant) {
        murk$pendant = pendant;
    }
}
//?}

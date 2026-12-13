package com.enchantedwisp.murk.client.entity;

//? if >=1.21 {
import com.enchantedwisp.murk.entity.MurkStalker;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class MurkStalkerRenderState extends EntityRenderState {
    public float yRot;
    public byte anim = MurkStalker.RUN;
    // Ticks (with partial tick) since the current animation started.
    public float animTicks;
}
//?}

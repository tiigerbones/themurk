package com.enchantedwisp.murk.client.entity;

import com.enchantedwisp.murk.entity.MurkStalker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

@Environment(EnvType.CLIENT)
public class MurkStalkerRenderState extends EntityRenderState {
    public float yRot;
    public byte anim = MurkStalker.RUN;
    // Ticks (with partial tick) since the current animation started.
    public float animTicks;
}

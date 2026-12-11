package com.enchantedwisp.murk.client.entity;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class MurkStalkerRenderer extends EntityRenderer<MurkStalker> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(TheMurk.MOD_ID, "textures/entity/murk_stalker.png");
    private static final ResourceLocation EYES = new ResourceLocation(TheMurk.MOD_ID, "textures/entity/murk_stalker_eyes.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private final MurkStalkerModel model;

    public MurkStalkerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new MurkStalkerModel(MurkStalkerModel.createLayer().bakeRoot());
        this.shadowRadius = 0.5f;
    }

    @Override
    public void render(MurkStalker entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        float yRot = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float animTicks = entity.tickCount - entity.clientAnimStart + partialTick;
        float age = entity.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - yRot));
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.translate(0.0f, -1.501f, 0.0f);

        model.setAnimTicks(animTicks);
        model.setupAnim(entity, 0.0f, 0.0f, age, 0.0f, 0.0f);

        // Fades out while it vanishes.
        float alpha = entity.getAnim() == MurkStalker.VANISH
                ? Mth.clamp(1.0f - animTicks / MurkStalker.VANISH_TICKS, 0.0f, 1.0f)
                : 1.0f;
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, alpha);
        // Eyes glow even in total darkness.
        model.renderToBuffer(poseStack, buffers.getBuffer(RenderType.eyes(EYES)),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, alpha);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(MurkStalker entity) {
        return TEXTURE;
    }
}

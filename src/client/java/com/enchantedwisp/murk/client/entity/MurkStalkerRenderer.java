package com.enchantedwisp.murk.client.entity;

//? if >=1.21 {
import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import net.minecraft.client.renderer.state.CameraRenderState;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class MurkStalkerRenderer extends EntityRenderer<MurkStalker, MurkStalkerRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/murk_stalker.png");
    private static final Identifier EYES = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/murk_stalker_eyes.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private final MurkStalkerModel model;

    public MurkStalkerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new MurkStalkerModel(MurkStalkerModel.createLayer().bakeRoot());
        this.shadowRadius = 0.5f;
    }

    @Override
    public MurkStalkerRenderState createRenderState() {
        return new MurkStalkerRenderState();
    }

    @Override
    public void extractRenderState(MurkStalker entity, MurkStalkerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.anim = entity.getAnim();
        state.animTicks = entity.tickCount - entity.clientAnimStart + partialTick;
    }

    @Override
    public void submit(MurkStalkerRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        //? if >=26.1 {
        poseStack.rotateDegrees(Axis.YP, 180.0f - state.yRot);
        //?} else {
        /*poseStack.mulPose(Axis.YP.rotationDegrees(180.0f - state.yRot));
        *///?}
        poseStack.scale(-1.0f, -1.0f, 1.0f);
        poseStack.translate(0.0f, -1.501f, 0.0f);

        // Fades out while it vanishes.
        float alpha = state.anim == MurkStalker.VANISH
                ? Math.clamp(1.0f - state.animTicks / MurkStalker.VANISH_TICKS, 0.0f, 1.0f)
                : 1.0f;
        int color = ARGB.white(alpha);
        //? if >=26.1 {
        collector.submitModel(model, state, poseStack, RenderTypes.entityTranslucent(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
        // Eyes glow even in total darkness.
        collector.submitModel(model, state, poseStack, RenderTypes.eyes(EYES),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
        //?} else {
        /*collector.submitModel(model, state, poseStack, RenderTypes.entityTranslucent(TEXTURE),
                state.lightCoords, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor, null);
        // Eyes glow even in total darkness.
        collector.submitModel(model, state, poseStack, RenderTypes.eyes(EYES),
                FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor, null);
        *///?}

        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
//?} else {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.entity.MurkStalker;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class MurkStalkerRenderer extends EntityRenderer<MurkStalker> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/murk_stalker.png");
    private static final Identifier EYES = Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/murk_stalker_eyes.png");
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
                ? Math.clamp(1.0f - animTicks / MurkStalker.VANISH_TICKS, 0.0f, 1.0f)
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
    public Identifier getTextureLocation(MurkStalker entity) {
        return TEXTURE;
    }
}
*///?}

package com.enchantedwisp.murk.client.entity;

import com.enchantedwisp.murk.entity.MurkStalker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class MurkStalkerModel extends EntityModel<MurkStalkerRenderState> {
    private static final float HUNCH = 0.35f;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public MurkStalkerModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = body.getChild("head");
        this.rightArm = body.getChild("right_arm");
        this.leftArm = body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(28, 0).addBox(-4.0f, -16.0f, -2.0f, 8.0f, 16.0f, 4.0f),
                PartPose.offset(0.0f, -2.0f, 0.0f));
        body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5f, -8.0f, -3.5f, 7.0f, 8.0f, 7.0f),
                PartPose.offset(0.0f, -16.0f, 0.0f));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(24, 20).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 30.0f, 2.0f),
                PartPose.offset(-5.0f, -15.0f, 0.0f));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(32, 20).addBox(-1.0f, -1.0f, -1.0f, 2.0f, 30.0f, 2.0f),
                PartPose.offset(5.0f, -15.0f, 0.0f));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 20).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 26.0f, 3.0f),
                PartPose.offset(-2.0f, -2.0f, 0.0f));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(12, 20).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 26.0f, 3.0f),
                PartPose.offset(2.0f, -2.0f, 0.0f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(MurkStalkerRenderState state) {
        super.setupAnim(state); // resets every part to its default pose
        float age = state.ageInTicks;
        float t = state.animTicks;

        // Always hunched, head raised to keep looking ahead, a slow twitchy sway.
        body.xRot = HUNCH;
        head.xRot = -HUNCH + Mth.sin(age * 0.07f) * 0.05f;
        head.zRot = Mth.sin(age * 0.11f) * 0.08f;

        switch (state.anim) {
            case MurkStalker.RUN -> {
                float stride = age * 0.9f;
                rightLeg.xRot = Mth.sin(stride) * 1.0f;
                leftLeg.xRot = -Mth.sin(stride) * 1.0f;
                body.xRot = HUNCH + 0.25f;
                // Arms trail behind, swinging a little out of step.
                rightArm.xRot = 0.6f - Mth.sin(stride) * 0.35f;
                leftArm.xRot = 0.6f + Mth.sin(stride) * 0.35f;
                rightArm.zRot = 0.15f;
                leftArm.zRot = -0.15f;
            }
            case MurkStalker.STRIKE -> {
                float p = Math.clamp(t / MurkStalker.STRIKE_TICKS, 0.0f, 1.0f);
                rightArm.xRot = strikeArm(p);
                leftArm.xRot = strikeArm(Math.clamp(p - 0.15f, 0.0f, 1.0f));
                rightArm.zRot = 0.2f;
                leftArm.zRot = -0.2f;
                body.xRot = HUNCH + Mth.sin(p * Mth.PI) * 0.35f;
            }
            case MurkStalker.VANISH -> {
                float p = Math.clamp(t / MurkStalker.VANISH_TICKS, 0.0f, 1.0f);
                body.xRot = HUNCH + p * 0.4f;
                head.xRot = -HUNCH + p * 0.6f;
                rightArm.zRot = p * 0.5f;
                leftArm.zRot = -p * 0.5f;
            }
            default -> { }
        }
    }

    // Raise high behind the head, then rake down and forward.
    private static float strikeArm(float p) {
        if (p < 0.4f) {
            return Mth.lerp(p / 0.4f, 0.0f, -2.8f);
        }
        return Mth.lerp((p - 0.4f) / 0.6f, -2.8f, 0.5f);
    }
}

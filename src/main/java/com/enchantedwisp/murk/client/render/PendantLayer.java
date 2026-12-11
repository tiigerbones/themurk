package com.enchantedwisp.murk.client.render;

import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.compat.TrinketsCompat;
import com.enchantedwisp.murk.registry.MurkItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
// Pendant worn in the Trinkets necklace slot, drawn on the player's chest.
public class PendantLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final int NONE = 0;
    private static final int FLOWER = 1;
    private static final int SUNFLOWER = 2;

    private static final ResourceLocation FLOWER_TEXTURE =
            new ResourceLocation(TheMurk.MOD_ID, "textures/entity/pendant/flower_pendant.png");
    private static final ResourceLocation SUNFLOWER_TEXTURE =
            new ResourceLocation(TheMurk.MOD_ID, "textures/entity/pendant/sunflower_pendant.png");

    private final ModelPart flowerNecklace;
    private final ModelPart sunflowerNecklace;

    public PendantLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
        this.flowerNecklace = createFlowerLayer().bakeRoot().getChild("necklace");
        this.sunflowerNecklace = createSunflowerLayer().bakeRoot().getChild("necklace");
    }

    private static LayerDefinition createFlowerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition necklace = mesh.getRoot().addOrReplaceChild("necklace", CubeListBuilder.create(), PartPose.ZERO);

        necklace.addOrReplaceChild("green", CubeListBuilder.create()
                .texOffs(3, 2).addBox(-2.0f, -2.0f, -2.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(0, 3).addBox(0.0f, -3.0f, -2.0f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(-0.5f, 5.5f, -1.0f));

        addChain(necklace);

        necklace.addOrReplaceChild("charm1", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-0.5f, 3.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-1.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-0.5f, 5.5f, -4.0f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(-1.0f, 0.0f, 1.0f));

        necklace.addOrReplaceChild("charm2", CubeListBuilder.create()
                .texOffs(0, 8).addBox(-0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 8).addBox(0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 8).addBox(-0.5f, 3.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 8).addBox(-1.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 8).addBox(-0.5f, 5.5f, -4.0f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(1.0f, -1.0f, 1.0f));

        return LayerDefinition.create(mesh, 16, 16);
    }

    private static LayerDefinition createSunflowerLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition necklace = mesh.getRoot().addOrReplaceChild("necklace", CubeListBuilder.create(), PartPose.ZERO);

        addChain(necklace);

        necklace.addOrReplaceChild("charm1", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(0.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-0.5f, 3.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(0, 8).addBox(-1.5f, 3.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(0, 8).addBox(0.5f, 3.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-1.5f, 4.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(0, 8).addBox(-1.5f, 5.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(4, 6).addBox(-0.5f, 5.5f, -4.0f, 1.0f, 1.0f, 1.0f)
                .texOffs(0, 8).addBox(0.5f, 5.5f, -4.0f, 1.0f, 1.0f, 1.0f),
                PartPose.offset(0.0f, -1.0f, 1.0f));

        return LayerDefinition.create(mesh, 16, 16);
    }

    private static void addChain(PartDefinition necklace) {
        CubeDeformation link = new CubeDeformation(-0.25f);
        float[][] links = {
                {-3.5f, -0.25f, -3.0f}, {-3.5f, -0.75f, -2.0f}, {0.5f, -0.75f, 1.0f}, {1.5f, -0.75f, 0.0f},
                {2.5f, -0.75f, -1.0f}, {2.5f, -0.75f, -2.0f}, {-3.5f, -0.75f, -1.0f}, {-2.5f, -0.75f, 0.0f},
                {-1.5f, -0.75f, 1.0f}, {-2.75f, 0.75f, -3.0f}, {-2.0f, 1.75f, -3.0f}, {-1.25f, 2.75f, -3.0f},
                {2.5f, -0.25f, -3.0f}, {1.75f, 0.75f, -3.0f}, {1.0f, 1.75f, -3.0f}, {0.25f, 2.75f, -3.0f}
        };
        CubeListBuilder chain = CubeListBuilder.create().texOffs(0, 0);
        for (float[] l : links) {
            chain.addBox(l[0], l[1], l[2], 1.0f, 1.0f, 1.0f, link);
        }
        necklace.addOrReplaceChild("chain", chain, PartPose.ZERO);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int pendant = pendantOf(player);
        if (pendant == NONE || player.isInvisible()) {
            return;
        }
        boolean sunflower = pendant == SUNFLOWER;
        ResourceLocation texture = sunflower ? SUNFLOWER_TEXTURE : FLOWER_TEXTURE;
        ModelPart necklace = sunflower ? sunflowerNecklace : flowerNecklace;
        poseStack.pushPose();
        getParentModel().body.translateAndRotate(poseStack);
        necklace.render(poseStack, buffers.getBuffer(RenderType.entityCutout(texture)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private static int pendantOf(Player player) {
        if (!TrinketsCompat.isLoaded()) {
            return NONE;
        }
        ItemStack worn = TrinketsCompat.find(player,
                stack -> stack.is(MurkItems.SUNFLOWER_PENDANT) || stack.is(MurkItems.FLOWER_PENDANT));
        if (worn.isEmpty()) {
            return NONE;
        }
        return worn.is(MurkItems.SUNFLOWER_PENDANT) ? SUNFLOWER : FLOWER;
    }
}

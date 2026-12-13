package com.enchantedwisp.murk.client.render;

//? if forge {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.item.CrownItem;
import com.enchantedwisp.murk.registry.MurkItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

// Forge 1.20.1: draws a worn flower / sunflower crown on players with the humanoid armor texture layout
// (Fabric uses CrownRenderer through Fabric API's ArmorRenderer instead).
public class CrownLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Identifier FLOWER_TEXTURE =
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/equipment/humanoid/flower_crown.png");
    private static final Identifier SUNFLOWER_TEXTURE =
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/equipment/humanoid/sunflower_crown.png");

    private HumanoidModel<AbstractClientPlayer> model;

    public CrownLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(stack.getItem() instanceof CrownItem)) {
            return;
        }
        if (model == null) {
            model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        }
        // The parent is the wearer's own model: copy its pose, never change it.
        getParentModel().copyPropertiesTo(model);
        model.setAllVisible(false);
        model.head.visible = true;
        model.hat.visible = true;

        Identifier texture = stack.is(MurkItems.SUNFLOWER_CROWN) ? SUNFLOWER_TEXTURE : FLOWER_TEXTURE;
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(texture), false, stack.hasFoil());
        model.renderToBuffer(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
    }
}
*///?}

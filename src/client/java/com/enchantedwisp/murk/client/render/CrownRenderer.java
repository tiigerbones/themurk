package com.enchantedwisp.murk.client.render;

//? if fabric && <1.21 {
/*import com.enchantedwisp.murk.TheMurk;
import com.enchantedwisp.murk.registry.MurkItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

// Draws a worn flower / sunflower crown with the humanoid armor texture layout (64x32, head part only).
@Environment(EnvType.CLIENT)
public class CrownRenderer implements ArmorRenderer {
    private static final Identifier FLOWER_TEXTURE =
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/equipment/humanoid/flower_crown.png");
    private static final Identifier SUNFLOWER_TEXTURE =
            Identifier.fromNamespaceAndPath(TheMurk.MOD_ID, "textures/entity/equipment/humanoid/sunflower_crown.png");

    private HumanoidModel<LivingEntity> model;

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, ItemStack stack, LivingEntity entity,
                       EquipmentSlot slot, int light, HumanoidModel<LivingEntity> contextModel) {
        if (slot != EquipmentSlot.HEAD) {
            return;
        }
        if (model == null) {
            model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
        }
        // contextModel is the wearer's own model: copy its pose, never change it.
        contextModel.copyPropertiesTo(model);
        model.setAllVisible(false);
        model.head.visible = true;
        model.hat.visible = true;

        Identifier texture = stack.is(MurkItems.SUNFLOWER_CROWN) ? SUNFLOWER_TEXTURE : FLOWER_TEXTURE;
        ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, model, texture);
    }
}
*///?}

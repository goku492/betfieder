package com.betfiender.nutria.client;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dibuja en el hocico el regalo que lleva la nutria. */
public class NutriaGiftLayer extends RenderLayer<NutriaRosaEntity, NutriaRosaModel> {
    private final ItemInHandRenderer itemRenderer;

    public NutriaGiftLayer(RenderLayerParent<NutriaRosaEntity, NutriaRosaModel> parent, ItemInHandRenderer itemRenderer) {
        super(parent);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, NutriaRosaEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack stack = entity.getMainHandItem();
        if (stack.isEmpty()) return;
        pose.pushPose();
        getParentModel().translateToMouth(pose);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        itemRenderer.renderItem(entity, stack, ItemDisplayContext.GROUND, false, pose, buffer, light);
        pose.popPose();
    }
}

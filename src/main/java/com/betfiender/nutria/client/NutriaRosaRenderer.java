package com.betfiender.nutria.client;

import com.betfiender.nutria.BetfienderMod;
import com.betfiender.nutria.entity.NutriaRosaEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NutriaRosaRenderer extends MobRenderer<NutriaRosaEntity, NutriaRosaModel> {
    private static final ResourceLocation TEXTURE = BetfienderMod.id("textures/entity/nutria_rosa.png");
    private static final ResourceLocation SLEEPING = BetfienderMod.id("textures/entity/nutria_rosa_dormida.png");

    public NutriaRosaRenderer(EntityRendererProvider.Context context) {
        super(context, new NutriaRosaModel(context.bakeLayer(ClientSetup.NUTRIA_LAYER)), 0.4F);
        addLayer(new NutriaGiftLayer(this, context.getItemInHandRenderer()));
    }

    @Override
    public ResourceLocation getTextureLocation(NutriaRosaEntity entity) {
        return entity.isNutriaSleeping() ? SLEEPING : TEXTURE;
    }

    @Override
    protected void scale(NutriaRosaEntity entity, PoseStack pose, float partialTick) {
        if (entity.isBaby()) {
            pose.scale(0.6F, 0.6F, 0.6F);
        }
    }
}

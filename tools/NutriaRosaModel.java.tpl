package com.betfiender.nutria.client;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Geometría generada por tools/generar_recursos.py; la lógica de animación está en la plantilla .tpl */
public class NutriaRosaModel extends HierarchicalModel<NutriaRosaEntity> {
    private final ModelPart root;
    private final ModelPart otter;
    private final ModelPart head;

    public NutriaRosaModel(ModelPart root) {
        this.root = root;
        this.otter = root.getChild("otter");
        this.head = otter.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

@@PARTS@@

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(NutriaRosaEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        root().getAllParts().forEach(ModelPart::resetPose);

        if (entity.isNutriaSleeping()) {
            animate(entity.sleepState, NutriaRosaAnimations.SLEEP, ageInTicks);
            return;
        }

        head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * Mth.DEG_TO_RAD;

        if (entity.isInWater()) {
            animateWalk(NutriaRosaAnimations.SWIM, limbSwing, limbSwingAmount, 4.0F, 8.0F);
            animate(entity.floatState, NutriaRosaAnimations.FLOAT_ON_BACK, ageInTicks);
        } else {
            animateWalk(entity.isRunning() ? NutriaRosaAnimations.RUN : NutriaRosaAnimations.WALK,
                    limbSwing, limbSwingAmount, 2.0F, 3.0F);
        }

        animate(entity.sitState, NutriaRosaAnimations.SIT, ageInTicks);
        animate(entity.idleState, NutriaRosaAnimations.IDLE, ageInTicks);
        animate(entity.attackState, NutriaRosaAnimations.ATTACK, ageInTicks);
    }

    /** Coloca el origen de dibujo en el hocico, para mostrar el regalo que lleva. */
    public void translateToMouth(com.mojang.blaze3d.vertex.PoseStack pose) {
        otter.translateAndRotate(pose);
        head.translateAndRotate(pose);
        pose.translate(0.0F, 2.5F / 16.0F, -7.5F / 16.0F);
    }
}

package com.betfiender.nutria.client;

import com.betfiender.nutria.BetfienderMod;
import com.betfiender.nutria.registry.ModEntities;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BetfienderMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final ModelLayerLocation NUTRIA_LAYER =
            new ModelLayerLocation(BetfienderMod.id("nutria_rosa"), "main");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NUTRIA_LAYER, NutriaRosaModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NUTRIA_ROSA.get(), NutriaRosaRenderer::new);
    }

    private ClientSetup() {}
}

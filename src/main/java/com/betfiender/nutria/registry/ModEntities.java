package com.betfiender.nutria.registry;

import com.betfiender.nutria.BetfienderMod;
import com.betfiender.nutria.entity.NutriaRosaEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, BetfienderMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<NutriaRosaEntity>> NUTRIA_ROSA =
            ENTITIES.register("nutria_rosa", () -> EntityType.Builder
                    .of(NutriaRosaEntity::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.6F)
                    .eyeHeight(0.45F)
                    .clientTrackingRange(10)
                    .build("nutria_rosa"));

    private ModEntities() {}
}

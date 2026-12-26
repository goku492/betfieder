package com.betfiender.nutria;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import com.betfiender.nutria.registry.ModCreativeTabs;
import com.betfiender.nutria.registry.ModEntities;
import com.betfiender.nutria.registry.ModItems;
import com.betfiender.nutria.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(BetfienderMod.MOD_ID)
public class BetfienderMod {
    public static final String MOD_ID = "betfiender";

    public BetfienderMod(IEventBus modBus) {
        ModSounds.SOUNDS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::registerSpawnPlacements);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.NUTRIA_ROSA.get(), NutriaRosaEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.NUTRIA_ROSA.get(), SpawnPlacementTypes.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, NutriaRosaEntity::checkNutriaSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}

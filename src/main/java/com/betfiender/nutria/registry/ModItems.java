package com.betfiender.nutria.registry;

import com.betfiender.nutria.BetfienderMod;
import com.betfiender.nutria.item.ConchaRosaItem;
import com.betfiender.nutria.item.SilbatoNutriaItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BetfienderMod.MOD_ID);

    public static final DeferredItem<Item> GOLOSINA_PESCADO =
            ITEMS.registerSimpleItem("golosina_pescado", new Item.Properties());

    public static final DeferredItem<ConchaRosaItem> CONCHA_ROSA =
            ITEMS.register("concha_rosa", () -> new ConchaRosaItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<SilbatoNutriaItem> SILBATO_NUTRIA =
            ITEMS.register("silbato_nutria", () -> new SilbatoNutriaItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<DeferredSpawnEggItem> NUTRIA_SPAWN_EGG =
            ITEMS.register("nutria_rosa_spawn_egg", () -> new DeferredSpawnEggItem(
                    ModEntities.NUTRIA_ROSA, 0xF68FBE, 0xFFD6E6, new Item.Properties()));

    private ModItems() {}
}

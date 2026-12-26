package com.betfiender.nutria.registry;

import com.betfiender.nutria.BetfienderMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BetfienderMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BETFIENDER =
            TABS.register("betfiender", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.betfiender"))
                    .icon(() -> new ItemStack(ModItems.CONCHA_ROSA.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.NUTRIA_SPAWN_EGG.get());
                        output.accept(ModItems.GOLOSINA_PESCADO.get());
                        output.accept(ModItems.CONCHA_ROSA.get());
                        output.accept(ModItems.SILBATO_NUTRIA.get());
                    })
                    .build());

    private ModCreativeTabs() {}
}

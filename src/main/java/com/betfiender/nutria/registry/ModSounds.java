package com.betfiender.nutria.registry;

import com.betfiender.nutria.BetfienderMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, BetfienderMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> AMBIENT = sound("entity.nutria_rosa.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> HURT = sound("entity.nutria_rosa.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> DEATH = sound("entity.nutria_rosa.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SLEEP = sound("entity.nutria_rosa.sleep");
    public static final DeferredHolder<SoundEvent, SoundEvent> EAT = sound("entity.nutria_rosa.eat");
    public static final DeferredHolder<SoundEvent, SoundEvent> ATTACK = sound("entity.nutria_rosa.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE = sound("item.silbato_nutria.use");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(BetfienderMod.id(name)));
    }

    private ModSounds() {}
}

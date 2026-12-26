package com.betfiender.nutria.item;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import com.betfiender.nutria.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** Llama a todas tus nutrias en un radio de 64 bloques. */
public class SilbatoNutriaItem extends Item {
    public SilbatoNutriaItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(player, player.blockPosition(), ModSounds.WHISTLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        if (!level.isClientSide) {
            List<NutriaRosaEntity> mine = level.getEntitiesOfClass(NutriaRosaEntity.class,
                    player.getBoundingBox().inflate(64), nutria -> nutria.isTame() && nutria.isOwnedBy(player));
            for (NutriaRosaEntity nutria : mine) {
                nutria.setOrderedToSit(false);
                nutria.setNutriaSleeping(false);
                if (nutria.distanceToSqr(player) > 144) {
                    nutria.teleportTo(player.getX(), player.getY(), player.getZ());
                } else {
                    nutria.getNavigation().moveTo(player, 1.4);
                }
            }
            player.displayClientMessage(Component.translatable("message.betfiender.silbato", mine.size()), true);
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

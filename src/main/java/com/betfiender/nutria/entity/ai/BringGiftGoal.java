package com.betfiender.nutria.entity.ai;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import com.betfiender.nutria.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.EnumSet;

/** Comportamiento único: pesca un regalo mientras nada y se lo lleva a su dueño. */
public class BringGiftGoal extends Goal {
    private final NutriaRosaEntity nutria;
    private int ticks;

    public BringGiftGoal(NutriaRosaEntity nutria) {
        this.nutria = nutria;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean ownerAvailable() {
        LivingEntity owner = nutria.getOwner();
        return nutria.isTame() && !nutria.isOrderedToSit() && owner != null && owner.isAlive()
                && nutria.distanceToSqr(owner) < 576.0;
    }

    private boolean holding() {
        return !nutria.getMainHandItem().isEmpty();
    }

    @Override
    public boolean canUse() {
        return nutria.giftCooldown <= 0 && ownerAvailable() && nutria.getTarget() == null
                && (holding() || nutria.isInWater());
    }

    @Override
    public boolean canContinueToUse() {
        return holding() && ownerAvailable() && ticks < 400;
    }

    @Override
    public void start() {
        ticks = 0;
        if (!holding()) {
            nutria.setItemSlot(EquipmentSlot.MAINHAND, randomGift());
            nutria.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        }
    }

    private ItemStack randomGift() {
        int roll = nutria.getRandom().nextInt(100);
        if (roll < 45) return new ItemStack(Items.COD);
        if (roll < 70) return new ItemStack(Items.SALMON);
        if (roll < 80) return new ItemStack(Items.TROPICAL_FISH);
        return new ItemStack(ModItems.CONCHA_ROSA.get());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        ticks++;
        LivingEntity owner = nutria.getOwner();
        if (owner == null) return;
        nutria.getLookControl().setLookAt(owner);
        if (ticks % 10 == 1) {
            nutria.getNavigation().moveTo(owner, 1.2);
        }
        if (nutria.distanceToSqr(owner) < 6.25) {
            nutria.spawnAtLocation(nutria.getMainHandItem().copy());
            nutria.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            nutria.giftCooldown = 6000 + nutria.getRandom().nextInt(6000);
        }
    }

    @Override
    public void stop() {
        nutria.getNavigation().stop();
        if (holding()) {
            nutria.giftCooldown = 200; // lo intentará más tarde
        }
    }
}

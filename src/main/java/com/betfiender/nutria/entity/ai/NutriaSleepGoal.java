package com.betfiender.nutria.entity.ai;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Duerme de noche, en tierra o flotando. */
public class NutriaSleepGoal extends Goal {
    private final NutriaRosaEntity nutria;

    public NutriaSleepGoal(NutriaRosaEntity nutria) {
        this.nutria = nutria;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private boolean canRest() {
        if (nutria.level().isDay() || nutria.hurtTime > 0 || nutria.getTarget() != null || nutria.isOnFire()) {
            return false;
        }
        if (nutria.isTame() && !nutria.isOrderedToSit()) {
            LivingEntity owner = nutria.getOwner();
            return owner != null && nutria.distanceToSqr(owner) < 100.0;
        }
        return true;
    }

    @Override
    public boolean canUse() {
        return (nutria.onGround() || nutria.isInWater()) && canRest()
                && nutria.getRandom().nextInt(reducedTickDelay(100)) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return canRest();
    }

    @Override
    public void start() {
        nutria.getNavigation().stop();
        nutria.setNutriaSleeping(true);
    }

    @Override
    public void stop() {
        nutria.setNutriaSleeping(false);
    }
}

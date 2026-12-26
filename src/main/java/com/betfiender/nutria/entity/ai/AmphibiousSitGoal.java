package com.betfiender.nutria.entity.ai;

import com.betfiender.nutria.entity.NutriaRosaEntity;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;

/** Igual que sentarse, pero también funciona en el agua (la nutria se queda flotando). */
public class AmphibiousSitGoal extends SitWhenOrderedToGoal {
    private final NutriaRosaEntity nutria;

    public AmphibiousSitGoal(NutriaRosaEntity nutria) {
        super(nutria);
        this.nutria = nutria;
    }

    @Override
    public boolean canUse() {
        return nutria.isTame() && nutria.isOrderedToSit();
    }
}

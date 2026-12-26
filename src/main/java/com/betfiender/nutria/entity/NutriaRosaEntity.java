package com.betfiender.nutria.entity;

import com.betfiender.nutria.BetfienderMod;
import com.betfiender.nutria.entity.ai.AmphibiousSitGoal;
import com.betfiender.nutria.entity.ai.BringGiftGoal;
import com.betfiender.nutria.entity.ai.NutriaSleepGoal;
import com.betfiender.nutria.registry.ModEntities;
import com.betfiender.nutria.registry.ModItems;
import com.betfiender.nutria.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public class NutriaRosaEntity extends TamableAnimal {
    public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, BetfienderMod.id("comida_nutria"));

    private static final EntityDataAccessor<Boolean> SLEEPING =
            SynchedEntityData.defineId(NutriaRosaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> RUNNING =
            SynchedEntityData.defineId(NutriaRosaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final byte ATTACK_EVENT = 4;

    // Estados de animación (solo se usan en el cliente)
    public final AnimationState sleepState = new AnimationState();
    public final AnimationState sitState = new AnimationState();
    public final AnimationState floatState = new AnimationState();
    public final AnimationState idleState = new AnimationState();
    public final AnimationState attackState = new AnimationState();
    private int idleAnimationTicks;

    /** Ticks que faltan para que pueda traer otro regalo. */
    public int giftCooldown = 2400;

    public NutriaRosaEntity(EntityType<? extends NutriaRosaEntity> type, Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, 0.0F);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 1.0F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 20);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.FOLLOW_RANGE, 20.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new PanicGoal(this, 1.6) {
            @Override
            public boolean canUse() {
                return !isTame() && super.canUse();
            }
        });
        goalSelector.addGoal(2, new NutriaSleepGoal(this));
        goalSelector.addGoal(3, new AmphibiousSitGoal(this));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.4, true));
        goalSelector.addGoal(5, new BringGiftGoal(this));
        goalSelector.addGoal(6, new BreedGoal(this, 1.0));
        goalSelector.addGoal(7, new TemptGoal(this, 1.2, stack -> stack.is(FOOD), false));
        goalSelector.addGoal(8, new FollowOwnerGoal(this, 1.35, 6.0F, 2.0F));
        goalSelector.addGoal(9, new FollowParentGoal(this, 1.2));
        goalSelector.addGoal(10, new TryFindWaterGoal(this) {
            @Override
            public boolean canUse() {
                return !isTame() && random.nextInt(300) == 0 && super.canUse();
            }
        });
        goalSelector.addGoal(11, new RandomSwimmingGoal(this, 1.0, 40) {
            @Override
            public boolean canUse() {
                return isInWater() && super.canUse();
            }
        });
        goalSelector.addGoal(12, new RandomStrollGoal(this, 1.0) {
            @Override
            public boolean canUse() {
                return !isInWater() && super.canUse();
            }
        });
        goalSelector.addGoal(13, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(14, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // Las nutrias salvajes pescan de vez en cuando
        targetSelector.addGoal(4, new NonTameRandomTargetGoal<>(this, AbstractFish.class, false, null) {
            @Override
            public boolean canUse() {
                return random.nextInt(40) == 0 && super.canUse();
            }
        });
    }

    // ---------------------------------------------------------------- Datos

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SLEEPING, false);
        builder.define(RUNNING, false);
    }

    public boolean isNutriaSleeping() {
        return entityData.get(SLEEPING);
    }

    public void setNutriaSleeping(boolean sleeping) {
        entityData.set(SLEEPING, sleeping);
    }

    public boolean isRunning() {
        return entityData.get(RUNNING);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GiftCooldown", giftCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GiftCooldown")) {
            giftCooldown = tag.getInt("GiftCooldown");
        }
    }

    // ---------------------------------------------------------------- Tick

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            updateAnimationStates();
        } else if (giftCooldown > 0) {
            giftCooldown--;
        }
    }

    private void updateAnimationStates() {
        boolean sleeping = isNutriaSleeping();
        boolean still = walkAnimation.speed() < 0.15F;
        boolean sitting = isInSittingPose() && !sleeping && !isInWater();

        sleepState.animateWhen(sleeping, tickCount);
        sitState.animateWhen(sitting, tickCount);
        floatState.animateWhen(isInWater() && still && !sleeping, tickCount);

        // Acicalarse: aparece al azar cuando está quieta en tierra
        if (idleAnimationTicks > 0) {
            idleAnimationTicks--;
        } else if (still && !isInWater() && !sleeping && random.nextInt(200) == 0) {
            idleAnimationTicks = 40;
        }
        idleState.animateWhen(idleAnimationTicks > 0 && still && !isInWater() && !sleeping, tickCount);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        entityData.set(RUNNING, getMoveControl().hasWanted() && getMoveControl().getSpeedModifier() >= 1.3);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(getSpeed(), travelVector);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    // ---------------------------------------------------------------- Domesticación y cría

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOOD);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!isTame()) {
            if (isFood(stack) && !isBaby()) {
                if (!level().isClientSide) {
                    boolean treat = stack.is(ModItems.GOLOSINA_PESCADO.get());
                    usePlayerItem(player, hand, stack);
                    playSound(ModSounds.EAT.get(), 1.0F, getVoicePitch());
                    boolean success = treat ? random.nextInt(4) != 0 : random.nextInt(3) == 0;
                    if (success && !EventHooks.onAnimalTame(this, player)) {
                        tame(player);
                        navigation.stop();
                        setTarget(null);
                        setOrderedToSit(true);
                        level().broadcastEntityEvent(this, (byte) 7); // corazones
                    } else {
                        level().broadcastEntityEvent(this, (byte) 6); // humo
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        } else if (isOwnedBy(player)) {
            if (isFood(stack) && getHealth() < getMaxHealth()) {
                if (!level().isClientSide) {
                    usePlayerItem(player, hand, stack);
                    playSound(ModSounds.EAT.get(), 1.0F, getVoicePitch());
                    heal(6.0F);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            InteractionResult result = super.mobInteract(player, hand); // cría y crecimiento
            if (result.consumesAction()) {
                return result;
            }
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                setNutriaSleeping(false);
                jumping = false;
                navigation.stop();
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void applyTamingSideEffects() {
        if (isTame()) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(24.0);
            setHealth(24.0F);
        } else {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(14.0);
        }
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        NutriaRosaEntity baby = ModEntities.NUTRIA_ROSA.get().create(level);
        if (baby != null && isTame()) {
            baby.setOwnerUUID(getOwnerUUID());
            baby.setTame(true, true);
        }
        return baby;
    }

    // ---------------------------------------------------------------- Combate

    @Override
    public boolean doHurtTarget(Entity target) {
        level().broadcastEntityEvent(this, ATTACK_EVENT);
        playSound(ModSounds.ATTACK.get(), 1.0F, getVoicePitch());
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof AbstractFish) {
            heal(2.0F);
            playSound(ModSounds.EAT.get(), 1.0F, getVoicePitch());
        }
        return hurt;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == ATTACK_EVENT) {
            attackState.start(tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        if (target instanceof Creeper || target instanceof Ghast || target instanceof ArmorStand) {
            return false;
        }
        if (target instanceof TamableAnimal pet && pet.isTame() && pet.getOwner() == owner) {
            return false;
        }
        return !(target instanceof Player victim && owner instanceof Player attacker && !attacker.canHarmPlayer(victim));
    }

    // ---------------------------------------------------------------- Sonidos

    @Override
    protected SoundEvent getAmbientSound() {
        return isNutriaSleeping() ? ModSounds.SLEEP.get() : ModSounds.AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DEATH.get();
    }

    // ---------------------------------------------------------------- Aparición natural

    public static boolean checkNutriaSpawnRules(EntityType<NutriaRosaEntity> type, LevelAccessor level,
                                                MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos, 0) <= 8) {
            return false;
        }
        // En el agua o justo en la superficie
        if (level.getFluidState(pos).is(FluidTags.WATER) || level.getFluidState(pos.below()).is(FluidTags.WATER)) {
            return pos.getY() <= level.getSeaLevel() + 40;
        }
        // En la orilla: suelo natural y agua cerca
        boolean ground = level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON)
                || level.getBlockState(pos.below()).is(BlockTags.SAND);
        if (!ground) {
            return false;
        }
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 0, 5))) {
            if (level.getFluidState(near).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    /** Permite aparecer dentro del agua (por defecto los animales no pueden). */
    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.getFluidState(pos).is(FluidTags.WATER) ? 10.0F : Math.max(0.0F, super.getWalkTargetValue(pos, level));
    }
}

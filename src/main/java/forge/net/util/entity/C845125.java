package net.madness.entity;

import com.google.common.base.Predicate;
import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.damagesource.C840694;
import net.madness.entity.ai.object.C848610;
import net.madness.event.C843086;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.MoveControl.Operation;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class C845125 extends C843285 {
   private static final EntityDataAccessor DATA_FLAGS_ID;
   private static final EntityDataAccessor Type;
   private boolean hasLimitedLife;
   private int limitedLifeTicks;
   private static final Predicate CREATURE_;
   private Mob owner;
   @Nullable
   private BlockPos boundOrigin;
   private int landTime;
   private int GoHomeTime;
   private int idleTimer;

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new C843153());
      this.goalSelector.addGoal(4, new C846496());
      this.goalSelector.addGoal(8, new MoveRandomHornetGoal());
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, CREATURE_));
   }

   public Component getName() {
      switch (this.getHornetType()) {
         case 2 -> {
            return Component.translatable("entity.madness.hornet2");
         }
         case 3 -> {
            return Component.translatable("entity.madness.hornet3");
         }
         default -> {
            return Component.translatable("entity.madness.hornet");
         }
      }
   }

   public int getHornetType() {
      return (Integer)this.entityData.get(Type);
   }

   public C848610 enemytype() {
      return C848610.INSECT;
   }

   public C845125(EntityType p_i50190_1_, Level p_i50190_2_) {
      super(p_i50190_1_, p_i50190_2_);
      this.moveControl = new HornetMoveControl(this);
      if (this.level().isClientSide && Minecraft.getInstance().getSoundManager() != null) {
      }

      this.xpReward = 3;
   }

   public void move(MoverType p_213315_1_, Vec3 p_213315_2_) {
      super.move(p_213315_1_, p_213315_2_);
      this.checkInsideBlocks();
   }

   public void setRetrun(int Time) {
      this.GoHomeTime = Time;
   }

   private int getRetrun() {
      return this.GoHomeTime;
   }

   public void tick() {
      super.tick();
      this.setNoGravity(true);
      if (!this.level().isClientSide) {
         ++this.idleTimer;
         if (this.getRetrun() < this.idleTimer && this.owner != null) {
            this.setAttackTarget(this.owner);
         }

         if (!this.level().isDay() && this.owner != null) {
            this.setAttackTarget(this.owner);
         }
      }

      if (!this.level().isClientSide) {
         if (this.isOnFire()) {
            this.hurt(this.level().damageSources().inFire(), 1.0F);
         }

         if (this.getAttackTarget() != null) {
            if (this.onGround()) {
               ++this.landTime;
            } else if (this.getDeltaMovement().z < (double)0.0F && this.getDeltaMovement().z > (double)0.0F) {
               if (this.getDeltaMovement().x < (double)0.0F && this.getDeltaMovement().x > (double)0.0F) {
                  ++this.landTime;
               }
            } else {
               this.landTime = 0;
            }

            if (this.landTime > 100 && !this.hasGlowingTag() && !this.isNoAi()) {
               C845125 hornet = new C845125((EntityType)C843086.HORNET.get(), this.level());
               hornet.setPos(this.getX(), this.getY(), this.getZ());
               hornet.setAttackTarget(this.getAttackTarget());
               hornet.setRevengeTarget(this.getRevengeTarget());
               hornet.setHealth(this.getHealth());
               hornet.m_601848_(this.getHealth());
               hornet.setRetrun(this.getRetrun());
               hornet.idleTimer = this.idleTimer;
               if (this.owner != null) {
                  hornet.setOwner(this.getOwner());
               }

               hornet.entityData.set(Type, this.getHornetType());
               this.level().addFreshEntity(hornet);
               this.hurt(this.level.damageSources().fellOutOfWorld(), 1.0F);
               this.setHealth(0.0F);
               this.m_601848_(0.0F);
               this.setOut(RemovalReason.DISCARDED);
            }
         }
      }

   }

   public boolean hurt(DamageSource source, float amount) {
      Entity entity = source.getEntity();
      if (entity instanceof LivingEntity && !this.level().isClientSide && this.getOwner() != null) {
         this.getOwner().setTarget((LivingEntity)entity);
         this.getOwner().setLastHurtByMob((LivingEntity)entity);
      }

      if (!this.level().isClientSide) {
      }

      return super.hurt(source, amount);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)14.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)40.0F).add(Attributes.ATTACK_DAMAGE, (double)4.0F);
   }

   public MobType getMobType() {
      return MobType.ARTHROPOD;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      Random rand = new Random();
      this.entityData.define(DATA_FLAGS_ID, (byte)0);
      this.entityData.define(Type, rand.nextInt(4));
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      if (p_70037_1_.contains("BoundX")) {
         this.boundOrigin = new BlockPos(p_70037_1_.getInt("BoundX"), p_70037_1_.getInt("BoundY"), p_70037_1_.getInt("BoundZ"));
      }

      if (p_70037_1_.contains("LifeTicks")) {
         this.setLimitedLife(p_70037_1_.getInt("LifeTicks"));
      }

   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      if (this.boundOrigin != null) {
         p_213281_1_.putInt("BoundX", this.boundOrigin.getX());
         p_213281_1_.putInt("BoundY", this.boundOrigin.getY());
         p_213281_1_.putInt("BoundZ", this.boundOrigin.getZ());
      }

      if (this.hasLimitedLife) {
         p_213281_1_.putInt("LifeTicks", this.limitedLifeTicks);
      }

   }

   public Mob getOwner() {
      return this.owner;
   }

   @Nullable
   public BlockPos getBoundOrigin() {
      return this.boundOrigin;
   }

   public void setBoundOrigin(@Nullable BlockPos p_190651_1_) {
      this.boundOrigin = p_190651_1_;
   }

   private boolean getEntityHornetFlag(int p_190656_1_) {
      int i = (Byte)this.entityData.get(DATA_FLAGS_ID);
      return (i & p_190656_1_) != 0;
   }

   private void setEntityHornetFlag(int p_190660_1_, boolean p_190660_2_) {
      int i = (Byte)this.entityData.get(DATA_FLAGS_ID);
      if (p_190660_2_) {
         i |= p_190660_1_;
      } else {
         i &= ~p_190660_1_;
      }

      this.entityData.set(DATA_FLAGS_ID, (byte)(i & 255));
   }

   public boolean isCharging() {
      return this.getEntityHornetFlag(1);
   }

   public void setIsCharging(boolean p_190648_1_) {
      this.setEntityHornetFlag(1, p_190648_1_);
   }

   public void setOwner(Mob p_190658_1_) {
      this.owner = p_190658_1_;
   }

   public void setLimitedLife(int p_190653_1_) {
      this.hasLimitedLife = true;
      this.limitedLifeTicks = p_190653_1_;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.VEX_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource p_184601_1_) {
      return SoundEvents.VEX_HURT;
   }

   static {
      DATA_FLAGS_ID = SynchedEntityData.defineId(C843285.class, EntityDataSerializers.BYTE);
      Type = SynchedEntityData.defineId(C843285.class, EntityDataSerializers.INT);
      CREATURE_ = new Predicate() {
         public boolean apply(@Nullable LivingEntity p_apply_1_) {
            return (p_apply_1_ instanceof Player || p_apply_1_ instanceof Villager || p_apply_1_ instanceof AbstractGolem || p_apply_1_ instanceof AmbientCreature || p_apply_1_ instanceof Player) && !(p_apply_1_ instanceof C845125) && !(p_apply_1_ instanceof C842217) && p_apply_1_.attackable();
         }
      };
   }

   class C843153 extends Goal {
      public C843153() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (C845125.this.getTarget() != null && !C845125.this.getMoveControl().hasWanted() && C845125.this.rand.nextInt(7) == 0) {
            return C845125.this.distanceToSqr(C845125.this.getTarget()) > (double)4.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return C845125.this.getMoveControl().hasWanted() && C845125.this.isCharging() && C845125.this.getTarget() != null && C845125.this.getTarget() == C845125.this.owner && C845125.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity livingentity = C845125.this.getTarget();
         Vec3 vector3d = livingentity.getEyePosition(1.0F);
         C845125.this.moveControl.setWantedPosition(vector3d.x, vector3d.y, vector3d.z, (double)1.0F);
         C845125.this.setIsCharging(true);
         C845125.this.playSound(SoundEvents.VEX_CHARGE, 1.0F, 1.0F);
      }

      public void stop() {
         C845125.this.setIsCharging(false);
      }

      public void tick() {
         LivingEntity livingentity = C845125.this.owner;
         if (livingentity != null) {
            if (C845125.this.distanceTo(livingentity) < 3.0F) {
               C845125.this.getAttackTarget().heal(1.0F);
               C845125.this.setHealth(0.0F);
               C845125.this.m_601848_(0.0F);
               C845125.this.setOut(RemovalReason.DISCARDED);
            } else {
               double d0 = C845125.this.distanceToSqr(livingentity);
               if (d0 < (double)9.0F) {
                  Vec3 vector3d = livingentity.getEyePosition(1.0F);
                  C845125.this.moveControl.setWantedPosition(vector3d.x, vector3d.y, vector3d.z, (double)1.0F);
               }
            }

         }
      }
   }

   class C846496 extends Goal {
      public C846496() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (C845125.this.getTarget() != null && !C845125.this.getMoveControl().hasWanted() && C845125.this.rand.nextInt(7) == 0) {
            return C845125.this.distanceToSqr(C845125.this.getTarget()) > (double)4.0F;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return C845125.this.getMoveControl().hasWanted() && C845125.this.isCharging() && C845125.this.getTarget() != null && C845125.this.getTarget() != C845125.this.owner && C845125.this.getTarget().isAlive();
      }

      public void start() {
         LivingEntity livingentity = C845125.this.getTarget();
         Vec3 vector3d = livingentity.getEyePosition(1.0F);
         C845125.this.moveControl.setWantedPosition(vector3d.x, vector3d.y, vector3d.z, (double)1.0F);
         C845125.this.setIsCharging(true);
         C845125.this.playSound(SoundEvents.VEX_CHARGE, 1.0F, 1.0F);
      }

      public void stop() {
         C845125.this.setIsCharging(false);
      }

      public void tick() {
         LivingEntity livingentity = C845125.this.getTarget();
         if (livingentity != null) {
            if (livingentity == C845125.this.owner && C845125.this.distanceTo(livingentity) < 3.0F) {
               C845125.this.getAttackTarget().heal(1.0F);
               C845125.this.setHealth(0.0F);
               C845125.this.m_601848_(0.0F);
               C845125.this.setOut(RemovalReason.DISCARDED);
            }

            if (C845125.this.getBoundingBox().intersects(livingentity.getBoundingBox())) {
               livingentity.hurt(C840694.stingDamage(C845125.this), livingentity.getMaxHealth() / 2.0F);
               livingentity.addEffect(new MobEffectInstance(MobEffects.POISON, 300, 15));
               C845125.this.doHurtTarget(livingentity);
            } else {
               double d0 = C845125.this.distanceToSqr(livingentity);
               if (d0 < (double)9.0F) {
                  Vec3 vector3d = livingentity.getEyePosition(1.0F);
                  C845125.this.moveControl.setWantedPosition(vector3d.x, vector3d.y, vector3d.z, (double)1.0F);
               }
            }

         }
      }
   }

   class C847606 extends TargetGoal {
      private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

      public C847606(PathfinderMob p_34056_) {
         super(p_34056_, false);
      }

      public boolean canUse() {
         return C845125.this.owner != null && C845125.this.owner.getTarget() != null && this.canAttack(C845125.this.owner.getTarget(), this.copyOwnerTargeting);
      }

      public void start() {
         C845125.this.setTarget(C845125.this.owner.getTarget());
         super.start();
      }
   }

   class HornetMoveControl extends MoveControl {
      public HornetMoveControl(C845125 p_34062_) {
         super(p_34062_);
      }

      public void tick() {
         if (this.operation == Operation.MOVE_TO) {
            Vec3 vec3 = new Vec3(this.wantedX - C845125.this.getX(), this.wantedY - C845125.this.getY(), this.wantedZ - C845125.this.getZ());
            double d0 = vec3.length();
            if (d0 < C845125.this.getBoundingBox().getSize()) {
               this.operation = Operation.WAIT;
               C845125.this.setDeltaMovement(C845125.this.getDeltaMovement().scale((double)0.5F));
            } else {
               C845125.this.setDeltaMovement(C845125.this.getDeltaMovement().add(vec3.scale(this.speedModifier * 0.05 / d0)));
               if (C845125.this.getTarget() == null) {
                  Vec3 vec31 = C845125.this.getDeltaMovement();
                  C845125.this.setYRot(-((float)Mth.atan2(vec31.x, vec31.z)) * (180F / (float)Math.PI));
                  C845125.this.yBodyRot = C845125.this.getYRot();
               } else {
                  double d2 = C845125.this.getTarget().getX() - C845125.this.getX();
                  double d1 = C845125.this.getTarget().getZ() - C845125.this.getZ();
                  C845125.this.setYRot(-((float)Mth.atan2(d2, d1)) * (180F / (float)Math.PI));
                  C845125.this.yBodyRot = C845125.this.getYRot();
               }
            }
         }

      }
   }

   class MoveRandomHornetGoal extends Goal {
      public MoveRandomHornetGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         return !C845125.this.getMoveControl().hasWanted() && C845125.this.rand.nextInt(7) == 0;
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void tick() {
         BlockPos blockpos = C845125.this.getBoundOrigin();
         if (blockpos == null) {
            blockpos = C845125.this.blockPosition();
         }

         for(int i = 0; i < 3; ++i) {
            BlockPos blockpos1 = blockpos.offset(C845125.this.rand.nextInt(35) - 17, C845125.this.rand.nextInt(11) - 5, C845125.this.rand.nextInt(35) - 17);
            if (C845125.this.level().isEmptyBlock(blockpos1)) {
               C845125.this.moveControl.setWantedPosition((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, (double)0.25F);
               if (C845125.this.getTarget() == null) {
                  C845125.this.getLookControl().setLookAt((double)blockpos1.getX() + (double)0.5F, (double)blockpos1.getY() + (double)0.5F, (double)blockpos1.getZ() + (double)0.5F, 180.0F, 20.0F);
               }
               break;
            }
         }

      }
   }
}


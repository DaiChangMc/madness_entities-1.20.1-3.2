package net.madness.entity.crazy;

import java.util.EnumSet;
import java.util.Random;
import net.madness.entity.C843285;
import net.madness.event.C843086;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

public class C846791 extends C843285 implements PowerableMob {
   private float allowedHeightOffset = 0.5F;
   private int nextHeightOffsetChangeTick;
   private static final EntityDataAccessor POWER;
   private static final EntityDataAccessor DATA_FLAGS_ID;

   public C846791(EntityType p_32219_, Level p_32220_) {
      super(p_32219_, p_32220_);
      this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
      this.setPathfindingMalus(BlockPathTypes.LAVA, 8.0F);
      this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
      this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
      this.xpReward = 10;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(4, new C840803(this));
      this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, (double)1.0F));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, (double)1.0F, 0.0F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
   }

   public static AttributeSupplier.Builder createAttributes() {
      Random rand = new Random();
      return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, (double)6.0F).add(Attributes.MOVEMENT_SPEED, (double)0.23F).add(Attributes.FOLLOW_RANGE, (double)48.0F).add(Attributes.MAX_HEALTH, (double)40.0F + (double)rand.nextInt(161));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_FLAGS_ID, (byte)0);
      this.entityData.define(POWER, false);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.BLAZE_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource p_32235_) {
      return SoundEvents.BLAZE_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.BLAZE_DEATH;
   }

   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      if ((Boolean)this.entityData.get(POWER)) {
         p_213281_1_.putBoolean("powered", true);
      }

   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.entityData.set(POWER, p_70037_1_.getBoolean("powered"));
   }

   public boolean isPowered() {
      return (Boolean)this.entityData.get(POWER);
   }

   public void thunderHit(ServerLevel p_241841_1_, LightningBolt p_241841_2_) {
      super.thunderHit(p_241841_1_, p_241841_2_);
      this.entityData.set(POWER, true);
   }

   public double getDamage() {
      return (double)(this.getMaxHealth() - this.getHealth());
   }

   public void aiStep() {
      if (!this.onGround() && this.getDeltaMovement().y < (double)0.0F) {
         this.setDeltaMovement(this.getDeltaMovement().multiply((double)1.0F, 0.6, (double)1.0F));
      }

      if (this.level().isClientSide) {
         if (this.rand.nextInt(24) == 0 && !this.isSilent()) {
            this.level().playLocalSound(this.getX() + (double)0.5F, this.getY() + (double)0.5F, this.getZ() + (double)0.5F, SoundEvents.BLAZE_BURN, this.getSoundSource(), 1.0F + this.rand.nextFloat(), this.rand.nextFloat() * 0.7F + 0.3F, false);
         }

         for(int i = 0; i < 2; ++i) {
            this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX((double)0.5F), this.getRandomY(), this.getRandomZ((double)0.5F), (double)0.0F, (double)0.0F, (double)0.0F);
         }
      }

      super.aiStep();
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level().isClientSide) {
         for(int count = 5; count > 0; --count) {
            switch (this.rand.nextInt(7)) {
               case 2:
                  this.spawnAtLocation(Items.NETHERITE_SCRAP, this.rand.nextInt(5));
                  break;
               case 3:
                  this.spawnAtLocation(Items.NETHER_BRICKS, this.rand.nextInt(5));
                  break;
               case 4:
               default:
                  this.spawnAtLocation(Items.BLAZE_POWDER, this.rand.nextInt(5));
                  break;
               case 5:
                  this.spawnAtLocation(Items.BLAZE_ROD, this.rand.nextInt(5));
                  break;
               case 6:
                  this.spawnAtLocation((ItemLike)C843086.evilCrystal.get(), this.rand.nextInt(5));
            }
         }
      }

   }

   public boolean isSensitiveToWater() {
      return true;
   }

   protected void customServerAiStep() {
      --this.nextHeightOffsetChangeTick;
      if (this.nextHeightOffsetChangeTick <= 0) {
         this.nextHeightOffsetChangeTick = 100;
         this.allowedHeightOffset = (float)this.random.triangle((double)0.5F, 6.891);
      }

      LivingEntity livingentity = this.getTarget();
      if (livingentity != null && livingentity.getEyeY() > this.getEyeY() + (double)this.allowedHeightOffset && this.canAttack(livingentity)) {
         Vec3 vec3 = this.getDeltaMovement();
         this.setDeltaMovement(this.getDeltaMovement().add((double)0.0F, ((double)0.3F - vec3.y) * (double)0.3F, (double)0.0F));
         this.hasImpulse = true;
      }

      super.customServerAiStep();
   }

   public boolean isOnFire() {
      return this.isCharged();
   }

   private boolean isCharged() {
      return ((Byte)this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   void setCharged(boolean p_32241_) {
      byte b0 = (Byte)this.entityData.get(DATA_FLAGS_ID);
      if (p_32241_) {
         b0 = (byte)(b0 | 1);
      } else {
         b0 = (byte)(b0 & -2);
      }

      this.entityData.set(DATA_FLAGS_ID, b0);
   }

   static {
      POWER = SynchedEntityData.defineId(C846791.class, EntityDataSerializers.BOOLEAN);
      DATA_FLAGS_ID = SynchedEntityData.defineId(C846791.class, EntityDataSerializers.BYTE);
   }

   static class C840803 extends Goal {
      private final C846791 blaze;
      private int attackStep;
      private int attackTime;
      private int lastSeen;

      public C840803(C846791 p_32247_) {
         this.blaze = p_32247_;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity livingentity = this.blaze.getTarget();
         return livingentity != null && livingentity.isAlive() && this.blaze.canAttack(livingentity);
      }

      public void start() {
         this.attackStep = 0;
      }

      public void stop() {
         this.blaze.setCharged(false);
         this.lastSeen = 0;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         --this.attackTime;
         LivingEntity livingentity = this.blaze.getTarget();
         if (livingentity != null) {
            boolean flag = this.blaze.getSensing().hasLineOfSight(livingentity);
            if (flag) {
               this.lastSeen = 0;
            } else {
               ++this.lastSeen;
            }

            double d0 = this.blaze.distanceToSqr(livingentity);
            if (d0 < (double)4.0F) {
               if (!flag) {
                  return;
               }

               if (this.attackTime <= 0) {
                  this.attackTime = 20;
                  this.blaze.doHurtTarget(livingentity);
               }

               this.blaze.getMoveControl().setWantedPosition(livingentity.getX(), livingentity.getY(), livingentity.getZ(), (double)1.0F);
            } else if (d0 < this.getFollowDistance() * this.getFollowDistance() && flag) {
               double d1 = livingentity.getX() - this.blaze.getX();
               double d2 = livingentity.getY((double)0.5F) - this.blaze.getY((double)0.5F);
               double d3 = livingentity.getZ() - this.blaze.getZ();
               if (this.attackTime <= 0) {
                  ++this.attackStep;
                  if (this.attackStep == 1) {
                     this.attackTime = 60;
                     this.blaze.setCharged(true);
                  } else if (this.attackStep <= 4) {
                     this.attackTime = 6;
                  } else {
                     this.attackTime = 100;
                     this.attackStep = 0;
                     this.blaze.setCharged(false);
                  }

                  if (this.attackStep > 1) {
                     double d4 = Math.sqrt(Math.sqrt(d0)) * (double)0.5F;
                     if (!this.blaze.isSilent()) {
                        this.blaze.level().levelEvent((Player)null, 1018, this.blaze.blockPosition(), 0);
                     }

                     for(int i = 0; (double)i < (this.blaze.getDamage() < (double)10.0F ? (double)2.0F : this.blaze.getDamage() / (double)5.0F); ++i) {
                        if (this.blaze.isPowered()) {
                           LargeFireball smallfireballentity2 = this.blaze.getFireball(d1 + this.blaze.getRandom().nextGaussian() * d4, d2, d3 + this.blaze.getRandom().nextGaussian() * d4, 3, true);
                           smallfireballentity2.setPos(smallfireballentity2.getX(), this.blaze.getY((double)0.5F) + (double)0.5F, smallfireballentity2.getZ());
                           this.blaze.level().addFreshEntity(smallfireballentity2);
                        } else {
                           SmallFireball smallfireballentity = new SmallFireball(this.blaze.level(), this.blaze, d1 + this.blaze.getRandom().nextGaussian() * d4, d2, d3 + this.blaze.getRandom().nextGaussian() * d4);
                           smallfireballentity.setPos(smallfireballentity.getX(), this.blaze.getY((double)0.5F) + (double)0.5F, smallfireballentity.getZ());
                           this.blaze.level().addFreshEntity(smallfireballentity);
                        }
                     }
                  }
               }

               this.blaze.getLookControl().setLookAt(livingentity, 10.0F, 10.0F);
            } else if (this.lastSeen < 5) {
               this.blaze.getMoveControl().setWantedPosition(livingentity.getX(), livingentity.getY(), livingentity.getZ(), (double)1.0F);
            }

            super.tick();
         }

      }

      private double getFollowDistance() {
         return this.blaze.getAttributeValue(Attributes.FOLLOW_RANGE);
      }
   }
}


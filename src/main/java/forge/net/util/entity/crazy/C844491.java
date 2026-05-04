package net.madness.entity.crazy;

import java.util.EnumSet;
import java.util.Random;
import net.madness.entity.C843285;
import net.madness.event.C843086;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.MoveControl.Operation;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class C844491 extends FlyingMob implements Enemy {
   private static final EntityDataAccessor DATA_IS_CHARGING;
   private int explosionPower = 1;

   public C844491(EntityType p_32725_, Level p_32726_) {
      super(p_32725_, p_32726_);
      this.xpReward = 5;
      this.moveControl = new C845552(this);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(5, new C844358(this));
      this.goalSelector.addGoal(7, new C843806(this));
      this.goalSelector.addGoal(7, new C841561(this));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, (p_289460_) -> Math.abs(p_289460_.getY() - this.getY()) <= (double)4.0F));
   }

   public boolean isCharging() {
      return (Boolean)this.entityData.get(DATA_IS_CHARGING);
   }

   public void setCharging(boolean p_32759_) {
      this.entityData.set(DATA_IS_CHARGING, p_32759_);
   }

   public int getExplosionPower() {
      return this.explosionPower;
   }

   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   private static boolean isReflectedFireball(DamageSource p_238408_) {
      return p_238408_.getDirectEntity() instanceof LargeFireball && p_238408_.getEntity() instanceof Player;
   }

   public boolean isInvulnerableTo(DamageSource p_238289_) {
      return !isReflectedFireball(p_238289_) && super.isInvulnerableTo(p_238289_);
   }

   public boolean hurt(DamageSource p_32730_, float p_32731_) {
      if (isReflectedFireball(p_32730_)) {
         super.hurt(p_32730_, 1000.0F);
         return true;
      } else {
         if (p_32730_.getEntity() != null && p_32730_.getEntity() instanceof LivingEntity) {
            this.setTarget((LivingEntity)p_32730_.getEntity());
         }

         return this.isInvulnerableTo(p_32730_) ? false : super.hurt(p_32730_, p_32731_);
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_IS_CHARGING, false);
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level().isClientSide) {
         int count = 5;

         for(Random rand = new Random(); count > 0; --count) {
            switch (rand.nextInt(7)) {
               case 2:
                  this.spawnAtLocation(Items.NETHERITE_SCRAP, rand.nextInt(5));
                  break;
               case 3:
                  this.spawnAtLocation(Items.NETHER_BRICKS, rand.nextInt(5));
                  break;
               case 4:
               default:
                  this.spawnAtLocation(Items.GHAST_TEAR, rand.nextInt(5));
                  break;
               case 5:
                  this.spawnAtLocation(Items.GUNPOWDER, rand.nextInt(5));
                  break;
               case 6:
                  this.spawnAtLocation((ItemLike)C843086.evilCrystal.get(), rand.nextInt(5));
            }
         }
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      Random rand = new Random();
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, (double)1.0F + (double)rand.nextInt(350)).add(Attributes.FOLLOW_RANGE, (double)100.0F);
   }

   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.GHAST_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource p_32750_) {
      return SoundEvents.GHAST_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.GHAST_DEATH;
   }

   protected float getSoundVolume() {
      return 5.0F;
   }

   public static boolean checkGhastSpawnRules(EntityType p_218985_, LevelAccessor p_218986_, MobSpawnType p_218987_, BlockPos p_218988_, RandomSource p_218989_) {
      return p_218986_.getDifficulty() != Difficulty.PEACEFUL && p_218989_.nextInt(20) == 0 && checkMobSpawnRules(p_218985_, p_218986_, p_218987_, p_218988_, p_218989_);
   }

   public int getMaxSpawnClusterSize() {
      return 1;
   }

   public void addAdditionalSaveData(CompoundTag p_32744_) {
      super.addAdditionalSaveData(p_32744_);
      p_32744_.putByte("ExplosionPower", (byte)this.explosionPower);
   }

   public void readAdditionalSaveData(CompoundTag p_32733_) {
      super.readAdditionalSaveData(p_32733_);
      if (p_32733_.contains("ExplosionPower", 99)) {
         this.explosionPower = p_32733_.getByte("ExplosionPower");
      }

   }

   protected float getStandingEyeHeight(Pose p_32741_, EntityDimensions p_32742_) {
      return 2.6F;
   }

   static {
      DATA_IS_CHARGING = SynchedEntityData.defineId(C844491.class, EntityDataSerializers.BOOLEAN);
   }

   static class C843806 extends Goal {
      private final C844491 ghast;

      public C843806(C844491 p_32762_) {
         this.ghast = p_32762_;
         this.setFlags(EnumSet.of(Flag.LOOK));
      }

      public boolean canUse() {
         return true;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         if (this.ghast.getTarget() == null) {
            Vec3 vec3 = this.ghast.getDeltaMovement();
            this.ghast.setYRot(-((float)Mth.atan2(vec3.x, vec3.z)) * (180F / (float)Math.PI));
            this.ghast.yBodyRot = this.ghast.getYRot();
         } else {
            LivingEntity livingentity = this.ghast.getTarget();
            double d0 = (double)64.0F;
            if (livingentity.distanceToSqr(this.ghast) < (double)4096.0F) {
               double d1 = livingentity.getX() - this.ghast.getX();
               double d2 = livingentity.getZ() - this.ghast.getZ();
               this.ghast.setYRot(-((float)Mth.atan2(d1, d2)) * (180F / (float)Math.PI));
               this.ghast.yBodyRot = this.ghast.getYRot();
            }
         }

      }
   }

   static class C845552 extends MoveControl {
      private final C844491 ghast;
      private int floatDuration;

      public C845552(C844491 p_32768_) {
         super(p_32768_);
         this.ghast = p_32768_;
      }

      public void tick() {
         if (this.operation == Operation.MOVE_TO && this.floatDuration-- <= 0) {
            this.floatDuration += this.ghast.getRandom().nextInt(5) + 2;
            Vec3 vec3 = new Vec3(this.wantedX - this.ghast.getX(), this.wantedY - this.ghast.getY(), this.wantedZ - this.ghast.getZ());
            double d0 = vec3.length();
            vec3 = vec3.normalize();
            if (this.canReach(vec3, Mth.ceil(d0))) {
               this.ghast.setDeltaMovement(this.ghast.getDeltaMovement().add(vec3.scale(0.1)));
            } else {
               this.operation = Operation.WAIT;
            }
         }

      }

      private boolean canReach(Vec3 p_32771_, int p_32772_) {
         AABB aabb = this.ghast.getBoundingBox();

         for(int i = 1; i < p_32772_; ++i) {
            aabb = aabb.move(p_32771_);
            if (!this.ghast.level().noCollision(this.ghast, aabb)) {
               return false;
            }
         }

         return true;
      }
   }

   static class C841561 extends Goal {
      private final C844491 ghast;
      public int chargeTime;

      public C841561(C844491 p_32776_) {
         this.ghast = p_32776_;
      }

      public boolean canUse() {
         return this.ghast.getTarget() != null;
      }

      public void start() {
         this.chargeTime = 0;
      }

      public void stop() {
         this.ghast.setCharging(false);
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void tick() {
         LivingEntity livingentity = this.ghast.getTarget();
         if (livingentity != null) {
            double d0 = (double)64.0F;
            if (livingentity.distanceToSqr(this.ghast) < (double)4096.0F && this.ghast.hasLineOfSight(livingentity)) {
               Level level = this.ghast.level();
               ++this.chargeTime;
               if (this.chargeTime == 10 && !this.ghast.isSilent()) {
                  level.levelEvent((Player)null, 1015, this.ghast.blockPosition(), 0);
               }

               if (this.chargeTime == 20) {
                  double d1 = (double)4.0F;
                  double max = ((double)1.0F - (double)(this.ghast.getHealth() / this.ghast.getMaxHealth())) * (double)10.0F;
                  Vec3 vec3 = this.ghast.getViewVector(1.0F);
                  double d2 = livingentity.getX() - (this.ghast.getX() + vec3.x * (double)4.0F);
                  double d3 = livingentity.getY((double)0.5F) - ((double)0.5F + this.ghast.getY((double)0.5F));
                  double d4 = livingentity.getZ() - (this.ghast.getZ() + vec3.z * (double)4.0F);
                  if (!this.ghast.isSilent()) {
                     level.levelEvent((Player)null, 1016, this.ghast.blockPosition(), 0);
                  }

                  for(int i = 0; (float)i < (this.ghast.getMaxHealth() - this.ghast.getHealth()) / 5.0F + 3.0F; ++i) {
                     if ((double)this.ghast.getMaxHealth() - (double)this.ghast.getHealth() * 0.1 > (double)5.0F) {
                        double var10000 = (double)5.0F;
                     } else {
                        double var20 = (double)this.ghast.getMaxHealth() - (double)this.ghast.getHealth() * 0.1;
                     }

                     LargeFireball fireballentity = new LargeFireball(level, this.ghast, d2 + this.ghast.random.nextGaussian() * max, d3, d4 + this.ghast.random.nextGaussian() * max, 3) {
                        public boolean hurt(DamageSource p_70097_1_, float p_70097_2_) {
                           return false;
                        }

                        protected boolean canHitEntity(Entity p_36842_) {
                           return super.canHitEntity(p_36842_) && !p_36842_.noPhysics && !(p_36842_ instanceof LargeFireball);
                        }

                        public void onHitEntity(EntityHitResult r) {
                           C843285.setAngryProjectile(r, this);
                           super.onHitEntity(r);
                        }
                     };
                     fireballentity.setPos(this.ghast.getX() + this.ghast.getViewVector(1.0F).x * (double)4.0F, this.ghast.getY((double)0.5F) + (double)0.5F, fireballentity.getZ() + this.ghast.getViewVector(1.0F).z * (double)4.0F);
                     level.addFreshEntity(fireballentity);
                  }

                  this.chargeTime = -40;
               }
            } else if (this.chargeTime > 0) {
               --this.chargeTime;
            }

            this.ghast.setCharging(this.chargeTime > 10);
         }

      }
   }

   static class C844358 extends Goal {
      private final C844491 ghast;

      public C844358(C844491 p_32783_) {
         this.ghast = p_32783_;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         MoveControl movecontrol = this.ghast.getMoveControl();
         if (!movecontrol.hasWanted()) {
            return true;
         } else {
            double d0 = movecontrol.getWantedX() - this.ghast.getX();
            double d1 = movecontrol.getWantedY() - this.ghast.getY();
            double d2 = movecontrol.getWantedZ() - this.ghast.getZ();
            double d3 = d0 * d0 + d1 * d1 + d2 * d2;
            return d3 < (double)1.0F || d3 > (double)3600.0F;
         }
      }

      public boolean canContinueToUse() {
         return false;
      }

      public void start() {
         RandomSource randomsource = this.ghast.getRandom();
         double d0 = this.ghast.getX() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);
         double d1 = this.ghast.getY() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);
         double d2 = this.ghast.getZ() + (double)((randomsource.nextFloat() * 2.0F - 1.0F) * 16.0F);
         this.ghast.getMoveControl().setWantedPosition(d0, d1, d2, (double)1.0F);
      }
   }
}


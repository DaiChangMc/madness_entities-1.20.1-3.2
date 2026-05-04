package net.madness.entity.crazy;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.madness.armor.C840742;
import net.madness.armor.C842168;
import net.madness.armor.C844295;
import net.madness.armor.C845906;
import net.madness.armor.C847214;
import net.madness.damagesource.C840694;
import net.madness.entity.C843285;
import net.madness.entity.C846931;
import net.madness.entity.ai.object.C840844;
import net.madness.entity.weapon.C840953;
import net.madness.entity.weapon.C847399;
import net.madness.event.event_entity.C842411;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.crazyentity.C843109;
import net.minecraft.crazyentity.C846853;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public class C840781 extends C846931 implements PowerableMob, RangedAttackMob {
   private static final EntityDataAccessor DATA_TARGET_A;
   private static final EntityDataAccessor DATA_TARGET_B;
   private static final EntityDataAccessor DATA_TARGET_C;
   private static final List DATA_TARGETS;
   private static final EntityDataAccessor DATA_ID_INV;
   private static final EntityDataAccessor CRAZY_HEALTH;
   private static final EntityDataAccessor AURA_ID;
   private static final EntityDataAccessor AURA_TICK;
   private double p0x = (double)0.0F;
   private double p0y = (double)0.0F;
   private double p0z = (double)0.0F;
   private int deathTick;
   private static final int INVULNERABLE_TICKS = 220;
   private final float[] xRotHeads = new float[2];
   private final float[] yRotHeads = new float[2];
   private final float[] xRotOHeads = new float[2];
   private final float[] yRotOHeads = new float[2];
   private final int[] nextHeadUpdate = new int[2];
   private final int[] idleHeadUpdates = new int[2];
   private int destroyBlocksTick;
   private static final Predicate LIVING_ENTITY_SELECTOR;
   private static final TargetingConditions TARGETING_CONDITIONS;
   private double targetZ1 = (double)0.0F;
   private double targetY1 = (double)0.0F;
   private double targetX1 = (double)0.0F;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int flyTime;
   private double velocityX;
   private double velocityY;
   private double velocityZ;

   public C840781(EntityType p_31437_, Level p_31438_) {
      super(p_31437_, p_31438_);
      this.moveControl = new FlyingMoveControl(this, 10, false);
      this.setHealth(1.0F);
      this.setHelPo(1.0F);
      this.xpReward = 50;
      this.p0x = this.getX();
      this.p0y = this.getY();
      this.p0z = this.getZ();
      this.setHelPo(this.getMaxHelPo());
   }

   protected PathNavigation createNavigation(Level p_186262_) {
      FlyingPathNavigation flyingpathnavigation = new FlyingPathNavigation(this, p_186262_);
      flyingpathnavigation.setCanOpenDoors(false);
      flyingpathnavigation.setCanFloat(true);
      flyingpathnavigation.setCanPassDoors(true);
      return flyingpathnavigation;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new C843788());
      this.goalSelector.addGoal(2, new RangedAttackGoal(this, (double)1.0F, 40, 20.0F));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, (double)1.0F));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, LIVING_ENTITY_SELECTOR));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(DATA_TARGET_A, 0);
      this.entityData.define(DATA_TARGET_B, 0);
      this.entityData.define(DATA_TARGET_C, 0);
      this.entityData.define(DATA_ID_INV, 0);
      this.entityData.define(CRAZY_HEALTH, 5900.0F);
      this.entityData.define(AURA_ID, 0);
      this.entityData.define(AURA_TICK, 0);
   }

   public float getMaxHelPo() {
      if (C846853.getFixedBoi) {
         return 15250.0F;
      } else {
         return C846853.dawnOnTheWorld ? 9750.0F : 5900.0F;
      }
   }

   protected void setCrazyWitherHealth(float health) {
      this.entityData.set(CRAZY_HEALTH, Mth.clamp(health, 0.0F, this.getMaxHealth()));
   }

   public final float getCrazyWitherHealth() {
      return (Float)this.entityData.get(CRAZY_HEALTH);
   }

   protected void setAuraID(int id) {
      this.entityData.set(AURA_ID, id);
   }

   public int getAuraID() {
      return (Integer)this.entityData.get(AURA_ID);
   }

   protected void setAuraTick(int id) {
      this.entityData.set(AURA_TICK, id);
   }

   public int getAuraTick() {
      return (Integer)this.entityData.get(AURA_TICK);
   }

   public void addAdditionalSaveData(CompoundTag p_31485_) {
      super.addAdditionalSaveData(p_31485_);
      p_31485_.putInt("Invul", this.getInvulnerableTicks());
      p_31485_.putInt("AuraID", this.getAuraID());
      p_31485_.putInt("AuraTick", this.getAuraTick());
   }

   public void readAdditionalSaveData(CompoundTag p_31474_) {
      super.readAdditionalSaveData(p_31474_);
      this.setInvulnerableTicks(p_31474_.getInt("Invul"));
      this.setAuraID(p_31474_.getInt("AuraID"));
      this.setAuraTick(p_31474_.getInt("AuraTick"));
   }

   public boolean m_601939_() {
      return !C842411.m_692351_();
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource p_31500_) {
      return SoundEvents.WITHER_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.WITHER_DEATH;
   }

   public void aiStep() {
      if (!this.getTags().contains("init")) {
         this.setInvulnerableTicks(600);
         this.addTag("init");
      }

      if (this.tickCount > 0 && this.tickCount < 10 && this.getInvulnerableTicks() > 590 && this.getInvulnerableTicks() < 600) {
         this.setCrazyWitherHealth(1.0F);
         this.setHelPo(1.0F);
      } else if (this.tickCount > 0 && this.tickCount < 10) {
         this.setCrazyWitherHealth(this.getMaxHealth());
         this.setHelPo(this.getMaxHelPo());
      }

      Vec3 vec3 = this.getDeltaMovement().multiply((double)1.0F, 0.6, (double)1.0F);
      if (!this.level().isClientSide && this.getAlternativeTarget(0) > 0) {
         Entity entity = this.level().getEntity(this.getAlternativeTarget(0));
         if (entity != null) {
            double d0 = vec3.y;
            if (this.getY() < entity.getY() || !this.isPowered() && this.getY() < entity.getY() + (double)5.0F) {
               d0 = Math.max((double)0.0F, d0);
               d0 += 0.3 - d0 * (double)0.6F;
            }

            vec3 = new Vec3(vec3.x, d0, vec3.z);
            Vec3 vec31 = new Vec3(entity.getX() - this.getX(), (double)0.0F, entity.getZ() - this.getZ());
            if (vec31.horizontalDistanceSqr() > (double)9.0F) {
               Vec3 vec32 = vec31.normalize();
               vec3 = vec3.add(vec32.x * 0.3 - vec3.x * 0.6, (double)0.0F, vec32.z * 0.3 - vec3.z * 0.6);
            }
         }
      }

      this.setDeltaMovement(vec3);
      if (vec3.horizontalDistanceSqr() > 0.05) {
         this.setYRot((float)Mth.atan2(vec3.z, vec3.x) * (180F / (float)Math.PI) - 90.0F);
      }

      super.aiStep();

      for(int i = 0; i < 2; ++i) {
         this.yRotOHeads[i] = this.yRotHeads[i];
         this.xRotOHeads[i] = this.xRotHeads[i];
      }

      for(int j = 0; j < 2; ++j) {
         int k = this.getAlternativeTarget(j + 1);
         Entity entity1 = null;
         if (k > 0) {
            entity1 = this.level().getEntity(k);
         }

         if (entity1 != null) {
            double d9 = this.getHeadX(j + 1);
            double d1 = this.getHeadY(j + 1);
            double d3 = this.getHeadZ(j + 1);
            double d4 = entity1.getX() - d9;
            double d5 = entity1.getEyeY() - d1;
            double d6 = entity1.getZ() - d3;
            double d7 = Math.sqrt(d4 * d4 + d6 * d6);
            float f = (float)(Mth.atan2(d6, d4) * (double)(180F / (float)Math.PI)) - 90.0F;
            float f1 = (float)(-(Mth.atan2(d5, d7) * (double)(180F / (float)Math.PI)));
            this.xRotHeads[j] = this.rotlerp(this.xRotHeads[j], f1, 40.0F);
            this.yRotHeads[j] = this.rotlerp(this.yRotHeads[j], f, 10.0F);
         } else {
            this.yRotHeads[j] = this.rotlerp(this.yRotHeads[j], this.yBodyRot, 10.0F);
         }
      }

      boolean flag = this.isPowered();

      for(int l = 0; l < 3; ++l) {
         double d8 = this.getHeadX(l);
         double d10 = this.getHeadY(l);
         double d2 = this.getHeadZ(l);
         this.level().addParticle(ParticleTypes.SMOKE, d8 + this.rand.nextGaussian() * (double)0.3F, d10 + this.rand.nextGaussian() * (double)0.3F, d2 + this.rand.nextGaussian() * (double)0.3F, (double)0.0F, (double)0.0F, (double)0.0F);
         if (flag && this.rand.nextInt(4) == 0) {
            this.level().addParticle(ParticleTypes.ENTITY_EFFECT, d8 + this.rand.nextGaussian() * (double)0.3F, d10 + this.rand.nextGaussian() * (double)0.3F, d2 + this.rand.nextGaussian() * (double)0.3F, (double)0.7F, (double)0.7F, (double)0.5F);
         }
      }

      if (this.getInvulnerableTicks() > 0) {
         for(int i1 = 1; i1 <= 10; ++i1) {
            double dx0 = Math.cos((double)this.getInvulnerableTicks() * 0.1 + (double)i1 / (double)10.0F * Math.PI * (double)2.0F) * (double)this.tickCount * 0.01;
            double dy0 = (double)0.0F * Math.cos((double)this.getInvulnerableTicks() * 0.1 * (double)i1);
            double dz0 = Math.sin((double)this.getInvulnerableTicks() * 0.1 + (double)i1 / (double)10.0F * Math.PI * (double)2.0F) * (double)this.tickCount * 0.01;
            this.level().addParticle(ParticleTypes.FLAME, true, this.getX() + dx0, this.getY() + dy0, this.getZ() + dz0, dx0 * 0.1, 0.1, dz0 * 0.1);
            double dx = Math.cos((double)this.getInvulnerableTicks() * 0.1 + (double)i1 / (double)10.0F * Math.PI * (double)2.0F + (Math.PI / 10D)) * (double)this.tickCount * 0.001;
            double dy = (double)0.0F * Math.cos((double)this.getInvulnerableTicks() * 0.1 * (double)i1);
            double dz = Math.sin((double)this.getInvulnerableTicks() * 0.1 + (double)i1 / (double)10.0F * Math.PI * (double)2.0F + (Math.PI / 10D)) * (double)this.tickCount * 0.001;
            this.level().addParticle(ParticleTypes.CLOUD, true, this.getX() + dx, this.getY() + dy, this.getZ() + dz, dx0 * 0.1, 0.1, dz0 * 0.1);
         }
      }

   }

   protected void customServerAiStep() {
      if (this.getTarget() == null && this.getY() > (double)150.0F || this.getTarget() != null && this.getTarget().getY() + (double)20.0F < this.getY()) {
         this.setDeltaMovement(this.getDeltaMovement().add((double)0.0F, -0.1, (double)0.0F));
      }

      boolean fr = false;
      if (this.getInvulnerableTicks() <= 0) {
         this.setAuraTick(this.getAuraTick() + 1);
         if (this.getAuraTick() > 200) {
            this.setAuraID(this.rand.nextInt(5));
            this.setAuraTick(0);
         }

         if (this.getAuraTick() > 60) {
            switch (this.getAuraID()) {
               case 0:
                  fr = true;
                  int max = 10;
                  if (C846853.dawnOnTheWorld) {
                     max = 7;
                  }

                  if (C846853.getFixedBoi) {
                     max = 4;
                  }

                  if (this.getTarget() != null && this.tickCount % max == 1) {
                     this.targetX1 = this.getTarget().getX();
                     this.targetY1 = this.getTarget().getY((double)0.5F);
                     this.targetZ1 = this.getTarget().getZ();
                  }

                  if (this.getTarget() != null && this.tickCount % max == 2) {
                     this.level().playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.5F);
                     int HeadInt = this.random.nextInt(3);

                     for(int i = 0; i < 5; ++i) {
                        LivingEntity livingentity = this.getTarget();
                        double rX = this.getHeadX(HeadInt) + this.getRandom().nextGaussian() * (double)0.0F;
                        double rY = this.getHeadY(HeadInt) + (double)0.5F + this.getRandom().nextGaussian() * (double)0.0F;
                        double rZ = this.getHeadZ(HeadInt) + this.getRandom().nextGaussian() * (double)0.0F;
                        double time = (double)this.distanceTo(this.getTarget()) / (double)1.0F;
                        double d10 = this.getTarget().getX() + (this.getTarget().getX() - this.targetX1) * time;
                        double d20 = this.getTarget().getY((double)0.5F) + (this.getTarget().getY((double)0.5F) - this.targetY1) * time;
                        double d30 = this.getTarget().getZ() + (this.getTarget().getZ() - this.targetZ1) * time;
                        double d1 = d10 + this.random.nextGaussian() * (double)3.0F - rX;
                        double d2 = d20 - rY;
                        double d3 = d30 + this.random.nextGaussian() * (double)3.0F - rZ;
                        double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
                        double dxx = d1 / dis * (double)750.0F;
                        double dyy = d2 / dis * (double)750.0F;
                        double dzz = d3 / dis * (double)750.0F;
                        C840953 smallfireballentity = new C840953(livingentity.level(), this, d1, d2, d3);
                        smallfireballentity.setRGB(255, 16, 210);
                        smallfireballentity.setRGBF(1.0F, 0.1F, 0.8F);
                        smallfireballentity.setTargetX((float)(livingentity.getX() + dxx));
                        smallfireballentity.setTargetY((float)(livingentity.getY() + dyy));
                        smallfireballentity.setTargetZ((float)(livingentity.getZ() + dzz));
                        smallfireballentity.setOriginX((float)rX);
                        smallfireballentity.setOriginY((float)rY);
                        smallfireballentity.setOriginZ((float)rZ);
                        smallfireballentity.setOwner(this);
                        smallfireballentity.setSilent(true);
                        smallfireballentity.setInvulnerable(true);
                        smallfireballentity.setSprinting(true);
                        double PhaseNum = (double)2.0F;
                        double forwardX = (double)0.0F;
                        double forwardZ = (double)0.0F;
                        float ia = 1.0F;
                        float f = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float f1 = Mth.cos(f);
                        forwardX = (double)f1 * 1.3 * (double)2.0F * (double)ia + this.getForward().x * PhaseNum;
                        float ff = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float ff1 = Mth.sin(ff);
                        forwardZ = (double)ff1 * 1.3 * (double)2.0F * (double)ia + this.getForward().z * PhaseNum;
                        smallfireballentity.setTick(25);
                        smallfireballentity.setPos(rX, rY, rZ);
                        this.level().addFreshEntity(smallfireballentity);
                     }
                  }
                  break;
               case 1:
                  int max = 10;
                  if (C846853.dawnOnTheWorld) {
                     max = 7;
                  }

                  if (C846853.getFixedBoi) {
                     max = 4;
                  }

                  if (this.getTarget() != null && this.tickCount % max == 1) {
                     this.targetX1 = this.getTarget().getX();
                     this.targetY1 = this.getTarget().getY((double)0.5F);
                     this.targetZ1 = this.getTarget().getZ();
                  }

                  if (this.getTarget() != null && this.tickCount % max == 2) {
                     this.level().playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.5F);
                     int HeadInt = this.random.nextInt(3);

                     for(int i = 0; i < 10; ++i) {
                        LivingEntity livingentity = this.getTarget();
                        double rX = this.getHeadX(HeadInt) + this.getRandom().nextGaussian() * (double)50.0F;
                        double rY = this.getHeadY(HeadInt) + (double)20.5F + this.getRandom().nextGaussian() * (double)10.0F;
                        double rZ = this.getHeadZ(HeadInt) + this.getRandom().nextGaussian() * (double)50.0F;
                        double time = (double)this.distanceTo(this.getTarget()) / (double)1.0F;
                        double d10 = this.getTarget().getX() + (this.getTarget().getX() - this.targetX1) * time;
                        double d20 = this.getTarget().getY((double)0.5F) + (this.getTarget().getY((double)0.5F) - this.targetY1) * time;
                        double d30 = this.getTarget().getZ() + (this.getTarget().getZ() - this.targetZ1) * time;
                        double d1 = d10 + this.random.nextGaussian() * (double)3.0F - rX;
                        double d2 = d20 - rY;
                        double d3 = d30 + this.random.nextGaussian() * (double)3.0F - rZ;
                        double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
                        double dxx = d1 / dis * (double)750.0F;
                        double dyy = d2 / dis * (double)750.0F;
                        double dzz = d3 / dis * (double)750.0F;
                        C840953 smallfireballentity = new C840953(livingentity.level(), this, d1, d2, d3);
                        smallfireballentity.setRGB(this.rand.nextInt(255), this.rand.nextInt(255), this.rand.nextInt(255));
                        smallfireballentity.setRGBF(this.rand.nextFloat(), this.rand.nextFloat(), this.rand.nextFloat());
                        smallfireballentity.setTargetX((float)(livingentity.getX() + dxx));
                        smallfireballentity.setTargetY((float)(livingentity.getY() + dyy));
                        smallfireballentity.setTargetZ((float)(livingentity.getZ() + dzz));
                        smallfireballentity.setOriginX((float)rX);
                        smallfireballentity.setOriginY((float)rY);
                        smallfireballentity.setOriginZ((float)rZ);
                        smallfireballentity.setOwner(this);
                        smallfireballentity.setSilent(true);
                        smallfireballentity.setInvulnerable(true);
                        smallfireballentity.setSprinting(true);
                        double PhaseNum = (double)2.0F;
                        double forwardX = (double)0.0F;
                        double forwardZ = (double)0.0F;
                        float ia = 1.0F;
                        float f = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float f1 = Mth.cos(f);
                        forwardX = (double)f1 * 1.3 * (double)2.0F * (double)ia + this.getForward().x * PhaseNum;
                        float ff = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float ff1 = Mth.sin(ff);
                        forwardZ = (double)ff1 * 1.3 * (double)2.0F * (double)ia + this.getForward().z * PhaseNum;
                        smallfireballentity.setTick(25);
                        smallfireballentity.setPos(rX, rY, rZ);
                        this.level().addFreshEntity(smallfireballentity);
                     }
                  }
                  break;
               case 2:
                  int max = 120;
                  if (C846853.dawnOnTheWorld) {
                     max = 160;
                  }

                  if (C846853.getFixedBoi) {
                     max = 190;
                  }

                  if (this.getTarget() != null) {
                     double dx = this.getTarget().getX() + Math.cos((double)this.getAuraTick() * 0.1) * (double)15.0F - this.getX();
                     double dy = this.getTarget().getY() + (double)10.0F + Math.cos((double)this.getAuraTick() * 0.1) * Math.cos((double)this.getAuraTick() * 0.1) * (double)-10.0F - this.getY();
                     double dz = this.getTarget().getZ() + Math.cos((double)this.getAuraTick() * 0.1) * (double)15.0F - this.getZ();
                     this.setDeltaMovement(dx, dy, dz);
                  }

                  if (this.getTarget() != null && this.getAuraTick() > 80 && this.getAuraTick() < max) {
                     this.level().playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.5F);
                     LivingEntity livingentity = this.getTarget();
                     double d1 = this.rand.nextGaussian() * (double)5.0F;
                     double d2 = this.rand.nextGaussian() * (double)2.0F;
                     double d3 = this.rand.nextGaussian() * (double)5.0F;
                     double d0 = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
                     if (d0 > (double)0.0F) {
                        double r = (double)360.0F;
                        double r1 = (double)1.0F;
                        double r2 = (double)360.0F;

                        for(int i = 0; i < 1; ++i) {
                           C847399 smallfireballentity = new C847399(livingentity.level(), this, d1 / d0 * (double)3.0F, d2 / d0 * (double)3.0F, d3 / d0 * (double)3.0F);
                           switch (this.tickCount % 7) {
                              case 0:
                                 smallfireballentity.setRGB(255, 0, 0);
                                 smallfireballentity.setRGBF(1.0F, 0.0F, 0.0F);
                                 break;
                              case 1:
                                 smallfireballentity.setRGB(255, 125, 0);
                                 smallfireballentity.setRGBF(1.0F, 0.5F, 0.0F);
                                 break;
                              case 2:
                                 smallfireballentity.setRGB(255, 255, 0);
                                 smallfireballentity.setRGBF(1.0F, 1.0F, 0.0F);
                                 break;
                              case 3:
                                 smallfireballentity.setRGB(155, 255, 0);
                                 smallfireballentity.setRGBF(0.5F, 1.0F, 0.0F);
                                 break;
                              case 4:
                                 smallfireballentity.setRGB(0, 255, 0);
                                 smallfireballentity.setRGBF(0.0F, 1.0F, 0.0F);
                                 break;
                              case 5:
                                 smallfireballentity.setRGB(0, 0, 255);
                                 smallfireballentity.setRGBF(0.0F, 0.0F, 1.0F);
                                 break;
                              case 6:
                                 smallfireballentity.setRGB(255, 0, 255);
                                 smallfireballentity.setRGBF(1.0F, 0.0F, 1.0F);
                           }

                           smallfireballentity.tickCount = -30;
                           smallfireballentity.setOwner(this);
                           smallfireballentity.setNoGravity(true);
                           smallfireballentity.setSilent(this.random.nextBoolean());
                           smallfireballentity.setInvulnerable(this.random.nextBoolean());
                           smallfireballentity.target = this.getTarget();
                           smallfireballentity.setPos(this.getX(), this.getY((double)0.5F) + (double)0.5F, this.getZ());
                           this.level().addFreshEntity(smallfireballentity);
                        }
                     }
                  }
                  break;
               case 3:
                  fr = true;
                  int max = 4;
                  if (C846853.dawnOnTheWorld) {
                     max = 3;
                  }

                  if (C846853.getFixedBoi) {
                     max = 2;
                  }

                  if (this.getTarget() != null && this.tickCount % max == 0) {
                     this.targetX1 = this.getTarget().getX();
                     this.targetY1 = this.getTarget().getY((double)0.5F);
                     this.targetZ1 = this.getTarget().getZ();
                  }

                  if (this.getTarget() != null && this.tickCount % max == 1) {
                     int HeadInt = this.random.nextInt(3);

                     for(int i = 0; i < 1; ++i) {
                        LivingEntity livingentity = this.getTarget();
                        double rX = this.getTarget().getX() + Math.cos(Math.toRadians((double)(this.tickCount * 10))) * (double)30.0F;
                        double rY = this.getTarget().getY() + (double)0.5F + this.getRandom().nextGaussian() * (double)0.0F;
                        double rZ = this.getTarget().getZ() + Math.sin(Math.toRadians((double)(this.tickCount * 10))) * (double)30.0F;
                        this.level().playSound((Player)null, rX, rY, rZ, SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.5F);
                        double time = (double)this.distanceTo(this.getTarget()) / (double)1.0F;
                        double d10 = this.getTarget().getX() + (this.getTarget().getX() - this.targetX1) * time;
                        double d20 = this.getTarget().getY((double)0.5F) + (this.getTarget().getY((double)0.5F) - this.targetY1) * time;
                        double d30 = this.getTarget().getZ() + (this.getTarget().getZ() - this.targetZ1) * time;
                        double d1 = d10 - rX;
                        double d2 = d20 - rY;
                        double d3 = d30 - rZ;
                        double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
                        double dxx = d1 / dis * (double)750.0F;
                        double dyy = d2 / dis * (double)750.0F;
                        double dzz = d3 / dis * (double)750.0F;
                        C840953 smallfireballentity = new C840953(livingentity.level(), this, d1, d2, d3);
                        smallfireballentity.setRGB(0, 16, 210);
                        smallfireballentity.setRGBF(0.1F, 0.1F, 0.8F);
                        smallfireballentity.setTargetX((float)(livingentity.getX() + dxx));
                        smallfireballentity.setTargetY((float)(livingentity.getY() + dyy));
                        smallfireballentity.setTargetZ((float)(livingentity.getZ() + dzz));
                        smallfireballentity.setOriginX((float)rX);
                        smallfireballentity.setOriginY((float)rY);
                        smallfireballentity.setOriginZ((float)rZ);
                        smallfireballentity.setOwner(this);
                        smallfireballentity.setSilent(true);
                        smallfireballentity.setInvulnerable(true);
                        smallfireballentity.setSprinting(true);
                        double PhaseNum = (double)2.0F;
                        double forwardX = (double)0.0F;
                        double forwardZ = (double)0.0F;
                        float ia = 1.0F;
                        float f = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float f1 = Mth.cos(f);
                        forwardX = (double)f1 * 1.3 * (double)2.0F * (double)ia + this.getForward().x * PhaseNum;
                        float ff = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float ff1 = Mth.sin(ff);
                        forwardZ = (double)ff1 * 1.3 * (double)2.0F * (double)ia + this.getForward().z * PhaseNum;
                        smallfireballentity.setTick(25);
                        smallfireballentity.setPos(rX, rY, rZ);
                        this.level().addFreshEntity(smallfireballentity);
                     }
                  }
                  break;
               case 4:
                  int max = 10;
                  if (C846853.dawnOnTheWorld) {
                     max = 7;
                  }

                  if (C846853.getFixedBoi) {
                     max = 4;
                  }

                  if (this.getTarget() != null) {
                     double dx = this.getTarget().getX() + Math.cos((double)this.getAuraTick() * 0.1) * (double)15.0F - this.getX();
                     double dy = this.getTarget().getY() + Math.cos((double)this.getAuraTick() * 0.1) - this.getY();
                     double dz = this.getTarget().getZ() + Math.sin((double)this.getAuraTick() * 0.1) * (double)15.0F - this.getZ();
                     this.setDeltaMovement(dx, dy, dz);
                  }

                  if (this.getTarget() != null && this.tickCount % max == 1) {
                     this.targetX1 = this.getTarget().getX();
                     this.targetY1 = this.getTarget().getY((double)0.5F);
                     this.targetZ1 = this.getTarget().getZ();
                  }

                  if (this.getTarget() != null && this.tickCount % max == 2) {
                     this.level().playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.5F);
                     int HeadInt = this.random.nextInt(3);

                     for(int i = 0; i < 5; ++i) {
                        LivingEntity livingentity = this.getTarget();
                        double rX = this.getHeadX(HeadInt) + this.getRandom().nextGaussian() * (double)0.0F;
                        double rY = this.getHeadY(HeadInt) + (double)0.5F + this.getRandom().nextGaussian() * (double)0.0F;
                        double rZ = this.getHeadZ(HeadInt) + this.getRandom().nextGaussian() * (double)0.0F;
                        double time = (double)this.distanceTo(this.getTarget()) / (double)1.0F;
                        double d10 = this.getTarget().getX() + (this.getTarget().getX() - this.targetX1) * time;
                        double d20 = this.getTarget().getY((double)0.5F) + (this.getTarget().getY((double)0.5F) - this.targetY1) * time;
                        double d30 = this.getTarget().getZ() + (this.getTarget().getZ() - this.targetZ1) * time;
                        double d1 = d10 + this.random.nextGaussian() * (double)3.0F - rX;
                        double d2 = d20 - rY;
                        double d3 = d30 + this.random.nextGaussian() * (double)3.0F - rZ;
                        double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
                        double dxx = d1 / dis * (double)750.0F;
                        double dyy = d2 / dis * (double)750.0F;
                        double dzz = d3 / dis * (double)750.0F;
                        C840953 smallfireballentity = new C840953(livingentity.level(), this, d1, d2, d3);
                        smallfireballentity.setRGB(255, 16, 0);
                        smallfireballentity.setRGBF(1.0F, 0.1F, 0.1F);
                        smallfireballentity.setTargetX((float)(livingentity.getX() + dxx));
                        smallfireballentity.setTargetY((float)(livingentity.getY() + dyy));
                        smallfireballentity.setTargetZ((float)(livingentity.getZ() + dzz));
                        smallfireballentity.setOriginX((float)rX);
                        smallfireballentity.setOriginY((float)rY);
                        smallfireballentity.setOriginZ((float)rZ);
                        smallfireballentity.setOwner(this);
                        smallfireballentity.setSilent(true);
                        smallfireballentity.setInvulnerable(true);
                        smallfireballentity.setSprinting(true);
                        double PhaseNum = (double)2.0F;
                        double forwardX = (double)0.0F;
                        double forwardZ = (double)0.0F;
                        float ia = 1.0F;
                        float f = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float f1 = Mth.cos(f);
                        forwardX = (double)f1 * 1.3 * (double)2.0F * (double)ia + this.getForward().x * PhaseNum;
                        float ff = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
                        float ff1 = Mth.sin(ff);
                        forwardZ = (double)ff1 * 1.3 * (double)2.0F * (double)ia + this.getForward().z * PhaseNum;
                        smallfireballentity.setTick(25);
                        smallfireballentity.setPos(rX, rY, rZ);
                        this.level().addFreshEntity(smallfireballentity);
                     }
                  }
            }
         }
      }

      if (this.getInvulnerableTicks() > 0) {
         if (this.tickCount <= 1) {
            this.p0x = this.getX();
            this.p0y = this.getY();
            this.p0z = this.getZ();
            this.setPos(this.p0x, this.p0y, this.p0z);
         }

         this.setDeltaMovement((double)0.0F, (double)0.0F, (double)0.0F);
         if (this.tickCount > 5) {
            this.setPos(this.p0x, this.p0y, this.p0z);
         }

         if (this.tickCount % 1 == 0) {
            List list5 = new ArrayList(this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)100.0F)));
            list5.remove(this);
            if (list5 != null && !list5.isEmpty()) {
               for(int i = 0; i < list5.size(); ++i) {
                  Entity entity2 = (Entity)list5.get(i);
                  if (entity2.isAlive() || !entity2.isAlive() && !entity2.isRemoved()) {
                     if (entity2 instanceof Player) {
                        double resis = ((Player)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).getBaseValue();
                        ((LivingEntity)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue((double)5.0F);
                        float healthE = ((LivingEntity)entity2).getHealth() - 0.001F;
                        ((LivingEntity)entity2).setHealth(((LivingEntity)entity2).getHealth() - 0.1F);
                        entity2.hurt(C840694.causeMobDamage(this), 1.0F);
                        entity2.invulnerableTime = 0;
                        ((LivingEntity)entity2).setHealth(healthE);
                        entity2.setXRot(entity2.getXRot() + (float)(this.rand.nextGaussian() * (double)2.0F));
                        entity2.setYRot(entity2.getYRot() + (float)(this.rand.nextGaussian() * (double)2.0F));
                        C842411.sendToPlayer(new C840844(entity2.getId(), entity2.getYRot(), entity2.getXRot()), (ServerPlayer)entity2);
                        ((LivingEntity)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(resis);
                     } else {
                        double resis = (double)0.0F;
                        if (entity2 instanceof LivingEntity) {
                           resis = ((LivingEntity)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).getBaseValue();
                           ((LivingEntity)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue((double)5.0F);
                        }

                        entity2.invulnerableTime = 0;
                        if (!entity2.hurt(C840694.causeMobDamage(this), 0.1F)) {
                           entity2.hurt(this.level().damageSources().fellOutOfWorld(), 0.1F);
                           if (entity2 instanceof Mob) {
                              ((Mob)entity2).setTarget(this);
                           }
                        }

                        ((LivingEntity)entity2).getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(resis);
                     }
                  }
               }
            }
         }

         int k1 = this.getInvulnerableTicks() - 1;
         if (k1 <= 0) {
            this.heal(1000.0F);
            Level var10000 = this.level();
            Player var10001 = (Player)null;
            double var10002 = this.getX();
            double var10003 = this.getEyeY();
            double var10004 = this.getZ();
            SoundEvent var10005 = SoundEvents.WITHER_SPAWN;
            this.getSoundSource();
            var10000.playSound(var10001, var10002, var10003, var10004, var10005, SoundSource.VOICE, Float.MAX_VALUE, 1.0F);
            this.level().explode(this, this.getX(), this.getEyeY(), this.getZ(), 7.0F, false, ExplosionInteraction.MOB);
            if (!this.isSilent()) {
               this.level().globalLevelEvent(1023, this.blockPosition(), 0);
            }
         }

         this.setInvulnerableTicks(k1);
         this.heal(this.getMaxHelPo() / 900.0F + 2.0F);
      } else {
         super.customServerAiStep();

         for(int i = 1; i < 3; ++i) {
            if (this.tickCount >= this.nextHeadUpdate[i - 1]) {
               this.nextHeadUpdate[i - 1] = this.tickCount + 10 + this.rand.nextInt(10);
               if (this.level().getDifficulty() == Difficulty.NORMAL || this.level().getDifficulty() == Difficulty.HARD) {
                  int i3 = i - 1;
                  int j3 = this.idleHeadUpdates[i - 1];
                  this.idleHeadUpdates[i3] = this.idleHeadUpdates[i - 1] + 1;
                  if (j3 > 15) {
                     float f = 10.0F;
                     float f1 = 5.0F;
                     double d0 = Mth.nextDouble(this.random, this.getX() - (double)10.0F, this.getX() + (double)10.0F);
                     double d1 = Mth.nextDouble(this.random, this.getY() - (double)5.0F, this.getY() + (double)5.0F);
                     double d2 = Mth.nextDouble(this.random, this.getZ() - (double)10.0F, this.getZ() + (double)10.0F);
                     this.performRangedAttack(i + 1, d0, d1, d2, true);
                     this.idleHeadUpdates[i - 1] = 0;
                  }
               }

               int l1 = this.getAlternativeTarget(i);
               if (l1 > 0) {
                  LivingEntity livingentity = (LivingEntity)this.level().getEntity(l1);
                  if (livingentity != null && this.canAttack(livingentity) && !(this.distanceToSqr(livingentity) > (double)900.0F) && this.hasLineOfSight(livingentity)) {
                     this.performRangedAttack(i + 1, livingentity);
                     this.nextHeadUpdate[i - 1] = this.tickCount + 40 + this.rand.nextInt(20);
                     this.idleHeadUpdates[i - 1] = 0;
                  } else {
                     this.setAlternativeTarget(i, 0);
                  }
               } else {
                  List<LivingEntity> list = this.level().getNearbyEntities(LivingEntity.class, TARGETING_CONDITIONS, this, this.getBoundingBox().inflate((double)20.0F, (double)8.0F, (double)20.0F));
                  if (!list.isEmpty()) {
                     LivingEntity livingentity1 = (LivingEntity)list.get(this.rand.nextInt(list.size()));
                     this.setAlternativeTarget(i, livingentity1.getId());
                  }
               }
            }
         }

         if (this.getTarget() != null) {
            this.setAlternativeTarget(0, this.getTarget().getId());
         } else {
            this.setAlternativeTarget(0, 0);
         }

         if (this.destroyBlocksTick > 0) {
            --this.destroyBlocksTick;
            if (this.destroyBlocksTick == 0 && ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
               int j1 = Mth.floor(this.getY());
               int i2 = Mth.floor(this.getX());
               int j2 = Mth.floor(this.getZ());
               boolean flag = false;

               for(int j = -1; j <= 1; ++j) {
                  for(int k2 = -1; k2 <= 1; ++k2) {
                     for(int k = 0; k <= 3; ++k) {
                        int l2 = i2 + j;
                        int l = j1 + k;
                        int i1 = j2 + k2;
                        BlockPos blockpos = new BlockPos(l2, l, i1);
                        BlockState blockstate = this.level().getBlockState(blockpos);
                        if (blockstate.canEntityDestroy(this.level(), blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, blockstate)) {
                           flag = this.level().destroyBlock(blockpos, true, this) || flag;
                        }
                     }
                  }
               }

               if (flag) {
                  this.level().levelEvent((Player)null, 1022, this.blockPosition(), 0);
               }
            }
         }

         if (this.tickCount % 20 == 0) {
            this.heal(1.0F);
         }
      }

      if (fr && this.getTarget() != null) {
         this.setNoGravity(this.getTags().contains("Fly"));
         double d1 = this.targetX - this.getX();
         double d2 = this.targetY - this.getY((double)1.0F);
         double d3 = this.targetZ - this.getZ();
         double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
         if (this.tickCount % 50 == 0 || this.flyTime == 1 || dis > (double)50.0F) {
            this.targetX = this.getTarget().getX() + (double)this.rand.nextInt(40) - (double)20.0F;
            this.targetY = this.getTarget().getY() + (double)this.rand.nextInt(10) + (double)5.0F;
            this.targetZ = this.getTarget().getZ() + (double)this.rand.nextInt(40) - (double)20.0F;
            this.addTag("canReset");
            this.flyTime = 0;
         }

         this.flyTime = this.flyTime > 0 ? --this.flyTime : 0;
         float targetYaw = (float)Math.toDegrees(Math.atan2(d3, d1)) - 90.0F;
         this.setYBodyRot(targetYaw);
         this.setRot(targetYaw, this.getXRot());
         this.yRotO = targetYaw;
         if (dis < (double)5.0F) {
            if (this.flyTime <= 0) {
               this.flyTime = 3;
            }
         } else {
            this.velocityX += d1 / dis * 0.3;
            this.velocityY += d2 / dis * 0.3;
            this.velocityZ += d3 / dis * 0.3;
            this.setDeltaMovement(this.velocityX, this.velocityY, this.velocityZ);
         }

         this.velocityX *= 0.9;
         this.velocityY *= 0.9;
         this.velocityZ *= 0.9;
      }

   }

   /** @deprecated */
   @Deprecated
   public static boolean canDestroy(BlockState p_31492_) {
      return !p_31492_.isAir() && !p_31492_.is(BlockTags.WITHER_IMMUNE);
   }

   public void makeInvulnerable() {
      this.setInvulnerableTicks(220);
   }

   public void makeStuckInBlock(BlockState p_31471_, Vec3 p_31472_) {
   }

   public void heal(float p_70691_1_) {
      float f = this.getHelPo();
      if (f > 0.0F) {
         this.setHelPo(f + p_70691_1_);
      }

   }

   public float getHealth() {
      return this.getHelPo() - 1.0F;
   }

   public void setHealth(float v) {
   }

   private void performRangedAttack(int p_82209_1_, double p_82209_2_, double p_82209_4_, double p_82209_6_, boolean p_82209_8_) {
   }

   private double getHeadX(int p_31515_) {
      if (p_31515_ <= 0) {
         return this.getX();
      } else {
         float f = (this.yBodyRot + (float)(180 * (p_31515_ - 1))) * ((float)Math.PI / 180F);
         float f1 = Mth.cos(f);
         return this.getX() + (double)f1 * 1.8;
      }
   }

   private double getHeadY(int p_31517_) {
      return p_31517_ <= 0 ? this.getY() + (double)2.0F : this.getY() + 2.2;
   }

   private double getHeadZ(int p_31519_) {
      if (p_31519_ <= 0) {
         return this.getZ();
      } else {
         float f = (this.yBodyRot + (float)(180 * (p_31519_ - 1))) * ((float)Math.PI / 180F);
         float f1 = Mth.sin(f);
         return this.getZ() + (double)f1 * 1.8;
      }
   }

   private float rotlerp(float p_31443_, float p_31444_, float p_31445_) {
      float f = Mth.wrapDegrees(p_31444_ - p_31443_);
      if (f > p_31445_) {
         f = p_31445_;
      }

      if (f < -p_31445_) {
         f = -p_31445_;
      }

      return p_31443_ + f;
   }

   private void performRangedAttack(int p_31458_, LivingEntity p_31459_) {
      this.performRangedAttack(p_31458_, p_31459_.getX(), p_31459_.getY() + (double)p_31459_.getEyeHeight() * (double)0.5F, p_31459_.getZ(), p_31458_ == 0 && this.rand.nextFloat() < 0.001F);
   }

   public void performRangedAttack(LivingEntity p_31468_, float p_31469_) {
      this.performRangedAttack(0, p_31468_);
   }

   public void checkDespawn() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
         this.discard();
      } else {
         this.noActionTime = 0;
      }

   }

   public boolean addEffect(MobEffectInstance p_182397_, @Nullable Entity p_182398_) {
      return false;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)800.0F).add(Attributes.FLYING_SPEED, 0.6).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ARMOR, (double)4.0F);
   }

   public float getHeadYRot(int p_31447_) {
      return this.yRotHeads[p_31447_];
   }

   public float getHeadXRot(int p_31481_) {
      return this.xRotHeads[p_31481_];
   }

   public int getInvulnerableTicks() {
      return (Integer)this.entityData.get(DATA_ID_INV);
   }

   public void setInvulnerableTicks(int p_31511_) {
      this.entityData.set(DATA_ID_INV, p_31511_);
   }

   public int getAlternativeTarget(int p_31513_) {
      return (Integer)this.entityData.get((EntityDataAccessor)DATA_TARGETS.get(p_31513_));
   }

   public void setAlternativeTarget(int p_31455_, int p_31456_) {
      this.entityData.set((EntityDataAccessor)DATA_TARGETS.get(p_31455_), p_31456_);
   }

   public boolean isPowered() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   protected boolean canRide(Entity p_31508_) {
      return false;
   }

   public boolean canChangeDimensions() {
      return false;
   }

   public boolean canBeAffected(MobEffectInstance p_31495_) {
      return p_31495_.getEffect() == MobEffects.WITHER ? false : super.canBeAffected(p_31495_);
   }

   private boolean crazy_armor(LivingEntity player) {
      if (!(player instanceof Player)) {
         for(ItemStack itemStack : player.getArmorSlots()) {
            if (itemStack == null || !(itemStack.getItem() instanceof C842168) && !(itemStack.getItem() instanceof C845906) && !(itemStack.getItem() instanceof C844295) && !(itemStack.getItem() instanceof C840742) && !(itemStack.getItem() instanceof C847214)) {
               return false;
            }
         }
      }

      return true;
   }

   public boolean hurt(DamageSource p_31461_, float p_31462_) {
      return p_31462_ > 0.0F && this.getInvulnerableTicks() > 0 ? false : super.hurt(p_31461_, p_31462_);
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      ItemEntity itementity = this.spawnAtLocation(Items.NETHER_STAR, 150);
      if (itementity != null) {
         itementity.setExtendedLifetime();
      }

   }

   protected void endPhase() {
      ++this.deathTick;
      this.setNoGravity(true);
      this.setDeltaMovement(Vec3.ZERO);
      this.navigation.stop();
      if (this.deathTick == 2) {
         this.level().playSound((Player)null, this.blockPosition(), SoundEvents.WITHER_DEATH, this.getSoundSource(), 15.0F, 0.8F);
      }

      if (this.deathTick > 2) {
         this.setDeltaMovement(Vec3.ZERO);
      }

      if (this.deathTick > 200) {
         if (!this.isKilled) {
            C843109.saveBossData(1);
         }

         if (!this.level().isClientSide) {
            switch (this.rand.nextInt(4)) {
               case 0:
                  for(int i = 0; i < 500; ++i) {
                     Arrow abstractarrowentity = this.getArrow();
                     abstractarrowentity.shoot(this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F, 1.6F, (float)(24 - this.level().getDifficulty().getId() * 4));
                     this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
                     this.level().addFreshEntity(abstractarrowentity);
                  }
                  break;
               case 1:
                  for(int i = 0; i < 500; ++i) {
                     SmallFireball witherskullentity2 = new SmallFireball(this.level(), this, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F) {
                        protected void onHitEntity(EntityHitResult p_213868_1_) {
                           C843285.setAngryProjectile(p_213868_1_, this);
                           super.onHitEntity(p_213868_1_);
                           if (!this.level().isClientSide) {
                              LightningBolt li = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level());
                              li.setPos(this.getX(), this.getY(), this.getZ());
                              this.level().addFreshEntity(li);
                              Entity entity = p_213868_1_.getEntity();
                              if (!entity.fireImmune()) {
                                 Entity entity1 = this.getOwner();
                                 int i = entity.getRemainingFireTicks();
                                 entity.setSecondsOnFire(5);
                                 boolean flag = true;
                                 flag = entity.hurt(this.level().damageSources().fireball(this, entity1), 5.0F);
                                 if (!flag) {
                                    entity.setRemainingFireTicks(i);
                                 } else if (entity1 instanceof LivingEntity) {
                                    this.doEnchantDamageEffects((LivingEntity)entity1, entity);
                                 }
                              }
                           }

                        }

                        protected void onHitBlock(BlockHitResult p_230299_1_) {
                           super.onHitBlock(p_230299_1_);
                           if (!this.level().isClientSide) {
                              LightningBolt li = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level());
                              li.setPos(this.getX(), this.getY(), this.getZ());
                              this.level().addFreshEntity(li);
                           }

                        }
                     };
                     this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
                     this.level().addFreshEntity(witherskullentity2);
                  }
                  break;
               case 2:
                  for(int i = 0; i < 500; ++i) {
                     WitherSkull witherskullentity2 = new WitherSkull(this.level(), this, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)3.0F) {
                        public void onHitEntity(EntityHitResult r) {
                           C843285.setAngryProjectile(r, this);
                           super.onHitEntity(r);
                        }
                     };
                     this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
                     this.level().addFreshEntity(witherskullentity2);
                  }
                  break;
               case 3:
                  for(int i = 0; i < 150; ++i) {
                     LargeFireball witherskullentity2 = this.getFireball(this.rand.nextGaussian() * (double)1.0F, this.rand.nextGaussian() * (double)3.0F, this.rand.nextGaussian() * (double)1.0F, 3);
                     this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
                     this.level().addFreshEntity(witherskullentity2);
                  }
            }

            boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level(), this);
            this.level().explode((Entity)null, this.getX(), this.getY(), this.getZ(), 7.5F, flag, ExplosionInteraction.TNT);
            this.setOut(RemovalReason.DISCARDED);
         }
      }

   }

   static {
      DATA_TARGET_A = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      DATA_TARGET_B = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      DATA_TARGET_C = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      DATA_TARGETS = ImmutableList.of(DATA_TARGET_A, DATA_TARGET_B, DATA_TARGET_C);
      DATA_ID_INV = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      CRAZY_HEALTH = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.FLOAT);
      AURA_ID = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      AURA_TICK = SynchedEntityData.defineId(C840781.class, EntityDataSerializers.INT);
      LIVING_ENTITY_SELECTOR = (p_31504_) -> p_31504_.getMobType() != MobType.UNDEAD && p_31504_.attackable();
      TARGETING_CONDITIONS = TargetingConditions.forCombat().range((double)20.0F).selector(LIVING_ENTITY_SELECTOR);
   }

   class C843788 extends Goal {
      public C843788() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
      }

      public boolean canUse() {
         return C840781.this.getInvulnerableTicks() > 0;
      }
   }
}


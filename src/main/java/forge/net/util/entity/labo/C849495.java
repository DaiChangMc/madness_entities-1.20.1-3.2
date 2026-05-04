package net.madness.entity.labo;

import com.google.common.base.Predicate;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.madness.damagesource.C840694;
import net.madness.entity.C843285;
import net.madness.entity.C846931;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.entity.weapon.C840490;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.madness.event.event_entity.C845204;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.crazyentity.C843109;
import net.minecraft.crazyentity.C844025;
import net.minecraft.crazyentity.C846853;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class C849495 extends C846931 {
   protected int deathTick;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int flyTime;
   private double velocityZ;
   private double velocityY;
   private double velocityX;
   private static final EntityDataAccessor ATTACK_ID2;
   private static final EntityDataAccessor ATTACK_TICK2;
   private static final EntityDataAccessor ATTACK_ID;
   private static final EntityDataAccessor ATTACK_TICK;
   private static final EntityDataAccessor L_R0_X;
   private static final EntityDataAccessor L_R0_Y;
   private static final EntityDataAccessor L_R0_Z;
   private static final EntityDataAccessor L_R1_X;
   private static final EntityDataAccessor L_R1_Y;
   private static final EntityDataAccessor L_R1_Z;
   private static final EntityDataAccessor L_R2_X;
   private static final EntityDataAccessor L_R2_Y;
   private static final EntityDataAccessor L_R2_Z;
   private static final EntityDataAccessor L_L0_X;
   private static final EntityDataAccessor L_L0_Y;
   private static final EntityDataAccessor L_L0_Z;
   private static final EntityDataAccessor L_L1_X;
   private static final EntityDataAccessor L_L1_Y;
   private static final EntityDataAccessor L_L1_Z;
   private static final EntityDataAccessor L_L2_X;
   private static final EntityDataAccessor L_L2_Y;
   private static final EntityDataAccessor L_L2_Z;
   private static final Predicate NOT_UNDEAD;

   public C849495(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.setSize(0.6F, 1.8F);
      this.xpReward = 300000;
      this.setHelPo(this.getMaxHelPo());
      C844025.map.put(C844025.BLACK_WHITE, true);
   }

   public boolean isSafeAccessor(EntityDataAccessor e) {
      return e == ATTACK_ID2 || e == ATTACK_TICK2 || e == ATTACK_ID || e == ATTACK_TICK || e == L_R0_Z || e == L_R1_Z || e == L_R2_Z || e == L_L0_Z || e == L_L1_Z || e == L_L2_Z;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(2, new C847063(this, 1.2));
      this.targetSelector.addGoal(0, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, NOT_UNDEAD));
   }

   public float getMaxHelPo() {
      if (C846853.getFixedBoi) {
         return 83125.0F;
      } else {
         return C846853.dawnOnTheWorld ? 77500.0F : 65000.0F;
      }
   }

   public boolean m_601939_() {
      return !C842411.m_692351_();
   }

   protected void endPhase() {
      ++this.deathTick;
      if (this.deathTick == 1) {
         C844025.map.put(C844025.BLACK_WHITE, false);
      }

      this.setNoGravity(false);
      if (this.deathTick > 500 && !this.level().isClientSide) {
         this.setOut(RemovalReason.DISCARDED);
      }

   }

   public C848610 enemytype() {
      return C848610.CRAZYBOSS;
   }

   public C842167 getMode() {
      return C842167.FRENZY;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ATTACK_ID2, 0);
      this.entityData.define(ATTACK_TICK2, 0);
      this.entityData.define(ATTACK_ID, 0);
      this.entityData.define(ATTACK_TICK, 0);
      this.entityData.define(L_L0_X, 0.0F);
      this.entityData.define(L_L0_Y, 0.0F);
      this.entityData.define(L_L0_Z, 0.0F);
      this.entityData.define(L_R0_X, 0.0F);
      this.entityData.define(L_R0_Y, 0.0F);
      this.entityData.define(L_R0_Z, 0.0F);
      this.entityData.define(L_L1_X, 0.0F);
      this.entityData.define(L_L1_Y, 0.0F);
      this.entityData.define(L_L1_Z, 0.0F);
      this.entityData.define(L_R1_X, 0.0F);
      this.entityData.define(L_R1_Y, 0.0F);
      this.entityData.define(L_R1_Z, 0.0F);
      this.entityData.define(L_L2_X, 0.0F);
      this.entityData.define(L_L2_Y, 0.0F);
      this.entityData.define(L_L2_Z, 0.0F);
      this.entityData.define(L_R2_X, 0.0F);
      this.entityData.define(L_R2_Y, 0.0F);
      this.entityData.define(L_R2_Z, 0.0F);
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putInt("a_id2", this.getAttackID2());
      p_70037_1_.putInt("a_Tick2", this.getAttackTick2());
      p_70037_1_.putInt("a_id", this.m_695198_());
      p_70037_1_.putInt("a_Tick", this.m_696298_());
      p_70037_1_.putFloat("LL0X", this.getAngle(0, 0));
      p_70037_1_.putFloat("LL0Y", this.getAngle(0, 1));
      p_70037_1_.putFloat("LL0Z", this.getAngle(0, 2));
      p_70037_1_.putFloat("LL1X", this.getAngle(1, 0));
      p_70037_1_.putFloat("LL1Y", this.getAngle(1, 1));
      p_70037_1_.putFloat("LL1Z", this.getAngle(1, 2));
      p_70037_1_.putFloat("LL2X", this.getAngle(2, 0));
      p_70037_1_.putFloat("LL2Y", this.getAngle(2, 1));
      p_70037_1_.putFloat("LL2Z", this.getAngle(2, 2));
      p_70037_1_.putFloat("LR0X", this.getAngle(3, 0));
      p_70037_1_.putFloat("LR0Y", this.getAngle(3, 1));
      p_70037_1_.putFloat("LR0Z", this.getAngle(3, 2));
      p_70037_1_.putFloat("LR1X", this.getAngle(4, 0));
      p_70037_1_.putFloat("LR1Y", this.getAngle(4, 1));
      p_70037_1_.putFloat("LR1Z", this.getAngle(4, 2));
      p_70037_1_.putFloat("LR2X", this.getAngle(5, 0));
      p_70037_1_.putFloat("LR2Y", this.getAngle(5, 1));
      p_70037_1_.putFloat("LR2Z", this.getAngle(5, 2));
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setAttackID2(p_70037_1_.getInt("a_id2"));
      this.setAttackTick2(p_70037_1_.getInt("a_Tick2"));
      this.setAttackID(p_70037_1_.getInt("a_id"));
      this.setAttackTick(p_70037_1_.getInt("a_Tick"));
      this.setAngle(0, 0, p_70037_1_.getFloat("LL0X"));
      this.setAngle(0, 1, p_70037_1_.getFloat("LL0Y"));
      this.setAngle(0, 2, p_70037_1_.getFloat("LL0Z"));
      this.setAngle(1, 0, p_70037_1_.getFloat("LL1X"));
      this.setAngle(1, 1, p_70037_1_.getFloat("LL1Y"));
      this.setAngle(1, 2, p_70037_1_.getFloat("LL1Z"));
      this.setAngle(2, 0, p_70037_1_.getFloat("LL2X"));
      this.setAngle(2, 1, p_70037_1_.getFloat("LL2Y"));
      this.setAngle(2, 2, p_70037_1_.getFloat("LL2Z"));
      this.setAngle(3, 0, p_70037_1_.getFloat("LR0X"));
      this.setAngle(3, 1, p_70037_1_.getFloat("LR0Y"));
      this.setAngle(3, 2, p_70037_1_.getFloat("LR0Z"));
      this.setAngle(4, 0, p_70037_1_.getFloat("LR1X"));
      this.setAngle(4, 1, p_70037_1_.getFloat("LR1Y"));
      this.setAngle(4, 2, p_70037_1_.getFloat("LR1Z"));
      this.setAngle(5, 0, p_70037_1_.getFloat("LR2X"));
      this.setAngle(5, 1, p_70037_1_.getFloat("LR2Y"));
      this.setAngle(5, 2, p_70037_1_.getFloat("LR2Z"));
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return (SoundEvent)C843086.SE_CRAZY_BOSS_HIT.get();
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.WITHER_DEATH;
   }

   public int m_696298_() {
      return (Integer)this.entityData.get(ATTACK_TICK);
   }

   public int m_695198_() {
      return (Integer)this.entityData.get(ATTACK_ID);
   }

   protected void setAttackTick(int a) {
      this.entityData.set(ATTACK_TICK, a);
   }

   protected void setAttackID(int a) {
      this.entityData.set(ATTACK_ID, a);
   }

   public int getAttackTick2() {
      return (Integer)this.entityData.get(ATTACK_TICK2);
   }

   public int getAttackID2() {
      return (Integer)this.entityData.get(ATTACK_ID2);
   }

   protected void setAttackTick2(int a) {
      this.entityData.set(ATTACK_TICK2, a);
   }

   protected void setAttackID2(int a) {
      this.entityData.set(ATTACK_ID2, a);
   }

   public float getAngle(int id, int xyz) {
      switch (xyz) {
         case 0:
            switch (id) {
               case 0 -> {
                  return (Float)this.entityData.get(L_L0_X);
               }
               case 1 -> {
                  return (Float)this.entityData.get(L_L1_X);
               }
               case 2 -> {
                  return (Float)this.entityData.get(L_L2_X);
               }
               case 3 -> {
                  return (Float)this.entityData.get(L_R0_X);
               }
               case 4 -> {
                  return (Float)this.entityData.get(L_R1_X);
               }
               case 5 -> {
                  return (Float)this.entityData.get(L_R2_X);
               }
               default -> {
                  return 0.0F;
               }
            }
         case 1:
            switch (id) {
               case 0 -> {
                  return (Float)this.entityData.get(L_L0_Y);
               }
               case 1 -> {
                  return (Float)this.entityData.get(L_L1_Y);
               }
               case 2 -> {
                  return (Float)this.entityData.get(L_L2_Y);
               }
               case 3 -> {
                  return (Float)this.entityData.get(L_R0_Y);
               }
               case 4 -> {
                  return (Float)this.entityData.get(L_R1_Y);
               }
               case 5 -> {
                  return (Float)this.entityData.get(L_R2_Y);
               }
               default -> {
                  return 0.0F;
               }
            }
         case 2:
            switch (id) {
               case 0 -> {
                  return (Float)this.entityData.get(L_L0_Z);
               }
               case 1 -> {
                  return (Float)this.entityData.get(L_L1_Z);
               }
               case 2 -> {
                  return (Float)this.entityData.get(L_L2_Z);
               }
               case 3 -> {
                  return (Float)this.entityData.get(L_R0_Z);
               }
               case 4 -> {
                  return (Float)this.entityData.get(L_R1_Z);
               }
               case 5 -> {
                  return (Float)this.entityData.get(L_R2_Z);
               }
            }
      }

      return 0.0F;
   }

   protected void setAngle(int id, int xyz, float a) {
      switch (xyz) {
         case 0:
            switch (id) {
               case 0:
                  this.entityData.set(L_L0_X, a);
                  return;
               case 1:
                  this.entityData.set(L_L1_X, a);
                  return;
               case 2:
                  this.entityData.set(L_L2_X, a);
                  return;
               case 3:
                  this.entityData.set(L_R0_X, a);
                  return;
               case 4:
                  this.entityData.set(L_R1_X, a);
                  return;
               case 5:
                  this.entityData.set(L_R2_X, a);
                  return;
               default:
                  return;
            }
         case 1:
            switch (id) {
               case 0:
                  this.entityData.set(L_L0_Y, a);
                  return;
               case 1:
                  this.entityData.set(L_L1_Y, a);
                  return;
               case 2:
                  this.entityData.set(L_L2_Y, a);
                  return;
               case 3:
                  this.entityData.set(L_R0_Y, a);
                  return;
               case 4:
                  this.entityData.set(L_R1_Y, a);
                  return;
               case 5:
                  this.entityData.set(L_R2_Y, a);
                  return;
               default:
                  return;
            }
         case 2:
            switch (id) {
               case 0 -> this.entityData.set(L_L0_Z, a);
               case 1 -> this.entityData.set(L_L1_Z, a);
               case 2 -> this.entityData.set(L_L2_Z, a);
               case 3 -> this.entityData.set(L_R0_Z, a);
               case 4 -> this.entityData.set(L_R1_Z, a);
               case 5 -> this.entityData.set(L_R2_Z, a);
            }
      }

   }

   public void tick() {
      super.tick();
   }

   public void aiStep() {
      super.aiStep();
      if (Minecraft.getInstance().player != null) {
         C844025.mapValue.put(C844025.BLACK_WHITE, Math.min(35.0F / (float)Math.max(0.01, (double)this.distanceTo(Minecraft.getInstance().player)), 1.0F));
      }

   }

   public void addRotDegree(int id, double axs, double ays, double azs, double bxs, double bys, double bzs, int ti, int nt) {
      double ax = Math.toRadians(axs);
      double ay = Math.toRadians(ays);
      double az = Math.toRadians(azs);
      double bx = Math.toRadians(bxs);
      double by = Math.toRadians(bys);
      double bz = Math.toRadians(bzs);
      this.setAngle(id, 0, (float)(ax - (ax - bx) / (double)ti * (double)nt));
      this.setAngle(id, 1, (float)(ay - (ay - by) / (double)ti * (double)nt));
      this.setAngle(id, 2, (float)(az - (az - bz) / (double)ti * (double)nt));
   }

   protected void customServerAiStep() {
      try {
         super.customServerAiStep();
         if (((ServerLevel)this.level()).getLevelData().isRaining() && this.tickCount % 100 == 0) {
            for(int i = 0; i < 8; ++i) {
               C845204 s = new C845204((EntityType)C843086.Sphere.get(), this.level);
               float t = (float)i * 5.0F;
               float k = (float)i * 0.15F;
               s.setR(0.5F);
               s.setG(0.0F);
               s.setB(0.0F);
               s.setA((float)Math.pow((double)(6.0F - k), (double)2.0F));
               s.initialSize(0.0F);
               s.setDeathTick(18 + (int)t);
               s.setSizeUpTick((int)t);
               s.setScaleSpeed(10.4F + (float)i * 1.55F);
               s.setNoGravity(true);
               s.setPos(this.getX(), this.getY(), this.getZ());
               this.level.addFreshEntity(s);
            }

            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_DEATH, this.getSoundSource(), 10.0F, 0.2F + this.rand.nextFloat() * 0.4F);
            List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)100.0F, (double)100.0F, (double)100.0F));
            list3333.remove(this);
            if (list3333 != null && !list3333.isEmpty()) {
               for(LivingEntity l : list3333) {
                  double dx = Math.max((double)1.0F, this.getX() - l.getX());
                  double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                  l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                  if (this.getHealth() < this.getMaxHealth() / 5.0F) {
                     l.setSecondsOnFire(10000);
                  }

                  this.hurt(l, C840694.causeMobDamage(this), l.getMaxHealth() * 0.9F);
                  l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200000, 100));
                  l.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2000, 5));
                  l.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2000, 5));
               }
            }

            ((ServerLevel)this.level()).getLevelData().setRaining(false);
         }

         double ga = (double)6.0F;
         float da = 1200.0F * (float)(this.getTags().contains("Half") ? 2 : 1);
         if (this.getAttackTick2() > 0) {
            this.setAttackTick2(this.getAttackTick2() - 1);
         }

         if (this.getAttackID2() == 1) {
            if (this.getAttackTick2() == 22) {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_CRAZY_BOSS_SLASH.get(), this.getSoundSource(), 10.0F, 1.0F);
               List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)10.0F, (double)10.0F, (double)10.0F).move(this.getForward().x * ga, this.getForward().y * ga, this.getForward().z * ga));
               list3333.remove(this);
               if (list3333 != null && !list3333.isEmpty()) {
                  for(LivingEntity l : list3333) {
                     double dx = Math.max((double)1.0F, this.getX() - l.getX());
                     double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                     l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                     if (this.getHealth() < this.getMaxHealth() / 5.0F) {
                        l.setSecondsOnFire(10);
                     }

                     if (!(l instanceof Player)) {
                        if (C841676.isMCreator(l)) {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.1F, 0, da);
                        } else {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.01F, 0, da);
                        }
                     } else {
                        l.hurt(C840694.causeMobDamage(this), da);
                     }

                     l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100));
                  }
               }
            }

            if (this.getAttackTick2() >= 30) {
               int ti = 5;
               int nt = 35;
               this.addRotDegree(3, (double)56.0F, (double)-30.0F, (double)0.0F, 91.79, (double)-32.25F, 58.24, ti, nt - this.getAttackTick2());
               this.addRotDegree(4, 78.4, (double)0.0F, (double)0.0F, 33.6, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               this.addRotDegree(5, -125.58, (double)0.0F, (double)0.0F, -38.22, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
            } else if (this.getAttackTick2() < 25) {
               if (this.getAttackTick2() >= 20) {
                  int ti = 5;
                  int nt = 25;
                  this.addRotDegree(3, 91.79, (double)-32.25F, 58.24, -42.74, -0.86, 82.88, ti, nt - this.getAttackTick2());
                  this.addRotDegree(4, 33.6, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(5, -38.22, (double)0.0F, (double)0.0F, -38.22, 33.61, (double)0.0F, ti, nt - this.getAttackTick2());
               } else if (this.getAttackTick2() < 10 && this.getAttackTick2() >= 5) {
                  int ti = 5;
                  int nt = 10;
                  this.addRotDegree(3, -42.74, -0.86, 82.88, (double)56.0F, (double)-30.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(4, (double)0.0F, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(5, -38.22, 33.61, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               }
            }

            if (this.getAttackTick2() == 2) {
               this.setAttackID2(0);
            }
         }

         if (this.getAttackID2() == 2) {
            if (this.getAttackTick2() == 26) {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_CRAZY_BOSS_SLASH.get(), this.getSoundSource(), 10.0F, 1.0F);
               List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)10.0F, (double)10.0F, (double)10.0F).move(this.getForward().x * ga, this.getForward().y * ga, this.getForward().z * ga));
               list3333.remove(this);
               if (list3333 != null && !list3333.isEmpty()) {
                  for(LivingEntity l : list3333) {
                     double dx = Math.max((double)1.0F, this.getX() - l.getX());
                     double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                     l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                     if (this.getHealth() < this.getMaxHealth() / 5.0F) {
                        l.setSecondsOnFire(10);
                     }

                     if (!(l instanceof Player)) {
                        if (C841676.isMCreator(l)) {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.1F, 0, da);
                        } else {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.01F, 0, da);
                        }
                     } else {
                        l.hurt(C840694.causeMobDamage(this), da);
                     }

                     l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100));
                  }
               }
            }

            if (this.getAttackTick2() >= 35) {
               int ti = 5;
               int nt = 40;
               this.addRotDegree(0, (double)56.0F, (double)-150.0F, (double)0.0F, 118.72, (double)-150.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               this.addRotDegree(1, 78.4, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               this.addRotDegree(2, -125.58, (double)0.0F, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
            } else if (this.getAttackTick2() < 30) {
               if (this.getAttackTick2() >= 25) {
                  int ti = 5;
                  int nt = 30;
                  this.addRotDegree(0, 118.72, (double)-150.0F, (double)0.0F, -51.65, -154.47, 82.96, ti, nt - this.getAttackTick2());
                  this.addRotDegree(1, 78.4, (double)0.0F, (double)0.0F, (double)20.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(2, -125.58, (double)0.0F, (double)0.0F, (double)-15.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               } else if (this.getAttackTick2() < 10 && this.getAttackTick2() >= 5) {
                  int ti = 5;
                  int nt = 10;
                  this.addRotDegree(0, -51.65, -154.47, 82.96, (double)56.0F, (double)-150.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(1, (double)20.0F, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(2, (double)-15.0F, (double)0.0F, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               }
            }

            if (this.getAttackTick2() == 2) {
               this.setAttackID2(0);
            }
         }

         if (this.getAttackID2() == 3) {
            if (this.getAttackTick2() == 34 || this.getAttackTick2() == 17) {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_CRAZY_BOSS_SLASH.get(), this.getSoundSource(), 10.0F, 1.0F);
               List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)10.0F, (double)10.0F, (double)10.0F).move(this.getForward().x * ga, this.getForward().y * ga, this.getForward().z * ga));
               list3333.remove(this);
               if (list3333 != null && !list3333.isEmpty()) {
                  for(LivingEntity l : list3333) {
                     double dx = Math.max((double)1.0F, this.getX() - l.getX());
                     double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                     l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                     if (this.getHealth() < this.getMaxHealth() / 5.0F) {
                        l.setSecondsOnFire(10);
                     }

                     if (!(l instanceof Player)) {
                        if (C841676.isMCreator(l)) {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.1F, 0, da);
                        } else {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.01F, 0, da);
                        }
                     } else {
                        l.hurt(C840694.causeMobDamage(this), da);
                     }

                     if (!l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100)) && !(l instanceof Player)) {
                        l.addTag("unhealed");
                     }
                  }
               }
            }

            if (this.getAttackTick2() >= 41) {
               int ti = 4;
               int nt = 45;
               this.addRotDegree(3, (double)56.0F, (double)-30.0F, (double)0.0F, 91.79, (double)-32.25F, 58.24, ti, nt - this.getAttackTick2());
               this.addRotDegree(4, 78.4, (double)0.0F, (double)0.0F, 33.6, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
               this.addRotDegree(5, -125.58, (double)0.0F, (double)0.0F, -38.22, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
            } else if (this.getAttackTick2() < 37) {
               if (this.getAttackTick2() >= 33) {
                  int ti = 4;
                  int nt = 37;
                  this.addRotDegree(3, 91.79, (double)-32.25F, 58.24, -42.74, -0.86, 82.88, ti, nt - this.getAttackTick2());
                  this.addRotDegree(4, 33.6, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  this.addRotDegree(5, -38.22, (double)0.0F, (double)0.0F, -38.22, 33.61, (double)0.0F, ti, nt - this.getAttackTick2());
               } else if (this.getAttackTick2() < 29) {
                  if (this.getAttackTick2() >= 25) {
                     int ti = 5;
                     int nt = 29;
                     this.addRotDegree(3, -42.74, -0.86, 82.88, (double)56.0F, (double)-30.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     this.addRotDegree(4, (double)0.0F, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     this.addRotDegree(5, -38.22, 33.61, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     this.addRotDegree(0, (double)56.0F, (double)-150.0F, (double)0.0F, 118.72, (double)-150.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     this.addRotDegree(1, 78.4, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     this.addRotDegree(2, -125.58, (double)0.0F, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                  } else if (this.getAttackTick2() < 19) {
                     if (this.getAttackTick2() >= 15) {
                        int ti = 4;
                        int nt = 19;
                        this.addRotDegree(0, 118.72, (double)-150.0F, (double)0.0F, -51.65, -154.47, 82.96, ti, nt - this.getAttackTick2());
                        this.addRotDegree(1, 78.4, (double)0.0F, (double)0.0F, (double)20.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                        this.addRotDegree(2, -125.58, (double)0.0F, (double)0.0F, (double)-15.0F, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     } else if (this.getAttackTick2() < 9 && this.getAttackTick2() >= 5) {
                        int ti = 4;
                        int nt = 9;
                        this.addRotDegree(0, -51.65, -154.47, 82.96, (double)56.0F, (double)-150.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                        this.addRotDegree(1, (double)20.0F, (double)0.0F, (double)0.0F, 78.4, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                        this.addRotDegree(2, (double)-15.0F, (double)0.0F, (double)0.0F, -125.58, (double)0.0F, (double)0.0F, ti, nt - this.getAttackTick2());
                     }
                  }
               }
            }

            if (this.getAttackTick2() == 2) {
               this.setAttackID2(0);
            }
         }

         if (this.m_696298_() == 0 && this.m_695198_() == 0) {
            switch (this.rand.nextInt(3)) {
               case 0 -> this.setAttackID(1);
               case 1 -> this.setAttackID(2);
               case 2 -> this.setAttackID(3);
            }
         }

         if (this.m_695198_() > 0) {
            this.setAttackTick(this.m_696298_() + 1);
         }

         if (this.getTarget() != null && this.m_695198_() == 1) {
            if (this.m_696298_() % 50 == 0) {
               this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_SHOOT, this.getSoundSource(), 10.0F, 0.6F);
               double d0 = this.distanceToSqr(this.getTarget());
               double d1 = this.getTarget().getX() - this.getX();
               double d2 = this.getTarget().getY((double)0.5F) - this.getY((double)1.0F);
               double d3 = this.getTarget().getZ() - this.getZ();
               float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;

               for(int i = 0; i < 10; ++i) {
                  LargeFireball smallfireballentity2 = new LargeFireball(this.level(), this, d1 + this.getRandom().nextGaussian() * (double)f, d2, d3 + this.getRandom().nextGaussian() * (double)f, 3) {
                     public boolean hurt(DamageSource p_70097_1_, float p_70097_2_) {
                        return false;
                     }

                     protected boolean canHitEntity(Entity p_36842_) {
                        return super.canHitEntity(p_36842_) && !p_36842_.noPhysics && !(p_36842_ instanceof Fireball);
                     }

                     public void onHitEntity(EntityHitResult r) {
                        if (r.getEntity() instanceof LivingEntity && !(r.getEntity() instanceof Player)) {
                           if (C841676.isMCreator(r.getEntity())) {
                              C841676.forceHurt(this.level.damageSources().mobAttack((LivingEntity)this.getOwner()), (LivingEntity)r.getEntity(), 20.0F, 0, 15.0F);
                           } else {
                              C841676.forceHurt(this.level.damageSources().mobAttack((LivingEntity)this.getOwner()), (LivingEntity)r.getEntity(), 2.0F, 0, 15.0F);
                           }
                        }

                        if (C842411.m_692351_() && r.getEntity() != null && !(r.getEntity() instanceof C843285)) {
                           r.getEntity().hurt(C840694.causeMobDamage((C843285)this.getOwner()), Float.MAX_VALUE);
                        }

                        super.onHitEntity(r);
                     }
                  };
                  smallfireballentity2.setPos(smallfireballentity2.getX() + this.getViewVector(1.0F).x * (double)8.0F, this.getY((double)1.0F) + (double)0.5F, smallfireballentity2.getZ() + this.getViewVector(1.0F).z * (double)8.0F);
                  this.level().addFreshEntity(smallfireballentity2);
               }
            }

            if (this.m_696298_() > 200) {
               this.setAttackTick(0);
               this.setAttackID(0);
            }
         }

         if (this.getTarget() != null && this.m_695198_() == 2) {
            this.removeTag("Fly");
            if (this.m_696298_() % 50 == 0) {
               double d0 = this.distanceToSqr(this.getTarget());
               double d1 = this.getTarget().getX() - this.getX();
               double d2 = this.getTarget().getY((double)0.5F) - this.getY((double)1.0F);
               double d3 = this.getTarget().getZ() - this.getZ();
               float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;
               double time = (double)5.5F;
               double velocityX = d1 / time;
               double var10000 = d2 / time;
               double velocityZ = d3 / time;
               double jumpHeight = (double)13.0F;
               double gravity = 0.08;
               double velocityY = Math.sqrt((double)2.0F * gravity * jumpHeight);
               this.setDeltaMovement(velocityX, velocityY, velocityZ);
            }

            if (this.m_696298_() % 50 == 8 && !this.onGround()) {
               this.addTag("J");
            }

            if (this.m_696298_() > 200) {
               this.addTag("Fly");
               this.setAttackTick(0);
               this.setAttackID(0);
            }
         }

         if (this.getTarget() != null && this.m_695198_() == 3) {
            if (this.m_696298_() == 1 || this.m_696298_() == 46 || this.m_696298_() == 91 || this.m_696298_() == 136) {
               this.setAttackID2(3);
               this.setAttackTick2(45);
            }

            if (this.getAttackTick2() == 34 || this.getAttackTick2() == 17 || this.getAttackTick2() == 79 || this.getAttackTick2() == 62 || this.getAttackTick2() == 124 || this.getAttackTick2() == 107 || this.getAttackTick2() == 169 || this.getAttackTick2() == 152) {
               double d0 = this.distanceToSqr(this.getTarget());
               double d1 = this.getTarget().getX() - this.getX();
               double d2 = this.getTarget().getY((double)0.5F) - this.getY(0.2);
               double d3 = this.getTarget().getZ() - this.getZ();
               float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;
               if (this.getAttackTick2() == 34) {
               }

               for(int i = 0; i < 1; ++i) {
                  C840490 smallfireballentity2 = new C840490(this.level(), d1 + this.getRandom().nextGaussian() * (double)f, d2, d3 + this.getRandom().nextGaussian() * (double)f);
                  smallfireballentity2.setOwner(this);
                  smallfireballentity2.setPos(this.getX() + this.getViewVector(1.0F).x * (double)8.0F, this.getY(0.2) + (double)0.5F, this.getZ() + this.getViewVector(1.0F).z * (double)8.0F);
                  this.level().addFreshEntity(smallfireballentity2);
               }
            }

            if (this.m_696298_() > 100) {
               this.setAttackTick(0);
               this.setAttackID(0);
            }
         }

         if (this.getTags().contains("Half") && this.getTarget() != null) {
            if (this.tickCount % 100 == 0) {
               this.targetX = this.getTarget().getX() + (double)this.rand.nextInt(80) - (double)40.0F;
               this.targetY = this.getTarget().getY() + (double)this.rand.nextInt(50);
               this.targetZ = this.getTarget().getZ() + (double)this.rand.nextInt(80) - (double)40.0F;
               this.addTag("canReset");
               this.flyTime = 0;
            }

            this.setNoGravity(this.getTags().contains("Fly"));
            double d1 = this.targetX - this.getX();
            double d2 = this.targetY - this.getY((double)1.0F);
            double d3 = this.targetZ - this.getZ();
            double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
            this.flyTime = this.flyTime > 0 ? --this.flyTime : 0;
            float targetYaw = (float)Math.toDegrees(Math.atan2(d3, d1)) - 90.0F;
            this.setYBodyRot(targetYaw);
            this.setRot(targetYaw, this.getXRot());
            this.yRotO = targetYaw;
            if (dis < (double)5.0F) {
               if (this.flyTime <= 0) {
                  this.flyTime = 3;
               }
            } else if (this.getTags().contains("canReset") && this.getTags().contains("Fly")) {
               this.velocityX += d1 / dis * 0.3;
               this.velocityY += d2 / dis * 0.3;
               this.velocityZ += d3 / dis * 0.3;
               this.setDeltaMovement(this.velocityX, this.velocityY, this.velocityZ);
            }

            this.velocityX *= 0.9;
            this.velocityY *= 0.9;
            this.velocityZ *= 0.9;
            if (this.flyTime == 1) {
               this.tickCount = 99;
            }
         } else if (this.getTarget() == null) {
            this.heal(1.0F);
            this.setNoGravity(false);
            if ((double)this.getHelPo() > (double)this.getMaxHelPo() * (double)0.5F && this.getTags().contains("Half")) {
               this.removeTag("Half");
               this.removeTag("J");
               this.setNoGravity(false);
            }
         }

         if ((double)this.getHelPo() < (double)this.getMaxHelPo() * (double)0.5F && !this.getTags().contains("Half")) {
            this.addTag("Half");
         }

         if (this.getTags().contains("J") && this.onGround()) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_CRAZY_BOSS_LAND.get(), this.getSoundSource(), 10.0F, 1.0F);
            List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)10.0F, (double)10.0F, (double)10.0F));
            list3333.remove(this);
            if (list3333 != null && !list3333.isEmpty()) {
               for(LivingEntity l : list3333) {
                  double dx = Math.max((double)1.0F, this.getX() - l.getX());
                  double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                  l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                  l.hurt(C840694.causeMobDamage(this), 40.0F);
               }
            }

            for(int x = -15; x <= 15; ++x) {
               for(int y = 0; y <= 15; ++y) {
                  for(int z = -15; z <= 15; ++z) {
                     BlockPos pos = new BlockPos((int)(this.getX() + (double)x), (int)(this.getY() + (double)y), (int)(this.getZ() + (double)z));
                     if (!this.level().isEmptyBlock(pos)) {
                        this.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                     }
                  }
               }
            }

            this.removeTag("J");
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void checkDespawn() {
   }

   public boolean isPushable() {
      return !this.isAlive();
   }

   public boolean canBeCollidedWith() {
      return this.isAlive();
   }

   protected void dropXP(int xp) {
      if (!this.level().isClientSide) {
         while(xp > 0) {
            int i = ExperienceOrb.getExperienceValue(xp);
            xp -= i;
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), i));
         }
      }

   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof Player && ((Player)source.getEntity()).getMainHandItem().getItem().equals(C843086.OmegaSword.get())) {
         amount *= 1.7F;
      }

      try {
         this.removeAllEffects();
      } catch (Exception var4) {
      }

      Entity entity = source.getEntity();
      return super.hurt(source, amount);
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.isKilled) {
         C843109.saveBossData(2);
      }

      if (p_213333_1_.getEntity() instanceof Player && !this.level().isClientSide) {
         for(int count = 250; count > 0; --count) {
            switch (this.rand.nextInt(11)) {
               case 0:
                  this.spawnAtLocation(Items.GOLD_INGOT, this.rand.nextInt(5));
                  break;
               case 1:
                  this.spawnAtLocation(Items.EMERALD, this.rand.nextInt(3));
                  break;
               case 2:
                  this.spawnAtLocation(Items.GOLD_NUGGET, this.rand.nextInt(6));
                  break;
               case 3:
                  this.spawnAtLocation(Items.IRON_NUGGET, this.rand.nextInt(9));
                  break;
               case 4:
                  this.spawnAtLocation(Items.DIAMOND, this.rand.nextInt(9));
                  break;
               case 5:
                  this.spawnAtLocation(Items.ENCHANTED_GOLDEN_APPLE, this.rand.nextInt(9));
               case 6:
               case 7:
               case 8:
               case 9:
               default:
                  break;
               case 10:
                  int j = 0;

                  while(j < 25) {
                     int randomInt = this.rand.nextInt(ForgeRegistries.ITEMS.getValues().size());
                     Item it = Item.byId(randomInt).asItem();
                     if (it != null && it != C843086.CrazySword2.get()) {
                        ++j;
                        ItemEntity item = this.spawnAtLocation(it, this.rand.nextInt(15));
                        double x = this.getX() + this.rand.nextGaussian() * (double)5.0F;
                        double y = this.getY() + this.rand.nextGaussian() * (double)5.0F;
                        double z = this.getZ() + this.rand.nextGaussian() * (double)5.0F;
                        if (item != null) {
                           item.setPos(x, y, z);
                        }
                     }
                  }
            }
         }
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)65000.0F).add(Attributes.MOVEMENT_SPEED, (double)0.3F).add(Attributes.FOLLOW_RANGE, (double)120.0F).add(Attributes.ARMOR, (double)17.0F).add(Attributes.ATTACK_DAMAGE, (double)17.0F);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   static {
      ATTACK_ID2 = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.INT);
      ATTACK_TICK2 = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.INT);
      ATTACK_ID = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.INT);
      ATTACK_TICK = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.INT);
      L_R0_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R0_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R0_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R1_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R1_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R1_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R2_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R2_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_R2_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L0_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L0_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L0_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L1_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L1_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L1_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L2_X = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L2_Y = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      L_L2_Z = SynchedEntityData.defineId(C849495.class, EntityDataSerializers.FLOAT);
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            boolean f = p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).attackable() || p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
            return f;
         }
      };
   }

   public class C847063 extends Goal {
      protected final C849495 mob;
      private final double speedModifier;
      private final boolean followingTargetEvenIfNotSeen;
      private Path path;
      private double pathedTargetX;
      private double pathedTargetY;
      private double pathedTargetZ;
      private int ticksUntilNextPathRecalculation;
      private int ticksUntilNextAttack;
      private final int attackInterval = 20;
      private long lastCanUseCheck;
      private int failedPathFindingPenalty = 0;
      private boolean canPenalize = false;

      public C847063(C849495 p_i1636_1_, double p_i1636_2_) {
         this.mob = p_i1636_1_;
         this.speedModifier = p_i1636_2_;
         this.followingTargetEvenIfNotSeen = true;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         long i = this.mob.level().getGameTime();
         if (i - this.lastCanUseCheck < 20L) {
            return false;
         } else {
            this.lastCanUseCheck = i;
            LivingEntity livingentity = this.mob.getTarget();
            if (livingentity == null) {
               return false;
            } else if (!livingentity.isAlive()) {
               return false;
            } else if (this.canPenalize) {
               if (--this.ticksUntilNextPathRecalculation <= 0) {
                  this.path = this.mob.getNavigation().createPath(livingentity, 0);
                  this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);
                  return this.path != null;
               } else {
                  return true;
               }
            } else {
               this.path = this.mob.getNavigation().createPath(livingentity, 0);
               if (this.path != null) {
                  return true;
               } else {
                  return this.getAttackReachSqr(livingentity) >= this.mob.distanceToSqr(livingentity.getX(), livingentity.getY(), livingentity.getZ());
               }
            }
         }
      }

      public boolean canContinueToUse() {
         LivingEntity livingentity = this.mob.getTarget();
         if (livingentity == null) {
            return false;
         } else if (!livingentity.isAlive()) {
            return false;
         } else if (!this.followingTargetEvenIfNotSeen) {
            return !this.mob.getNavigation().isDone();
         } else if (!this.mob.isWithinRestriction(livingentity.blockPosition())) {
            return false;
         } else {
            return !(livingentity instanceof Player) || !livingentity.isSpectator() && !((Player)livingentity).isCreative();
         }
      }

      public void start() {
         this.mob.getNavigation().moveTo(this.path, this.speedModifier);
         this.mob.setAggressive(true);
         this.ticksUntilNextPathRecalculation = 0;
         this.ticksUntilNextAttack = 0;
      }

      public void stop() {
         LivingEntity livingentity = this.mob.getTarget();
         if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingentity)) {
            this.mob.setTarget((LivingEntity)null);
         }

         this.mob.setAggressive(false);
         this.mob.getNavigation().stop();
      }

      public void tick() {
         LivingEntity livingentity = this.mob.getTarget();
         this.mob.getLookControl().setLookAt(livingentity, 30.0F, 30.0F);
         double d0 = this.mob.distanceToSqr(livingentity.getX(), livingentity.getY(), livingentity.getZ());
         this.ticksUntilNextPathRecalculation = Math.max(this.ticksUntilNextPathRecalculation - 1, 0);
         if ((this.followingTargetEvenIfNotSeen || this.mob.getSensing().hasLineOfSight(livingentity)) && this.ticksUntilNextPathRecalculation <= 0 && (this.pathedTargetX == (double)0.0F && this.pathedTargetY == (double)0.0F && this.pathedTargetZ == (double)0.0F || livingentity.distanceToSqr(this.pathedTargetX, this.pathedTargetY, this.pathedTargetZ) >= (double)1.0F || this.mob.getRandom().nextFloat() < 0.05F)) {
            this.pathedTargetX = livingentity.getX();
            this.pathedTargetY = livingentity.getY();
            this.pathedTargetZ = livingentity.getZ();
            this.ticksUntilNextPathRecalculation = 4 + this.mob.getRandom().nextInt(7);
            if (this.canPenalize) {
               this.ticksUntilNextPathRecalculation += this.failedPathFindingPenalty;
               if (this.mob.getNavigation().getPath() != null) {
                  Node finalPathPoint = this.mob.getNavigation().getPath().getEndNode();
                  if (finalPathPoint != null && livingentity.distanceToSqr((double)finalPathPoint.x, (double)finalPathPoint.y, (double)finalPathPoint.z) < (double)1.0F) {
                     this.failedPathFindingPenalty = 0;
                  } else {
                     this.failedPathFindingPenalty += 10;
                  }
               } else {
                  this.failedPathFindingPenalty += 10;
               }
            }

            if (d0 > (double)1024.0F) {
               this.ticksUntilNextPathRecalculation += 10;
            } else if (d0 > (double)256.0F) {
               this.ticksUntilNextPathRecalculation += 5;
            }

            if (!this.mob.getNavigation().moveTo(livingentity, this.speedModifier)) {
               this.ticksUntilNextPathRecalculation += 15;
            }
         }

         this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
         this.checkAndPerformAttack(livingentity, d0);
      }

      protected void checkAndPerformAttack(LivingEntity p_190102_1_, double p_190102_2_) {
         double d0 = this.getAttackReachSqr(p_190102_1_);
         if (p_190102_2_ <= d0 && this.ticksUntilNextAttack <= 0) {
            this.resetAttackCooldown();
            if (this.mob.getAttackTick2() <= 0) {
               switch (C849495.this.rand.nextInt(3)) {
                  case 0:
                     this.mob.setAttackID2(1);
                     this.mob.setAttackTick2(35);
                     break;
                  case 1:
                     this.mob.setAttackID2(2);
                     this.mob.setAttackTick2(40);
                     break;
                  case 2:
                     this.mob.setAttackID2(3);
                     this.mob.setAttackTick2(45);
               }
            }
         }

      }

      protected void resetAttackCooldown() {
         this.ticksUntilNextAttack = 20;
      }

      protected boolean isTimeToAttack() {
         return this.ticksUntilNextAttack <= 0;
      }

      protected int getTicksUntilNextAttack() {
         return this.ticksUntilNextAttack;
      }

      protected int getAttackInterval() {
         return 20;
      }

      protected double getAttackReachSqr(LivingEntity p_179512_1_) {
         return (double)(this.mob.getBbWidth() * 2.0F * this.mob.getBbWidth() * 2.0F + p_179512_1_.getBbWidth());
      }
   }
}


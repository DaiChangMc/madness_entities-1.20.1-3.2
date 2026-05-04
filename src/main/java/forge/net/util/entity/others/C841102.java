package net.madness.entity.others;

import com.google.common.base.Predicate;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import net.madness.damagesource.C840694;
import net.madness.entity.C846931;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.entity.crazy.C842116;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.madness.event.event_entity.C845204;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.AnimationChannel.Interpolations;
import net.minecraft.client.animation.AnimationChannel.Targets;
import net.minecraft.client.animation.AnimationDefinition.Builder;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.crazyentity.C844025;
import net.minecraft.crazyentity.C845961;
import net.minecraft.crazyentity.C849913;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public class C841102 extends C846931 {
   protected int deathTick;
   public static final AnimationDefinition spawn;
   public static final AnimationDefinition attack1;
   public static final AnimationDefinition attack2;
   public static final AnimationDefinition attack3_old;
   public static final AnimationDefinition attack3;
   public static final AnimationDefinition attack4;
   private static final EntityDataAccessor ATTACK_ID3;
   private static final EntityDataAccessor ATTACK_TICK3;
   public @NotNull AnimationState spawnCondition = new AnimationState();
   public @NotNull AnimationState attack1Condition = new AnimationState();
   public @NotNull AnimationState attack2Condition = new AnimationState();
   public @NotNull AnimationState attack3Condition = new AnimationState();
   public @NotNull AnimationState attack3_2Condition = new AnimationState();
   public @NotNull AnimationState attack4Condition = new AnimationState();
   Vec3 targetVec;
   private float walkPhase;
   private int lastStep;
   private int attackedTime;
   private int attacked;
   private static final Predicate NOT_UNDEAD;

   public C841102(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.targetVec = Vec3.ZERO;
      C841102.C847777.init();
      this.targetVec = this.getEyePosition();
      this.setHelPo(this.getMaxHelPo());
      C844025.map.put(C844025.C846542, true);
      if (!levelIn.isClientSide) {
         C849913 p = new C849913(this.position, levelIn, this);
         p.hasOriginal = true;
         C845961.m_691748_(p);
      }

   }

   public C841102(EntityType that, Level levelIn, C849913 p) {
      super(that, levelIn);
      this.targetVec = Vec3.ZERO;
      C844025.map.put(C844025.C846542, true);
      C841102.C847777.init();
      this.targetVec = this.getEyePosition();
      this.setHelPo(this.getMaxHelPo());
      this.addTag("Init");
      if (p == null) {
         C842116.endGame(2, "Insert Null");
      }

   }

   protected SoundEvent getAmbientSound() {
      return super.getAmbientSound();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ATTACK_ID3, 0);
      this.entityData.define(ATTACK_TICK3, 0);
   }

   public int getAttackTick3() {
      return (Integer)this.entityData.get(ATTACK_TICK3);
   }

   public int getAttackID3() {
      return (Integer)this.entityData.get(ATTACK_ID3);
   }

   protected void setAttackTick3(int a) {
      this.entityData.set(ATTACK_TICK3, a);
   }

   protected void setAttackID3(int a) {
      this.entityData.set(ATTACK_ID3, a);
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return (SoundEvent)C843086.SE_CRAZY_BOSS_HIT.get();
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.WITHER_DEATH;
   }

   public void checkDespawn() {
   }

   public boolean isPushable() {
      return !this.isAlive();
   }

   public boolean canBeCollidedWith() {
      return this.isAlive();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.getAttackID3() == -5000) {
         return false;
      } else {
         if (!this.level.isClientSide) {
            if (source.getEntity() != null) {
               ++this.attacked;
            }

            if (this.attackedTime <= 0) {
               this.attackedTime = 10;
            }

            if (this.getHealth() < -10.0F) {
               if (this.tickCount > 0) {
                  this.tickCount = -100;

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
                     s.setPos(this.getX(), this.getY() + (double)4.0F, this.getZ());
                     this.level.addFreshEntity(s);
                  }

                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_PROTOTYPE_LAUGH.get(), this.getSoundSource(), 10.0F, 0.2F + this.rand.nextFloat() * 0.4F);
               }

               if (source.getEntity() instanceof Player) {
                  if (this.tickCount > 0) {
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

                           if (l instanceof Player) {
                              l.hurt(this.level.damageSources().mobAttack(this), l.getMaxHealth() * 0.09F);
                           } else {
                              l.hurt(this.level.damageSources().mobAttack(this), l.getMaxHealth() * 0.9F);
                           }

                           l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200000, 100));
                           l.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2000, 5));
                           l.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2000, 5));
                        }
                     }
                  }
               } else {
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

                        if (l.hurt(this.level.damageSources().mobAttack(this), l.getMaxHealth() * 0.9F)) {
                           l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200000, 100));
                           l.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2000, 5));
                           l.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2000, 5));
                        }
                     }
                  }
               }

               return super.hurt(source, 0.3F);
            }
         }

         if (source.getEntity() instanceof Player && ((Player)source.getEntity()).getMainHandItem().getItem().equals(C843086.OmegaSword.get())) {
            amount *= 1.7F;
         }

         Entity entity = source.getEntity();
         return super.hurt(source, amount);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)65000.0F).add(Attributes.MOVEMENT_SPEED, (double)0.3F).add(Attributes.FOLLOW_RANGE, (double)164.0F).add(Attributes.ARMOR, (double)17.0F).add(Attributes.ATTACK_DAMAGE, (double)17.0F);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("a_id3", this.getAttackID3());
      tag.putInt("a_Tick3", this.getAttackTick3());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setAttackID3(tag.getInt("a_id3"));
      this.setAttackTick3(tag.getInt("a_Tick3"));
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(0, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, NOT_UNDEAD));
   }

   public float getMaxHelPo() {
      return 65000.0F;
   }

   protected void endPhase() {
      ++this.deathTick;
      if (this.deathTick == 1) {
         C844025.map.put(C844025.C846542, false);
      }

      this.setNoGravity(false);
      if (this.deathTick > 100) {
         if (!this.level().isClientSide) {
            this.setOut(RemovalReason.DISCARDED);
         }
      } else {
         this.setPos(this.getX(), this.getY(), this.getZ() + (double)1.0F);
         this.setYBodyRot(0.0F);
      }

   }

   public C848610 enemytype() {
      return C848610.CRAZYBOSS;
   }

   public C842167 getMode() {
      return C842167.FRENZY;
   }

   public void tick() {
      super.tick();
   }

   public boolean m_601939_() {
      return !C842411.m_692351_();
   }

   public void aiStep() {
      try {
         if (Minecraft.getInstance().player != null) {
            C844025.mapValue.put(C844025.C846542, Math.min(0.7F, 130.0F / (float)Math.max(0.01, Math.exp((double)(this.distanceTo(Minecraft.getInstance().player) / 5.5F)))));
         }

         super.aiStep();
         if (this.attackedTime > 0) {
            --this.attackedTime;
         } else if (this.attacked > 0) {
            this.attacked = 0;
         }

         if (this.tickCount == 0) {
         }

         this.spawnCondition.animateWhen(this.getAttackID3() == -5000, this.getAttackTick3());
         this.attack1Condition.animateWhen(this.getAttackID3() == 1, this.getAttackTick3());
         this.attack2Condition.animateWhen(this.getAttackID3() == 2, this.getAttackTick3());
         this.attack3Condition.animateWhen(this.getAttackID3() == 3, this.getAttackTick3());
         this.attack3_2Condition.animateWhen(this.getAttackID3() == 5, this.getAttackTick3());
         this.attack4Condition.animateWhen(this.getAttackID3() == 4, this.getAttackTick3());
         Random rand = new Random();
         if (this.level().isClientSide && rand.nextInt(100) == 0) {
            for(int i = 0; i < 2; ++i) {
               double dx = this.getX() + rand.nextGaussian() * (double)30.0F;
               double dy = this.getY() + rand.nextDouble() * (double)5.0F;
               double dz = this.getZ() + rand.nextGaussian() * (double)30.0F;
               this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.RED_GAS.get(), true, dx, dy, dz, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }

         if (this.level().isClientSide && this.getAttackID3() == 2 && this.getAttackTick3() == 15) {
            double dx = this.getX() + this.getViewVector(1.0F).x * (double)10.0F;
            double dy = this.getY() + (double)0.5F;
            double dz = this.getZ() + this.getViewVector(1.0F).z * (double)10.0F;

            for(int i = 0; i < 2; ++i) {
               this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.SHOCKWAVE.get(), true, dx, dy + 0.1 * (double)i, dz, (double)60.0F - (double)(i * 15), (double)0.0F, (double)0.0F);
            }

            for(int i = 0; i < 50; ++i) {
               dx = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)15.0F;
               dy = this.getY() + rand.nextDouble() * (double)10.0F;
               dz = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)15.0F;
               this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.LAND.get(), true, dx, dy, dz, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F);
               dx = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)11.0F;
               dy = this.getY() + rand.nextDouble() * (double)10.0F;
               dz = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)11.0F;
               this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.LAND_DIRT.get(), true, dx, dy, dz, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F);
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   protected void customServerAiStep() {
      try {
         super.customServerAiStep();
         if (!this.getTags().contains("Init")) {
            this.addTag("Init");
            this.setAttackID3(-5000);
            this.setAttackTick3(0);
         }

         Random rand = new Random();
         if (this.getAttackID3() != 0) {
            this.setAttackTick3(this.getAttackTick3() + 1);
         }

         int returns = 315;
         if (this.getAttackID3() == -5000) {
            returns = 210;
            this.navigation.stop();
            this.setTarget((LivingEntity)null);
            Vec3 var10001 = this.deltaMovement;
            this.setDeltaMovement(Vec3.ZERO);
         }

         switch (this.getAttackID3()) {
            case 1:
               if (this.getAttackTick3() == 1 && rand.nextInt(2) == 0) {
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_PROTOTYPE_ATTACK.get(), this.getSoundSource(), 10.0F, 1.0F);
               }

               if (this.getAttackTick3() == 20) {
                  double ga = (double)6.0F;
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
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.3F, 0, l.getMaxHealth() * 0.3F);
                           } else {
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.05F, 0, l.getMaxHealth() * 0.3F);
                           }
                        } else {
                           l.hurt(C840694.causeMobDamage(this), l.getMaxHealth() * 0.3F);
                        }

                        if (!l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100)) && !(l instanceof Player)) {
                           l.addTag("unhealed");
                        }
                     }
                  }
               }

               returns = 50;
               break;
            case 2:
               if (this.getAttackTick3() == 15) {
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_PROTOTYPE_GROUND_SLAM.get(), this.getSoundSource(), 10.0F, 1.0F);
               }

               if (this.getAttackTick3() == 15) {
                  double ga = (double)6.0F;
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
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.3F, 0, l.getMaxHealth() * 0.3F);
                           } else {
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.05F, 0, l.getMaxHealth() * 0.3F);
                           }
                        } else {
                           l.hurt(C840694.causeMobDamage(this), l.getMaxHealth() * 0.3F);
                        }

                        if (!l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100)) && !(l instanceof Player)) {
                           l.addTag("unhealed");
                        }
                     }
                  }
               }

               returns = 40;
               break;
            case 3:
               if (this.getTarget() != null && this.getAttackTick3() == 25) {
                  double dx = this.getTarget().getX() - this.getX();
                  double dy = this.getTarget().getY() - this.getY();
                  double dz = this.getTarget().getZ() - this.getZ();
                  double d0 = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  double dis = (double)this.distanceTo(this.getTarget());
                  this.targetVec = new Vec3(this.getX() + dx / d0 * ((double)30.0F + dis), this.getY() + dy / d0 * ((double)30.0F + dis), this.getZ() + dz / d0 * ((double)30.0F + dis));
               }

               if (this.getAttackTick3() > 25 && this.getAttackTick3() < 120) {
                  double dx = this.targetVec.x - this.getX();
                  double dy = this.targetVec.y - this.getY();
                  double dz = this.targetVec.z - this.getZ();
                  double d0 = Math.sqrt(dx * dx + dy * dy + dz * dz);
                  this.setDeltaMovement(dx / d0 * (double)1.0F, dy / d0 * (double)1.0F, dz / d0 * (double)1.0F);
               }

               if (this.getAttackTick3() > 25 && this.getAttackTick3() < 120) {
                  double ga = (double)6.0F;
                  List<LivingEntity> list3333 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)10.0F, (double)10.0F, (double)10.0F));
                  list3333.remove(this);
                  if (list3333 != null && !list3333.isEmpty()) {
                     for(LivingEntity l : list3333) {
                        double dx = Math.max((double)1.0F, this.getX() - l.getX());
                        double dz = Math.max((double)1.0F, this.getZ() - l.getZ());
                        l.deltaMovement = new Vec3((double)4.0F / dx, 0.98, (double)4.0F / dz);
                        if (this.getHealth() < this.getMaxHealth() / 5.0F) {
                           l.setSecondsOnFire(10);
                        }

                        l.invulnerableTime = 0;
                        if (l instanceof Player) {
                           l.hurt(C840694.causeMobDamage(this), l.getMaxHealth() * 0.03F);
                        } else if (C841676.isMCreator(l)) {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.1F, 0, l.getMaxHealth() * 0.3F);
                        } else {
                           C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.005F, 0, l.getMaxHealth() * 0.3F);
                        }

                        if (!l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100)) && !(l instanceof Player)) {
                           l.addTag("unhealed");
                        }
                     }
                  }
               }

               returns = 130;
               break;
            case 4:
               if (this.getAttackTick3() == 20) {
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_PROTOTYPE_STICK.get(), this.getSoundSource(), 10.0F, 1.0F);
               }

               if (this.getAttackTick3() == 20) {
                  double ga = (double)6.0F;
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
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.3F, 0, l.getMaxHealth() * 0.3F);
                           } else {
                              C841676.forceHurt(C840694.causeMobDamage(this), l, l.getMaxHealth() * 0.05F, 0, l.getMaxHealth() * 0.3F);
                           }
                        } else {
                           l.hurt(C840694.causeMobDamage(this), l.getMaxHealth() * 0.3F);
                        }

                        if (!l.addEffect(new MobEffectInstance((MobEffect)C843086.CANCEL_FLYING.get(), 200, 100)) && !(l instanceof Player)) {
                           l.addTag("unhealed");
                        }
                     }
                  }
               }

               returns = 60;
               break;
            case 5:
               returns = 40;
         }

         if (this.getTarget() != null && this.getAttackTick3() == 0 && this.distanceTo(this.getTarget()) < 15.0F) {
            switch (rand.nextInt(3)) {
               case 0 -> this.setAttackID3(1);
               case 1 -> this.setAttackID3(2);
               case 2 -> this.setAttackID3(4);
            }
         }

         if (this.getTarget() != null && this.getAttackTick3() == 0 && this.distanceTo(this.getTarget()) > 25.0F && rand.nextInt(100) == 0) {
            this.setAttackID3(3);
         }

         if (this.getTarget() != null && this.getAttackTick3() == 0 && this.distanceTo(this.getTarget()) > 25.0F && rand.nextInt(100) == 0) {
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

         if (this.getTarget() != null && this.distanceTo(this.getTarget()) < 5.0F && rand.nextInt(100) == 0) {
            double d0 = this.distanceToSqr(this.getTarget());
            double d1 = this.getTarget().getX() - this.getX();
            double d2 = this.getTarget().getY((double)0.5F) - this.getY((double)1.0F);
            double d3 = this.getTarget().getZ() - this.getZ();
            float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;
            double time = (double)5.5F;
            double velocityX = d1 / time;
            double var74 = d2 / time;
            double velocityZ = d3 / time;
            double jumpHeight = (double)13.0F;
            double gravity = 0.08;
            double velocityY = Math.sqrt((double)2.0F * gravity * jumpHeight);
            this.setDeltaMovement(velocityX, velocityY, velocityZ);
         }

         if (this.getAttackTick3() > returns) {
            this.setAttackTick3(0);
            this.setAttackID3(0);
         }

         if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            if (this.getAttackID3() == 0) {
               this.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), (double)1.0F);
            } else {
               this.navigation.stop();
            }
         }

         if (rand.nextInt(100) == 0 && Minecraft.getInstance().player != null) {
            SoundEvent sound = C841102.C847777.getRandom(rand);
            if (rand.nextInt(10) == 0) {
               sound = (SoundEvent)C843086.SE_PROTOTYPE_AMBIENT.get();
               if (sound != null) {
                  Level var75 = this.level();
                  Player var77 = (Player)null;
                  double var10002 = this.getX();
                  double var10003 = this.getY();
                  double var10004 = this.getZ();
                  this.getSoundSource();
                  var75.playSound(var77, var10002, var10003, var10004, sound, SoundSource.MASTER, 10.0F, 1.0F);
               }
            } else if (sound != null) {
               Level var76 = this.level();
               Player var78 = (Player)null;
               double var79 = this.getX();
               double var80 = this.getY();
               double var81 = this.getZ();
               this.getSoundSource();
               var76.playSound(var78, var79, var80, var81, sound, SoundSource.MASTER, 1000.0F, 1.0F);
            }
         }

         if (this.getTarget() == null && this.tickCount % 100 == 0 && Minecraft.getInstance().player != null) {
            LocalPlayer player = Minecraft.getInstance().player;
            double dx = rand.nextGaussian() * (double)20.0F;
            double dz = rand.nextGaussian() * (double)20.0F;
            this.navigation.moveTo(player.getX() + dx, player.getY(), player.getZ() + dz, (double)1.0F);
         }

         if (this.onGround()) {
            Vec3 motion = this.getDeltaMovement();
            float move = (float)Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (move > 0.001F) {
               this.walkPhase += move * (0.7F + rand.nextFloat() * 0.7F);
               int step = (int)this.walkPhase % 4;
               if (step != this.lastStep) {
                  this.playStepSound();
                  this.lastStep = step;
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   private void playStepSound() {
      Level level = this.level();
      BlockPos pos = this.blockPosition();
      level.getBlockState(pos.below());
      this.playSound((SoundEvent)C843086.SE_PROTOTYPE_STEP.get(), 10.0F, 1.1F);
   }

   static {
      spawn = Builder.withLength(17.0F).addAnimation("all", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), Interpolations.LINEAR), new Keyframe(8.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(15.0F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(10.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(11.0F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(13.0F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(11.1667F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(12.0F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(12.5F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(10.0F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(11.0F, KeyframeAnimations.degreeVec(80.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(11.5F, KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(12.0F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(13.0F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(13.5F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -60.0F), Interpolations.LINEAR), new Keyframe(4.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -60.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -30.0F), Interpolations.LINEAR), new Keyframe(6.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 27.5F), Interpolations.LINEAR), new Keyframe(7.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 27.5F), Interpolations.LINEAR), new Keyframe(9.0417F, KeyframeAnimations.degreeVec(-22.7605F, -33.8258F, 64.5045F), Interpolations.LINEAR), new Keyframe(10.625F, KeyframeAnimations.degreeVec(4.0971F, -39.388F, 21.0743F), Interpolations.LINEAR), new Keyframe(11.4583F, KeyframeAnimations.degreeVec(1.2631F, 36.3334F, 46.1281F), Interpolations.LINEAR), new Keyframe(13.5F, KeyframeAnimations.degreeVec(174.839F, 78.615F, 220.3198F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(238.3225F, 68.014F, 285.8058F), Interpolations.LINEAR), new Keyframe(15.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -50.0F), Interpolations.LINEAR), new Keyframe(16.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -50.0F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(6.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 35.0F), Interpolations.LINEAR), new Keyframe(7.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(8.5F, KeyframeAnimations.degreeVec(-27.5F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(-27.5F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(10.5F, KeyframeAnimations.degreeVec(-23.0945F, -15.3579F, 33.1559F), Interpolations.LINEAR), new Keyframe(13.0F, KeyframeAnimations.degreeVec(-23.09F, -15.36F, 33.16F), Interpolations.LINEAR), new Keyframe(13.7083F, KeyframeAnimations.degreeVec(-15.8269F, 13.8809F, 2.9588F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("head", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(4.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(15.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -77.5F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, -52.5F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(-38.8593F, -7.6628F, -129.8855F), Interpolations.LINEAR), new Keyframe(4.75F, KeyframeAnimations.degreeVec(-38.86F, -7.66F, -129.89F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(80.578F, -30.5171F, -118.4789F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(80.578F, -30.5171F, -118.4789F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(-28.2367F, -8.608F, -163.736F), Interpolations.LINEAR), new Keyframe(11.0F, KeyframeAnimations.degreeVec(-162.8075F, -58.6918F, 9.8682F), Interpolations.LINEAR), new Keyframe(13.5F, KeyframeAnimations.degreeVec(-162.81F, -58.69F, 9.87F), Interpolations.LINEAR), new Keyframe(15.25F, KeyframeAnimations.degreeVec(55.2664F, -78.9035F, -221.314F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, -82.5F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 67.5F), Interpolations.LINEAR), new Keyframe(4.75F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 67.5F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(45.6684F, -56.1582F, 52.2531F), Interpolations.LINEAR), new Keyframe(10.0F, KeyframeAnimations.degreeVec(45.6684F, -56.1582F, 52.2531F), Interpolations.LINEAR), new Keyframe(11.75F, KeyframeAnimations.degreeVec(83.1684F, -56.1582F, 52.2531F), Interpolations.LINEAR), new Keyframe(14.5F, KeyframeAnimations.degreeVec(83.17F, -56.16F, 52.25F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("par2_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 80.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), Interpolations.LINEAR)})).addAnimation("right_finger_6", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(47.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(47.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_17", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_18", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_19", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(42.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(42.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_11", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_12", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_14", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_15", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_16", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_7", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(-217.6463F, -26.7931F, -230.3776F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-217.65F, -26.79F, -230.38F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_20", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 50.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 50.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_21", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 10.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_8", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_9", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_10", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(35.0F, 0.0F, -52.5F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(35.0F, 0.0F, -52.5F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(50.258F, 24.1F, -123.2664F), Interpolations.LINEAR), new Keyframe(4.75F, KeyframeAnimations.degreeVec(50.258F, 24.1F, -123.2664F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-79.742F, 24.1F, -123.2664F), Interpolations.LINEAR), new Keyframe(10.0F, KeyframeAnimations.degreeVec(-79.742F, 24.1F, -123.2664F), Interpolations.LINEAR), new Keyframe(10.875F, KeyframeAnimations.degreeVec(-37.6568F, 3.0585F, -6.9246F), Interpolations.LINEAR), new Keyframe(13.5F, KeyframeAnimations.degreeVec(-15.8163F, 52.411F, 34.3601F), Interpolations.LINEAR), new Keyframe(15.0F, KeyframeAnimations.degreeVec(-15.82F, 52.41F, 34.36F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -80.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -80.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(-21.8063F, -5.6842F, 66.0958F), Interpolations.LINEAR), new Keyframe(4.75F, KeyframeAnimations.degreeVec(-21.81F, -5.68F, 66.1F), Interpolations.LINEAR), new Keyframe(5.0F, KeyframeAnimations.degreeVec(-45.5966F, 53.2195F, 52.5679F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-45.5966F, 53.2195F, 52.5679F), Interpolations.LINEAR), new Keyframe(10.5F, KeyframeAnimations.degreeVec(24.4034F, 53.2195F, 52.5679F), Interpolations.LINEAR), new Keyframe(11.5F, KeyframeAnimations.degreeVec(-45.5966F, 53.2195F, 52.5679F), Interpolations.LINEAR), new Keyframe(15.0F, KeyframeAnimations.degreeVec(-45.5966F, 53.2195F, 52.5679F), Interpolations.LINEAR), new Keyframe(17.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("par2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 80.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(-25.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(-52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-52.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_6", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(-27.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-27.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_7", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.0F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.0F, KeyframeAnimations.degreeVec(-50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-50.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.0F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.25F, KeyframeAnimations.degreeVec(-112.016F, 21.4347F, 94.9921F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-112.02F, 21.43F, 94.99F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_11", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.25F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_12", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.25F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 30.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 30.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(4.25F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(-40.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_8", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(-57.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-57.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_9", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_10", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.25F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.0F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.75F, KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part20_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(14.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part13_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(14.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.5F, KeyframeAnimations.degreeVec(0.0F, 35.0F, -70.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(0.0F, 35.0F, -70.0F), Interpolations.LINEAR), new Keyframe(8.25F, KeyframeAnimations.degreeVec(-37.5F, 35.0F, -70.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-37.5F, 35.0F, -70.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.5F, KeyframeAnimations.degreeVec(-40.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-40.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(5.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(6.5F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(8.25F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(7.5F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-75.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(10.0F, KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(14.0F, KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(16.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      attack1 = Builder.withLength(3.0F).addAnimation("part13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 30.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 52.5F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 17.5F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(35.0006F, -41.9982F, -46.3017F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(45.7784F, -53.501F, -60.7546F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(14.5387F, 63.2277F, 37.5695F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(14.54F, 63.23F, 37.57F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(141.2465F, -54.1099F, -72.7699F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(141.25F, -54.11F, -72.77F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(78.9884F, 9.1562F, -72.1869F), Interpolations.LINEAR), new Keyframe(1.8333F, KeyframeAnimations.degreeVec(45.4038F, 16.1858F, -72.1221F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(-81.7655F, 30.2449F, -71.9925F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(-94.2655F, 30.2449F, -71.9925F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(2.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 65.0F), Interpolations.LINEAR), new Keyframe(2.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      attack2 = Builder.withLength(2.0F).addAnimation("leg_l_1_0_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(55.0F, -55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(100.0F, -55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(-7.5F, -55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(-7.5F, -55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 25.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.087F, -25.5538F, 31.8858F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(10.09F, -25.55F, 31.89F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.087F, 25.5538F, 31.8858F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(10.087F, 25.5538F, 31.8858F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(55.0F, 55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(100.0F, 35.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(-7.5F, 55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(-7.5F, 55.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.5F, KeyframeAnimations.degreeVec(37.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      attack3_old = Builder.withLength(1.6667F).addAnimation("body_hand", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -45.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 67.5F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -12.5F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_1", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -5.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_3", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_4", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -5.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_5", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_6", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_7", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(-4.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_8", new AnimationChannel(Targets.POSITION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.6667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      attack3 = Builder.withLength(10.0F).addAnimation("all", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 180.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 60.0F, 180.0F), Interpolations.LINEAR), new Keyframe(1.75F, KeyframeAnimations.degreeVec(0.0F, 360.0F, 180.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 5000.0F, 180.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part1_595_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1_3", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1_5", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1_4", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 22.5F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -82.5F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -82.5F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -15.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(70.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -57.5F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -57.5F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.25F, KeyframeAnimations.degreeVec(15.0F, 0.0F, -90.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(15.0F, 0.0F, -90.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(-67.5F, 0.0F, -90.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-67.5F, 0.0F, -90.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 92.5F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 92.5F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(137.5F, 0.0F, 92.5F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(137.5F, 0.0F, 92.5F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_kissy_8", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 70.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 70.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("body_hand_kissy_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 70.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 70.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(0.75F, KeyframeAnimations.degreeVec(35.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part1_617", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(9.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_1_0_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(17.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_1_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(110.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_2_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(-105.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("leg_l_2_3_1_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.75F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0833F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.0F, KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(9.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      attack4 = Builder.withLength(4.0F).addAnimation("part13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 45.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 45.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("spine_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 27.5F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 27.5F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, -40.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, -40.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(45.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("part24_7", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(10.5906F, 6.6782F, 58.1197F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(10.59F, 6.68F, 58.12F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_upper", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.0F, KeyframeAnimations.degreeVec(38.0827F, 79.3555F, 103.6592F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(38.08F, 79.36F, 103.66F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(-46.5832F, -56.0673F, -15.7401F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(-46.58F, -56.07F, -15.74F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_arm_lower", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(1.625F, KeyframeAnimations.degreeVec(-36.8924F, 22.7992F, -62.6951F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(-89.4095F, 42.5174F, -4.582F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(-89.41F, 42.52F, -4.58F), Interpolations.LINEAR), new Keyframe(3.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("par2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 85.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("right_finger", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F), Interpolations.LINEAR)})).addAnimation("left_finger_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(210.5583F, -15.9322F, -200.3157F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(210.56F, -15.93F, -200.32F), Interpolations.LINEAR)})).addAnimation("left_finger_13", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), Interpolations.LINEAR)})).addAnimation("right_finger_2", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(-14.9941F, -0.1359F, -4.9982F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(-14.99F, -0.14F, -5.0F), Interpolations.LINEAR)})).addAnimation("right_finger_1", new AnimationChannel(Targets.ROTATION, new Keyframe[]{new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(2.0F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR), new Keyframe(3.0F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F), Interpolations.LINEAR)})).build();
      ATTACK_ID3 = SynchedEntityData.defineId(C841102.class, EntityDataSerializers.INT);
      ATTACK_TICK3 = SynchedEntityData.defineId(C841102.class, EntityDataSerializers.INT);
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            boolean f = p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).attackable() || p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
            return f;
         }
      };
   }

   public class C847777 {
      private static final List SHORT_SOUNDS = new ArrayList();
      private static boolean initialized = false;

      public static void init() {
         if (!initialized) {
            initialized = true;

            for(SoundEvent sound : ForgeRegistries.SOUND_EVENTS.getValues()) {
               ResourceLocation id = ForgeRegistries.SOUND_EVENTS.getKey(sound);
               if (id != null) {
                  String path = id.getPath();
                  if (!path.contains("block") && !path.contains("music") && !path.contains("record") && !path.contains("disc") && !path.contains("ambient.cave")) {
                     SHORT_SOUNDS.add(sound);
                  }
               }
            }

            System.out.println("C847777 loaded: " + SHORT_SOUNDS.size());
         }
      }

      public static SoundEvent getRandom(Random rand) {
         if (!initialized) {
            init();
         }

         return SHORT_SOUNDS.isEmpty() ? null : (SoundEvent)SHORT_SOUNDS.get(rand.nextInt(SHORT_SOUNDS.size()));
      }

      private static double getOggLength(InputStream input) throws Exception {
         AudioInputStream audio = AudioSystem.getAudioInputStream(input);
         AudioFormat format = audio.getFormat();
         long frames = audio.getFrameLength();
         return (double)((float)frames / format.getFrameRate());
      }
   }

   public class C847063 extends Goal {
      protected final C841102 mob;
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

      public C847063(C841102 entityPrototype, double p_i1636_2_) {
         this.mob = entityPrototype;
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
            Random rand = new Random();
            if (this.mob.getTarget() != null && this.mob.getAttackTick3() == 0) {
               this.mob.setAttackID3(rand.nextInt(4) + 1);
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


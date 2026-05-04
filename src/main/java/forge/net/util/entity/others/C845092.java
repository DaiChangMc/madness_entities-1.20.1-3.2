package net.madness.entity.others;

import com.google.common.base.Predicate;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.entity.C846931;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.entity.crazy.C842116;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.minecraft.client.Minecraft;
import net.minecraft.crazyentity.C846623;
import net.minecraft.crazyentity.C8468462;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;

public class C845092 extends C846931 {
   private static final EntityDataAccessor TYPE;
   private static final EntityDataAccessor ATTACK_ID3;
   private static final EntityDataAccessor ATTACK_TICK3;
   private static final Predicate NOT_UNDEAD;
   private int deathTick = 0;
   private boolean isDash = false;
   public C845092[] chesses = new C845092[16];
   public C845092 myOwner;
   private int dashDis;
   private double dashSpeed;
   private double z;
   private double y;
   private double x;
   private boolean isStomp;

   public C845092(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.setHelPo(this.getMaxHelPo());
      if ((double)this.getHelPo() <= (double)this.getMaxHelPo() * 0.6 && this.getBossType() == 0 && this.level.isClientSide) {
         Minecraft.getInstance().getSoundManager().play(new C8468462(this));
      }

   }

   public boolean m_601939_() {
      return !C842411.m_692351_();
   }

   protected SoundEvent getAmbientSound() {
      return super.getAmbientSound();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TYPE, 0);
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

   public int getBossType() {
      return (Integer)this.entityData.get(TYPE);
   }

   protected void setBossType(int a) {
      this.entityData.set(TYPE, a);
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.WOOD_BREAK;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.WOOD_BREAK;
   }

   public void checkDespawn() {
   }

   public boolean isPushable() {
      return !this.isAlive();
   }

   public void push(Entity e) {
      super.push(e);
   }

   public boolean canBeCollidedWith() {
      return this.isAlive();
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.equals(this.level.damageSources().fall())) {
         return false;
      } else {
         if (!this.level.isClientSide && source.getEntity() instanceof Player && C841676.isMCreator(((Player)source.getEntity()).getMainHandItem())) {
            amount *= 2.0F;
         }

         if (this.myOwner != null) {
            this.myOwner.hurt(source, amount);
            return super.hurt(source, amount * 0.01F);
         } else {
            int min = 1;
            int sec = 30;
            float TimeRate = (float)this.tickCount / (20.0F * (float)sec + 1200.0F * (float)min);
            float BaseDamageReduction = 0.01F;
            float HealthRate = this.getHelPo() / this.getMaxHelPo();
            float nightDamageReducation = (1.0F - BaseDamageReduction) * 10.0F - (1.0F - BaseDamageReduction) * 10.0F / (2.0F - TimeRate - HealthRate);
            amount = Math.max(0.0F, amount * (100.0F - nightDamageReducation * 100.0F) * 0.01F);
            return super.hurt(source, amount);
         }
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)450.0F).add(Attributes.MOVEMENT_SPEED, (double)0.0F).add(Attributes.FOLLOW_RANGE, (double)164.0F).add(Attributes.ARMOR, (double)24.0F).add(Attributes.KNOCKBACK_RESISTANCE, (double)1.0F).add(Attributes.ATTACK_DAMAGE, (double)30.0F);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("a_id3", this.getAttackID3());
      tag.putInt("a_Tick3", this.getAttackTick3());
      tag.putInt("type", this.getBossType());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setAttackID3(tag.getInt("a_id3"));
      this.setAttackTick3(tag.getInt("a_Tick3"));
      this.setBossType(tag.getInt("type"));
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(0, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, NOT_UNDEAD));
   }

   public float getMaxHelPo() {
      return 450.0F;
   }

   protected void endPhase() {
      ++this.deathTick;
      this.setNoGravity(false);
      if (this.deathTick > 100 && !this.level().isClientSide) {
         if (this.getBossType() == 0) {
            for(C845092 e : this.chesses) {
               if (e != null) {
                  e.setHelPo(-1.0F);
                  e.setOut(RemovalReason.DISCARDED);
               }
            }
         }

         this.setHelPo(-1.0F);
         this.setOut(RemovalReason.DISCARDED);
      }

      if (this.deathTick == 1) {
         Random rand = new Random();
         this.setDeltaMovement(rand.nextGaussian() * (double)3.0F, (double)1.0F, rand.nextGaussian() * (double)3.0F);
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

   public void setHelPo(float hp) {
      if (this.myOwner != null && this.myOwner.getHelPo() > 0.0F && this.tickCount > 3) {
         float hhp = Math.max(this.getHealth(), this.getHelPo());
         float a = hhp - hp;
         if ((double)Math.abs(a) > 0.01) {
            int min = 1;
            int sec = 30;
            float TimeRate = (float)this.tickCount / (20.0F * (float)sec + 1200.0F * (float)min);
            float BaseDamageReduction = 0.01F;
            float HealthRate = this.getHelPo() / this.getMaxHelPo();
            float nightDamageReducation = (1.0F - BaseDamageReduction) * 10.0F - (1.0F - BaseDamageReduction) * 10.0F / (2.0F - TimeRate - HealthRate);
            a = Math.max(0.0F, a * (100.0F - nightDamageReducation * 100.0F) * 0.01F);
            this.myOwner.setHelPo(this.myOwner.getHelPo() - Math.min(a * 0.01F, 2.0F));
         }
      } else {
         super.setHelPo(hp);
      }

   }

   public float getHelPo() {
      return this.myOwner != null ? this.myOwner.getHelPo() : super.getHelPo();
   }

   public void aiStep() {
      if (this.getAttackID3() == 4 && this.getBossType() == 1 && this.tickCount < 200) {
         this.tickCount = 200;
      }

      super.aiStep();
      if ((double)this.getHelPo() <= (double)this.getMaxHelPo() * 0.6 && this.tickCount > 5 && !this.getTags().contains("Init2") && this.getBossType() == 0) {
         this.level.playSound((Player)null, this.blockPosition, SoundEvents.END_PORTAL_SPAWN, this.getSoundSource(), 10.0F, 1.0F);
         if (this.level.isClientSide) {
            Minecraft.getInstance().getSoundManager().play(new C8468462(this));
         }

         this.addTag("Init2");
      }

      if (this.getAttackID3() == 500 && this.getAttackTick3() == 1) {
         switch (this.getBossType()) {
            case 0 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.BLAZE_HURT, this.getSoundSource(), 10.0F, 0.5F);
            case 1 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.ELDER_GUARDIAN_CURSE, this.getSoundSource(), 10.0F, 1.0F);
            case 2 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.IRON_GOLEM_DEATH, this.getSoundSource(), 10.0F, 1.5F);
            case 3 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.SKELETON_HORSE_DEATH, this.getSoundSource(), 10.0F, 1.0F);
            case 4 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.SHULKER_DEATH, this.getSoundSource(), 10.0F, 1.0F);
            case 5 -> this.level.playSound((Player)null, this.blockPosition, SoundEvents.SKELETON_DEATH, this.getSoundSource(), 10.0F, 0.5F);
         }
      }

   }

   protected void customServerAiStep() {
      try {
         super.customServerAiStep();
         if (!this.getTags().contains("Init") && this.getBossType() == 0) {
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
            returns = 10;
            this.navigation.stop();
            this.setTarget((LivingEntity)null);
            Vec3 var10001 = this.deltaMovement;
            this.setDeltaMovement(Vec3.ZERO);
         }

         if (this.getAttackID3() == 1 && this.getTarget() != null) {
            if (this.getBossType() == 0) {
               returns = 80;
            }

            if (this.getBossType() == 1) {
            }

            if (this.getBossType() == 2) {
            }

            if (this.getBossType() == 3) {
            }

            if (this.getBossType() == 4) {
               int a = 10;
               if (a < this.getAttackTick3()) {
                  double dx = this.getTarget().getX() - this.getX();
                  double dy = this.getTarget().getY() - this.getY();
                  double dz = this.getTarget().getZ() - this.getZ();
                  double d01 = Math.sqrt((double)((float)dx) * dx + dy * dy + dz * dz);
                  if (this.getAttackTick3() == 1 + a) {
                     this.dashDis = 80;
                     this.noPhysics = true;
                     this.isDash = true;
                     this.setNoGravity(true);
                     this.x = this.getX() + dx / d01 * (double)this.dashDis;
                     this.y = this.getY() + dy / d01 * (double)this.dashDis;
                     this.z = this.getZ() + dz / d01 * (double)this.dashDis;
                  }

                  for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)0.5F))) {
                     if (e instanceof LivingEntity && !(e instanceof C845092)) {
                        if (!(e instanceof Player)) {
                           this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                        } else {
                           e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                        }
                     }
                  }

                  double d0 = Math.sqrt((double)((float)(this.x - this.getX())) * (this.x - this.getX()) + (this.y - this.getY()) * (this.y - this.getY()) + (this.z - this.getZ()) * (this.z - this.getZ()));
                  double m = 0.08;
                  if (this.getTarget() instanceof Player) {
                     m = 0.02;
                  }

                  this.dashSpeed = d0 * m;
                  if (this.getAttackTick3() > 2 && d0 > (double)4.0F) {
                     double dx1 = this.x - this.getX();
                     double dy1 = this.y - this.getY();
                     double dz1 = this.z - this.getZ();
                     double d011 = Math.sqrt((double)((float)(dx1 * dx1)) + dy1 * dy1 + dz1 * dz1);
                     this.setDeltaMovement(dx1 / d011 * this.dashSpeed, dy1 / d011 * this.dashSpeed, dz1 / d011 * this.dashSpeed);
                  }

                  if (this.getAttackTick3() > 2 && d0 < (double)4.0F) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.noPhysics = false;
                     this.isDash = false;
                     this.setNoGravity(false);
                     this.setAttackID3(0);
                     this.setAttackTick3(0);
                  }
               }
            }

            if (this.getBossType() == 5) {
            }
         }

         if (this.getAttackID3() == 2) {
            if (this.getBossType() == 0 && this.getTarget() != null && this.chesses.length > 0 && this.tickCount % 10 == 2) {
               C845092 randomChess = this.chesses[rand.nextInt(this.chesses.length - 2) + 2];
               if (randomChess != null) {
                  double dx = this.getTarget().getX() - randomChess.getX();
                  double dy = this.getTarget().getY() - randomChess.getY();
                  double dz = this.getTarget().getZ() - randomChess.getZ();
                  Math.sqrt((double)((float)dx) * dx + dy * dy + dz * dz);
                  randomChess.isStomp = false;
                  randomChess.setDeltaMovement(dx * 0.06, (double)3.0F, dz * 0.06);
                  randomChess.addTag("isJumping");
               }
            }

            if (this.getBossType() == 1 && this.getTarget() != null) {
               double dx = this.getTarget().getX() - this.getX();
               double dy = this.getTarget().getY() - (this.getY() + (double)10.0F);
               double dz = this.getTarget().getZ() - this.getZ();
               double d01 = Math.sqrt((double)((float)dx) * dx + dy * dy + dz * dz);
               this.setDeltaMovement(dx / d01 * (double)0.5F, dx / d01 * (double)0.5F, dz / d01 * (double)0.5F);
            }

            if (this.getBossType() >= 2 && this.getBossType() <= 5 && this.getTarget() != null) {
               if (this.getAttackTick3() == 61) {
                  this.noPhysics = false;
               }

               if (this.getAttackTick3() > 10 && this.onGround() && !this.isStomp) {
                  for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)5.0F, 0.1, (double)5.0F))) {
                     if (e instanceof LivingEntity && !(e instanceof C845092)) {
                        if (!(e instanceof Player)) {
                           this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                        } else {
                           e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                        }
                     }
                  }

                  for(ServerPlayer player : ((ServerLevel)this.level).players()) {
                     C842116.SimpleNetworkWrapper.sendTo(new C846623(this.getX(), this.getY() + 0.1, this.getZ(), (double)20.0F, (double)0.0F, (double)0.0F, 0), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
                  }

                  this.removeTag("isJumping");
                  this.isStomp = true;
               }

               if (this.myOwner != null && this.myOwner.getAttackID3() != 2) {
                  this.setAttackID3(0);
                  this.setAttackTick3(0);
               }
            }
         }

         if (this.getAttackID3() == 3) {
            if (this.getBossType() == 0) {
               if (this.chesses[1] != null) {
                  this.chesses[1].setAttackID3(3);
               }

               if (this.getAttackTick3() < 60) {
                  for(int i = 2; i < this.chesses.length; ++i) {
                     if (this.chesses[i] != null && !this.chesses[i].getTags().contains("Bye")) {
                        double dx = Math.cos((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.015);
                        double dz = Math.sin((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.015);
                        double dy = (double)1.0F;
                        double ddx = this.getX() + dx - this.chesses[i].getX();
                        double ddy = this.getY() + dy - this.chesses[i].getY();
                        double ddz = this.getZ() + dz - this.chesses[i].getZ();
                        this.chesses[i].setDeltaMovement(ddx * 0.05, ddy * 0.05, ddz * 0.05);
                     }
                  }
               } else {
                  for(int i = 2; i < this.chesses.length; ++i) {
                     if (this.chesses[i] != null && !this.chesses[i].getTags().contains("Bye")) {
                        double dx = Math.cos((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.015);
                        double dz = Math.sin((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.015);
                        double dy = (double)1.0F;
                        this.chesses[i].setPos(this.getX() + dx, this.getY() + (double)0.5F, this.getZ() + dz);
                     }
                  }
               }
            }

            if (this.getBossType() == 1) {
               if (this.getAttackTick3() == 1 && this.getTarget() != null) {
                  this.isStomp = false;
                  double d0 = this.distanceToSqr(this.getTarget());
                  double d1 = this.getTarget().getX() - this.getX();
                  double d2 = this.getTarget().getY((double)0.5F) - this.getY((double)1.0F);
                  double d3 = this.getTarget().getZ() - this.getZ();
                  float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;
                  double time = (double)15.0F;
                  double jumpHeight = (double)3.0F;
                  switch (this.getBossType()) {
                     case 0:
                        jumpHeight = (double)20.0F;
                        time = (double)28.0F;
                        break;
                     case 1:
                        jumpHeight = (double)20.0F;
                        time = d0 / (double)5.0F;
                        break;
                     case 2:
                        jumpHeight = (double)3.0F;
                        time = d0 / (double)5.0F;
                        break;
                     case 3:
                        jumpHeight = (double)20.0F;
                        time = (double)58.0F;
                        break;
                     case 4:
                        jumpHeight = (double)3.0F;
                        time = d0 / (double)5.0F;
                        break;
                     case 5:
                        jumpHeight = (double)3.0F;
                        time = (double)28.0F;
                  }

                  double velocityX = d1 / d0 * time;
                  double velocityY = d2 / d0 * time;
                  double velocityZ = d3 / d0 * time;
                  double gravity = 0.08;
                  velocityY = Math.sqrt((double)2.0F * gravity * jumpHeight);
                  this.setDeltaMovement(velocityX, velocityY, velocityZ);
               }

               if (this.getAttackTick3() > 20) {
                  this.setDeltaMovement(this.getDeltaMovement().add((double)0.0F, -0.1, (double)0.0F));
               }

               if (this.getAttackTick3() > 20 && this.onGround() && !this.isStomp) {
                  for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)2.5F, 0.1, (double)2.5F))) {
                     if (e instanceof LivingEntity && !(e instanceof C845092)) {
                        if (!(e instanceof Player)) {
                           this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                        } else {
                           e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                        }
                     }
                  }

                  for(ServerPlayer player : ((ServerLevel)this.level).players()) {
                     C842116.SimpleNetworkWrapper.sendTo(new C846623(this.getX(), this.getY() + 0.1, this.getZ(), (double)20.0F, (double)0.0F, (double)0.0F, 0), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
                  }

                  this.isStomp = true;
                  this.setAttackID3(0);
                  this.setAttackTick3(0);
               }

               returns = 50;
            }

            if (this.getBossType() >= 2 && this.getBossType() <= 5) {
               for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)0.5F))) {
                  if (e instanceof LivingEntity && !(e instanceof C845092)) {
                     if (!(e instanceof Player)) {
                        this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                     } else {
                        e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                     }
                  }
               }
            }

            returns = 300;
         }

         if (this.getAttackID3() == 4) {
            if (this.getBossType() == 0) {
               if (this.chesses[1] != null) {
                  this.chesses[1].setAttackID3(4);
               }

               if (this.getAttackTick3() < 60) {
                  for(int i = 2; i < this.chesses.length; ++i) {
                     if (this.chesses[i] != null && !this.chesses[i].getTags().contains("Bye")) {
                        double dx = Math.cos((double)this.tickCount * 0.025) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.05);
                        double dz = Math.sin((double)this.tickCount * 0.025) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.05);
                        double dy = (double)1.0F;
                        double ddx = this.getX() + dx - this.chesses[i].getX();
                        double ddy = this.getY() + dy - this.chesses[i].getY();
                        double ddz = this.getZ() + dz - this.chesses[i].getZ();
                        this.chesses[i].setDeltaMovement(ddx * 0.05, ddy * 0.05, ddz * 0.05);
                     }
                  }
               } else {
                  for(int i = 2; i < this.chesses.length; ++i) {
                     if (this.chesses[i] != null && !this.chesses[i].getTags().contains("Bye")) {
                        double dx = Math.cos((double)this.tickCount * 0.025) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.05);
                        double dz = Math.sin((double)this.tickCount * 0.025) * (double)i * (double)5.0F * Math.cos((double)this.tickCount * 0.05);
                        double dy = (double)1.0F;
                        this.chesses[i].setPos(this.getX() + dx, this.getY() + (double)0.5F, this.getZ() + dz);
                     }
                  }
               }
            }

            if (this.getBossType() == 1) {
               if (this.x == (double)0.0F && this.y == (double)0.0F && this.z == (double)0.0F) {
                  this.setAttackTick3(1);
               }

               int a = 20;
               if (this.getAttackTick3() == 1 && this.getTarget() != null) {
                  this.x = this.getTarget().getX() + rand.nextGaussian() * (double)30.0F;
                  this.y = this.getTarget().getY() + rand.nextDouble() * (double)30.0F;
                  this.z = this.getTarget().getZ() + rand.nextGaussian() * (double)30.0F;
               }

               if (a > this.getAttackTick3()) {
                  double dx = this.x - this.getX();
                  double dy = this.y - this.getY();
                  double dz = this.z - this.getZ();
                  Math.sqrt((double)((float)dx) * dx + dy * dy + dz * dz);
                  this.setDeltaMovement(dx * 0.2, dy * 0.2, dz * 0.2);
               }

               if (a < this.getAttackTick3() && this.getTarget() != null) {
                  double dx = this.getTarget().getX() - this.getX();
                  double dy = this.getTarget().getY() - this.getY();
                  double dz = this.getTarget().getZ() - this.getZ();
                  double d01 = Math.sqrt((double)((float)dx) * dx + dy * dy + dz * dz);
                  if (this.getAttackTick3() == 1 + a) {
                     this.dashDis = 80;
                     this.noPhysics = true;
                     this.isDash = true;
                     this.setNoGravity(true);
                     this.x = this.getX() + dx / d01 * (double)this.dashDis;
                     this.y = this.getY() + dy / d01 * (double)this.dashDis;
                     this.z = this.getZ() + dz / d01 * (double)this.dashDis;
                  }

                  for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)0.5F))) {
                     if (e instanceof LivingEntity && !(e instanceof C845092)) {
                        if (!(e instanceof Player)) {
                           this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                        } else {
                           e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                        }
                     }
                  }

                  double d0 = Math.sqrt((double)((float)(this.x - this.getX())) * (this.x - this.getX()) + (this.y - this.getY()) * (this.y - this.getY()) + (this.z - this.getZ()) * (this.z - this.getZ()));
                  this.dashSpeed = 1.6;
                  if (this.getAttackTick3() > 2 && d0 > (double)4.0F) {
                     double dx1 = this.x - this.getX();
                     double dy1 = this.y - this.getY();
                     double dz1 = this.z - this.getZ();
                     double d011 = Math.sqrt((double)((float)(dx1 * dx1)) + dy1 * dy1 + dz1 * dz1);
                     this.setDeltaMovement(dx1 / d011 * this.dashSpeed, dy1 / d011 * this.dashSpeed, dz1 / d011 * this.dashSpeed);
                  }

                  if (this.getAttackTick3() > 2 && d0 < (double)4.0F) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.noPhysics = false;
                     this.isDash = false;
                     this.setNoGravity(false);
                     this.setAttackID3(0);
                     this.setAttackTick3(0);
                  }
               }
            }

            if (this.getBossType() >= 2 && this.getBossType() <= 5) {
               for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)0.5F))) {
                  if (e instanceof LivingEntity && !(e instanceof C845092)) {
                     if (!(e instanceof Player)) {
                        this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                     } else {
                        e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                     }
                  }
               }
            }

            returns = 300;
         }

         if (this.myOwner != null && this.myOwner.getTarget() != null && (this.getTarget() == null || rand.nextInt(100) == 0)) {
            this.setTarget(this.myOwner.getTarget());
         }

         if (this.getTarget() == null && (double)this.getMaxHelPo() * 0.6 - (double)1.0F > (double)this.getHelPo()) {
            this.heal(1.0F);
         }

         if (this.getAttackID3() == 500) {
            if (this.getAttackTick3() == 1 && this.getTarget() != null) {
               this.isStomp = false;
               double d0 = this.distanceToSqr(this.getTarget());
               double d1 = this.getTarget().getX() - this.getX();
               double d2 = this.getTarget().getY((double)0.5F) - this.getY((double)1.0F);
               double d3 = this.getTarget().getZ() - this.getZ();
               float f = Mth.sqrt(Mth.sqrt((float)d0)) * 0.8F;
               double time = (double)15.0F;
               double jumpHeight = (double)3.0F;
               switch (this.getBossType()) {
                  case 0:
                     jumpHeight = (double)20.0F;
                     time = (double)28.0F;
                     break;
                  case 1:
                     jumpHeight = (double)20.0F;
                     time = d0 / (double)5.0F;
                     break;
                  case 2:
                     jumpHeight = (double)3.0F;
                     time = d0 / (double)5.0F;
                     break;
                  case 3:
                     jumpHeight = (double)20.0F;
                     time = (double)58.0F;
                     break;
                  case 4:
                     jumpHeight = (double)3.0F;
                     time = d0 / (double)5.0F;
                     break;
                  case 5:
                     jumpHeight = (double)3.0F;
                     time = (double)28.0F;
               }

               double velocityX = d1 / d0 * time;
               double velocityY = d2 / d0 * time;
               double velocityZ = d3 / d0 * time;
               double gravity = 0.08;
               velocityY = Math.sqrt((double)2.0F * gravity * jumpHeight);
               this.setDeltaMovement(velocityX, velocityY, velocityZ);
            }

            if (this.getAttackTick3() > 10 && this.onGround() && !this.isStomp) {
               for(LivingEntity e : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)2.5F, 0.1, (double)2.5F))) {
                  if (e instanceof LivingEntity && !(e instanceof C845092)) {
                     if (!(e instanceof Player)) {
                        this.hurt(e, this.level.damageSources().mobAttack(this), 10.0F);
                     } else {
                        e.hurt(this.level.damageSources().mobAttack(this), 10.0F);
                     }
                  }
               }

               for(ServerPlayer player : ((ServerLevel)this.level).players()) {
                  C842116.SimpleNetworkWrapper.sendTo(new C846623(this.getX(), this.getY() + 0.1, this.getZ(), (double)20.0F, (double)0.0F, (double)0.0F, 0), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
               }

               this.isStomp = true;
            }

            returns = 50;
         }

         if (this.tickCount % 10 == 5 && this.getBossType() != 0 && (this.myOwner == null || this.myOwner != null && (this.myOwner.isRemoved() || this.myOwner.distanceTo(this) > 120.0F)) || this.getY() < (double)-80.0F && this.getBossType() != 0) {
            this.addTag("Bye");
            this.position = new Vec3((double)1000000.0F, (double)1000000.0F, (double)100000.0F);
            this.myOwner = null;
            this.setHelPo(-1.0F);
            this.setOut(RemovalReason.DISCARDED);
         }

         if (this.tickCount % 10 == 5 && this.getBossType() == 0) {
            this.chesses[0] = this;
            int i = 1;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(1);
               this.chesses[i].setPos(this.getX() + (double)5.0F, this.getY() + (double)0.5F, this.getZ());
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(2);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() + (double)10.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(2);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() - (double)5.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(3);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() + (double)15.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(3);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() - (double)10.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(4);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() + (double)20.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            ++i;
            if (this.chesses[i] == null || this.chesses[i] != null && (this.chesses[i].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[i].uuid) == this)) {
               this.chesses[i] = new C845092((EntityType)C843086.CHESS.get(), this.level);
               this.chesses[i].setBossType(4);
               this.chesses[i].myOwner = this;
               this.chesses[i].setHelPo(this.getMaxHelPo());
               this.chesses[i].setAttackID3(this.getAttackID3());
               this.chesses[i].setAttackTick3(this.getAttackTick3());
               this.chesses[i].setPos(this.getX() - (double)15.0F, this.getY() + (double)0.5F, this.getZ());
               this.level.addFreshEntity(this.chesses[i]);
            }

            for(int var48 = 8; var48 < this.chesses.length; ++var48) {
               if (this.chesses[var48] == null || this.chesses[var48] != null && (this.chesses[var48].isRemoved() || ((ServerLevel)this.level).getEntities().get(this.chesses[var48].uuid) == this)) {
                  this.chesses[var48] = new C845092((EntityType)C843086.CHESS.get(), this.level);
                  this.chesses[var48].setBossType(5);
                  this.chesses[var48].myOwner = this;
                  this.chesses[var48].setHelPo(this.getMaxHelPo());
                  this.chesses[var48].setAttackID3(this.getAttackID3());
                  this.chesses[var48].setAttackTick3(this.getAttackTick3());
                  this.chesses[var48].setPos(this.getX() - (double)15.0F + (double)((var48 - 8) * 5), this.getY() + (double)0.5F, this.getZ() + (double)5.0F);
                  this.level.addFreshEntity(this.chesses[var48]);
               }
            }
         }

         if (this.getTags().contains("Init") && this.getBossType() == 0 && this.chesses[0] == null) {
            this.setAttackID3(-5000);
            if (this.getAttackTick3() > 10) {
               this.setAttackTick3(0);
            }
         }

         if (this.getAttackID3() > 0) {
            if (this.getAttackID3() == 1 && this.getAttackTick3() == 1) {
               for(int i = 1; i < this.chesses.length; ++i) {
                  if (this.chesses[i] != null && this.chesses[i].getAttackID3() == 0 && this.chesses[i].getBossType() == 4) {
                     this.chesses[i].setAttackID3(1);
                     this.chesses[i].setAttackTick3(0);
                  }
               }
            }

            if (this.getAttackID3() == 2 && this.getAttackTick3() == 1) {
               for(int i = 1; i < this.chesses.length; ++i) {
                  if (this.chesses[i] != null && this.chesses[i].getAttackID3() == 0 && this.chesses[i].getBossType() != 10) {
                     this.chesses[i].setAttackID3(2);
                     this.chesses[i].setAttackTick3(0);
                  }
               }
            }

            if (this.getAttackID3() == 3 && this.getAttackTick3() == 1) {
               for(int i = 1; i < this.chesses.length; ++i) {
                  if (this.chesses[i] != null && this.chesses[i].getAttackID3() == 0 && this.chesses[i].getBossType() != 10) {
                     this.chesses[i].setAttackID3(3);
                     this.chesses[i].setAttackTick3(0);
                  }
               }
            }

            if (this.getAttackID3() == 4 && this.getAttackTick3() == 1) {
               for(int i = 1; i < this.chesses.length; ++i) {
                  if (this.chesses[i] != null && this.chesses[i].getAttackID3() == 0 && this.chesses[i].getBossType() != 10) {
                     this.chesses[i].setAttackID3(4);
                     this.chesses[i].setAttackTick3(0);
                  }
               }
            }
         }

         this.setGlowingTag(this.getAttackID3() > 0);
         if ((double)this.getHelPo() <= (double)this.getMaxHelPo() * 0.6) {
            for(int i = 2; i < this.chesses.length; ++i) {
               if (this.chesses[i] != null && (this.chesses[i].getAttackID3() == 0 || this.chesses[i].getAttackID3() == 2 && !this.chesses[i].getTags().contains("isJumping"))) {
                  if (this.chesses[i].getTags().contains("Bye")) {
                     continue;
                  }

                  double dx = Math.cos((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)30.0F;
                  double dz = Math.sin((double)this.tickCount * 0.025 + (double)i * Math.PI * 0.372) * (double)30.0F;
                  double dy = Math.sin((double)this.tickCount * 0.01 + (double)i * Math.PI * 0.04) * (double)5.0F;
                  if (this.getTarget() != null) {
                     this.chesses[i].setPos(this.getTarget().getX() + dx, this.getTarget().getY() + (double)10.0F + dy, this.getTarget().getZ() + dz);
                  } else {
                     this.chesses[i].setPos(this.getX() + dx, this.getY() + (double)10.0F + dy, this.getZ() + dz);
                  }
               }

               if (this.chesses[1] != null && this.chesses[1].getAttackID3() == 0) {
                  double dx1 = Math.cos((double)this.tickCount * -0.05 + (double)i * Math.PI * 0.43) * (double)10.0F;
                  double dz1 = Math.sin((double)this.tickCount * -0.05 + (double)i * Math.PI * 0.43) * (double)10.0F;
                  double dy1 = Math.sin((double)this.tickCount * 0.05 + (double)i * Math.PI * 0.43) * (double)5.0F;
                  this.chesses[1].setPos(this.getX() + dx1, this.getY() + (double)10.0F + dy1, this.getZ() + dz1);
               }
            }

            label374:
            if (this.getTarget() != null && this.getAttackTick3() == 0 && this.getBossType() == 0) {
               switch (rand.nextInt(4)) {
                  case 0 -> this.setAttackID3(1);
break label374;
                  case 1 -> this.setAttackID3(2);
break label374;
                  case 2 -> this.setAttackID3(3);
break label374;
                  case 3 -> this.setAttackID3(4);
               }
            }
         }

         if ((double)this.getHelPo() > (double)this.getMaxHelPo() * 0.6 && this.getTarget() != null && this.tickCount % 25 == 0 && this.chesses.length > 0) {
            C845092 randomChess = this.chesses[rand.nextInt(this.chesses.length)];
            if (randomChess != null) {
               randomChess.setAttackID3(500);
               randomChess.setAttackTick3(0);
            }
         }

         if (this.getAttackTick3() > returns) {
            this.setAttackTick3(0);
            this.setAttackID3(0);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   static {
      TYPE = SynchedEntityData.defineId(C845092.class, EntityDataSerializers.INT);
      ATTACK_ID3 = SynchedEntityData.defineId(C845092.class, EntityDataSerializers.INT);
      ATTACK_TICK3 = SynchedEntityData.defineId(C845092.class, EntityDataSerializers.INT);
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            boolean f = p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
            return f;
         }
      };
   }
}


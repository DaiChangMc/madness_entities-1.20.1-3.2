package net.madness.entity.demon;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.madness.entity.C843285;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.event.event_entity.C842411;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.Level;

public class C845701 extends C843285 implements RangedAttackMob {
   private static final Predicate NOT_UNDEAD = new Predicate() {
      public boolean apply(@Nullable Entity p_apply_1_) {
         boolean f = p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
         return f || p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).attackable();
      }
   };

   public C845701(EntityType that, Level worldIn) {
      super(that, worldIn);
      this.setSize(1.9F, 0.6F);
      this.fireImmune();
      this.xpReward = 50;
   }

   public C842167 getAttackerMode() {
      return C842167.BOW;
   }

   public C848610 enemytype() {
      return C848610.DEMON;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(0, new RangedAttackGoal(this, (double)1.0F, 30, 20.0F));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 0, false, false, NOT_UNDEAD));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.ZOMBIFIED_PIGLIN_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.BLAZE_DEATH;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_HORSE_DEATH;
   }

   public void aiStep() {
      super.aiStep();
   }

   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.tickCount % 20 == 0) {
         this.heal(1.0F);
      }

   }

   public void setInWeb() {
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      if (target != null) {
         double d0 = target.getX() - this.getX();
         double d1 = target.getY(0.3333333333333333) - this.getY(0.8);
         double d2 = target.getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         LargeFireball entitywitherskull = this.getFireball(d0, d1, d2, 1);
         entitywitherskull.setPos(this.getX() + this.getViewVector(1.0F).x, this.getY(0.8), this.getZ() + this.getViewVector(1.0F).z);
         this.playSound(SoundEvents.GHAST_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(entitywitherskull);
      }

   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level().isClientSide) {
         for(int count = 5; count > 0; --count) {
            switch (this.rand.nextInt(7)) {
               case 0:
                  this.spawnAtLocation(Items.MAGMA_CREAM, this.rand.nextInt(5));
                  break;
               case 1:
                  this.spawnAtLocation(Items.FIRE_CHARGE, this.rand.nextInt(5));
                  break;
               case 2:
                  this.spawnAtLocation(Items.BLAZE_ROD, this.rand.nextInt(5));
                  break;
               case 3:
                  this.spawnAtLocation(Items.BLAZE_POWDER, this.rand.nextInt(5));
                  break;
               case 4:
                  this.spawnAtLocation(Items.BONE, this.rand.nextInt(5));
                  break;
               case 5:
                  this.spawnAtLocation(Items.COOKIE, this.rand.nextInt(5));
            }
         }
      }

   }

   public void fall(float distance, float damageMultiplier) {
   }

   public void addPotionEffect(Potion potioneffectIn) {
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)64.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)40.0F).add(Attributes.ARMOR, (double)4.0F);
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   protected boolean canBeRidden(Entity entityIn) {
      return false;
   }

   public boolean isNonBoss() {
      return false;
   }

   public void setSwingingArms(boolean swingingArms) {
   }
}


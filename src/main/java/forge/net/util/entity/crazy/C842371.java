package net.madness.entity.crazy;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.damagesource.C840694;
import net.madness.entity.C846931;
import net.madness.entity.ai.C847063;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.entity.demon.C840057;
import net.madness.entity.demon.C844609;
import net.madness.entity.demon.C845701;
import net.madness.entity.demon.C846851;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.crazyentity.C843109;
import net.minecraft.crazyentity.C844901;
import net.minecraft.crazyentity.C846853;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

public class C842371 extends C846931 {
   private static final EntityDataAccessor VANISH;
   private static final EntityDataAccessor ENEMY_ID;
   private static final EntityDataAccessor ENEMY_CLOTHE;
   private static final EntityDataAccessor ATK_ID;
   private static final EntityDataAccessor ATK_TICK;
   public static int attackDamage;
   int addHealth = 40;
   public boolean isSpawned = false;
   private int idleTime2;
   protected int dur = 0;
   private boolean vanish;
   public int deathTick;
   private static final Predicate NOT_UNDEAD;

   public C842371(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.setSize(0.6F, 1.8F);
      this.fireImmune();
      this.setHelPo(this.getMaxHelPo());
      this.xpReward = 300000;
      this.setAttackID(666);
   }

   public boolean m_601939_() {
      return !C842411.m_692351_();
   }

   public float getMaxHelPo() {
      return 2400.0F;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(1, new C843090());
      this.goalSelector.addGoal(1, new C847783());
      this.goalSelector.addGoal(1, new C843781());
      this.goalSelector.addGoal(1, new C841125());
      this.goalSelector.addGoal(1, new C846575());
      this.goalSelector.addGoal(1, new C846615());
      this.goalSelector.addGoal(1, new C846983());
      this.goalSelector.addGoal(1, new C840336());
      this.goalSelector.addGoal(2, new C847063(this, 1.2));
      this.targetSelector.addGoal(0, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 0, false, false, NOT_UNDEAD));
   }

   protected void endPhase() {
      ++this.deathTick;
      this.setNoGravity(true);
      if (this.deathTick > 200) {
         if (!this.isKilled) {
            C844901.saveBossData(1);
            C843109.saveBossData(3);
         }

         if (!this.level().isClientSide) {
            boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level(), this);
            this.setOut(RemovalReason.DISCARDED);
         }
      }

   }

   public C848610 enemytype() {
      return C848610.CRAZY_HUMAN;
   }

   public C842167 getMode() {
      if (this.isArcher()) {
         return C842167.BOW;
      } else {
         return this.isMage() ? C842167.MAGIC : C842167.SWORD;
      }
   }

   public boolean isMage() {
      if (this.getTags().contains("Mage")) {
         return true;
      } else {
         return this.getEnemyID() == 3;
      }
   }

   public boolean isArcher() {
      if (this.getTags().contains("Archer")) {
         return true;
      } else {
         return this.getEnemyID() == 2;
      }
   }

   public boolean isBomb() {
      return this.getEnemyID() == 4;
   }

   public int getWearId() {
      return (Integer)this.entityData.get(ENEMY_CLOTHE);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      Random rand = new Random();
      this.entityData.define(VANISH, false);
      this.entityData.define(ATK_ID, 0);
      this.entityData.define(ATK_TICK, 0);
      this.entityData.define(ENEMY_ID, rand.nextInt(3) + 1);
      this.entityData.define(ENEMY_CLOTHE, rand.nextInt(3) + 1);
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putInt("a_id", this.m_695198_());
      p_70037_1_.putInt("a_Tick", this.m_696298_());
      p_70037_1_.putInt("e_id", this.getEnemyID());
      p_70037_1_.putBoolean("van", this.isVanish());
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setAttackID(p_70037_1_.getInt("a_id"));
      this.setAttackTick(p_70037_1_.getInt("a_Tick"));
      this.setEnemyID(p_70037_1_.getInt("e_id"));
      this.setVanish(p_70037_1_.getBoolean("van"));
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return (SoundEvent)C843086.SE_CRAZY_KNIGHT_HURT.get();
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.WITHER_DEATH;
   }

   private void setVanish(boolean c) {
      this.entityData.set(VANISH, c);
   }

   public boolean isVanish() {
      return (Boolean)this.entityData.get(VANISH);
   }

   private void setEnemyID(int c) {
      this.entityData.set(ENEMY_ID, c);
   }

   public int getEnemyID() {
      return (Integer)this.entityData.get(ENEMY_ID);
   }

   public void tick() {
      super.tick();
      this.updateAnimation();
   }

   public void setBomb() {
      this.entityData.set(ENEMY_ID, 4);
      this.setSize(0.3F, 0.8F);
   }

   public void aiStep() {
      super.aiStep();
      if (this.m_695198_() == 666) {
         if (!this.level.isClientSide) {
            this.setDeltaMovement(Vec3.ZERO);
            this.navigation.stop();
            this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 10, 100, false, false));
            if (this.m_696298_() > 160) {
               this.setAttackID(0);
            }
         }

         double time = (double)this.tickCount * 0.012;
         double outer = (double)3.0F * Math.min((double)this.m_696298_() * 0.03, (double)2.0F);
         double inner = 1.8 * Math.min((double)this.m_696298_() * 0.03, (double)2.0F);
         int points = 50;

         for(int i = 0; i < points; ++i) {
            double angle = (Math.PI * 2D) * (double)i / (double)points + time;
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + outer * Math.cos(angle), this.getY() + 0.05, this.getZ() + outer * Math.sin(angle), (double)0.0F, (double)0.0F, (double)0.0F);
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + inner * Math.cos(-angle), this.getY() + 0.05, this.getZ() + inner * Math.sin(-angle), (double)0.0F, (double)0.0F, (double)0.0F);
         }

         int starPoints = 5;
         double radius = outer;
         Vec3[] pts = new Vec3[starPoints];

         for(int i = 0; i < starPoints; ++i) {
            double angle = (Math.PI * 2D) * (double)i / (double)starPoints + time;
            double x = this.getX() + radius * Math.cos(angle);
            double z = this.getZ() + radius * Math.sin(angle);
            pts[i] = new Vec3(x, this.getY() + 0.05, z);
         }

         for(int i = 0; i < starPoints; ++i) {
            Vec3 start = pts[i];
            Vec3 end = pts[(i + 2) % starPoints];

            for(int j = 0; j < 20; ++j) {
               double t = (double)j / (double)20.0F;
               double x = start.x + (end.x - start.x) * t;
               double y = start.y;
               double z = start.z + (end.z - start.z) * t;
               this.level().addParticle(ParticleTypes.FLAME, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }
      }

      if (!this.level.isClientSide && this.getTarget() == null && this.isVanish() && this.rand.nextInt(500) == 0) {
         this.setVanish(false);
      }

      if ((this.getMaxHealth() - this.getHealth()) / 5.0F > 0.0F) {
         float var10000 = (this.getMaxHealth() - this.getHealth()) / 5.0F;
      } else {
         float var29 = 1.0F;
      }

      if (!this.isNoAi()) {
         if (this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)225.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)40.0F && this.getRandom().nextInt(60) == 0) {
            this.setVanish(!this.isVanish());
         }

         int max = 100;
         if (C846853.dawnOnTheWorld) {
            if (this.random.nextInt(100) == 0 && this.m_695198_() != 666) {
               this.spawnBomb();
            }

            max = 50;
         }

         if (C846853.getFixedBoi) {
            if (this.random.nextInt(50) == 0 && this.m_695198_() != 666) {
               this.spawnBomb();
            }

            max = 20;
         }

         if (this.getRandom().nextInt(max) == 0) {
            this.entityData.set(ENEMY_ID, this.getRandom().nextInt(3) + 1);
         }

         if (this.isArcher()) {
            if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)225.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)40.0F && !this.level().isClientSide) {
               this.setAttackID(21);
            }

            if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)490.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)140.0F && !this.level().isClientSide) {
               this.setAttackID(23);
            }

            if (this.m_695198_() == 0 && this.getAttackTarget() != null && (this.distanceToSqr(this.getAttackTarget()) < (double)49.0F || Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)5.0F) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0 && !this.level().isClientSide) {
               this.setAttackID(22);
            }
         } else if (this.isMage()) {
            if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)225.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)40.0F && !this.level().isClientSide) {
               this.setAttackID(31);
               this.dur = this.getRandom().nextInt(321);
            }

            if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)490.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)140.0F && !this.level().isClientSide) {
               this.setAttackID(33);
            }

            if (this.m_695198_() == 0 && this.getAttackTarget() != null && (this.distanceToSqr(this.getAttackTarget()) < (double)49.0F || Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)5.0F) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0 && !this.level().isClientSide) {
               this.setAttackID(22);
            }
         } else {
            if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)16.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)8.0F && !this.level().isClientSide) {
               this.setAttackID(1);
            }

            if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)49.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)14.0F && !this.level().isClientSide) {
               this.setAttackID(11);
            }

            if ((this.m_695198_() != 0 || this.getAttackTarget() == null || !(this.distanceToSqr(this.getAttackTarget()) < (double)100.0F) || !(Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)25.0F)) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0 && !this.level().isClientSide) {
               this.setAttackID(2);
            }
         }
      }

   }

   protected void customServerAiStep() {
      if (this.getAttackTarget() != null && this.rand.nextInt(20) == 0) {
         List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)128.0F, (double)128.0F, (double)128.0F));
         if (list != null && !list.isEmpty()) {
            for(int i = 0; i < list.size(); ++i) {
               Entity entity2 = (Entity)list.get(i);
               if (this.getAttackTarget() != null && entity2 != this.getAttackTarget() && entity2 instanceof Mob) {
                  double range = ((Mob)entity2).getAttribute(Attributes.FOLLOW_RANGE).getBaseValue();
                  ((Mob)entity2).getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(range > (double)64.0F ? range : (double)128.0F);
                  ((Mob)entity2).setTarget(this.getAttackTarget());
                  ((Mob)entity2).setLastHurtByMob(this.getAttackTarget());
               }
            }
         }
      }

      super.customServerAiStep();
      if (this.tickCount % 50 == 0) {
         this.heal(1.0F + (float)this.rand.nextInt(4));
      }

      if (this.tickCount % 500 == 0) {
         this.heal(1.0F + (float)this.rand.nextInt(4));
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((double)this.AddHealth());
      }

   }

   private void updateAnimation() {
      if (this.m_695198_() != 0) {
         this.getViewVector(1.0F);
         this.setAttackTick(this.m_696298_() + 1);
      }

   }

   public int AddHealth() {
      return this.addHealth = (int)this.getMaxHealth() + this.rand.nextInt(5);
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
      if (this.level.isClientSide) {
         return false;
      } else {
         try {
            this.removeAllEffects();
         } catch (Exception var9) {
         }

         Entity entity = source.getEntity();
         if (!(entity instanceof C842371) && (!this.isVanish() || source.getDirectEntity() == null)) {
            if (entity instanceof LivingEntity) {
               this.setAttackTarget((LivingEntity)entity);
               this.setRevengeTarget((LivingEntity)entity);
               List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)64.0F, (double)64.0F, (double)64.0F));
               if (list != null && !list.isEmpty()) {
                  for(int i = 0; i < list.size(); ++i) {
                     Entity entity2 = (Entity)list.get(i);
                     if (this.getAttackTarget() != null && entity2 != this.getAttackTarget() && entity2 instanceof Mob) {
                        double range = ((Mob)entity2).getAttribute(Attributes.FOLLOW_RANGE).getBaseValue();
                        ((Mob)entity2).getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(range > (double)64.0F ? range : (double)128.0F);
                        ((Mob)entity2).setTarget((LivingEntity)entity);
                        ((Mob)entity2).setLastHurtByMob((LivingEntity)entity);
                     }
                  }
               }
            }

            if (source.getEntity() != null && this.rand.nextInt(3) == 0) {
               float rotationYawHead = this.yHeadRot;
               this.setYRot(rotationYawHead);
               this.yRotO = rotationYawHead;
               switch (this.rand.nextInt(4)) {
                  case 0:
                     this.xxa = -1.0F;
                     this.zza = 0.99F;
                     break;
                  case 1:
                     this.xxa = -0.6F;
                     this.zza = 0.25F;
                     break;
                  case 2:
                     this.xxa = 0.6F;
                     this.zza = 0.25F;
                     break;
                  case 3:
                     this.xxa = 1.0F;
                     this.zza = 0.99F;
               }

               Level var10000 = this.level();
               Player var10001 = (Player)null;
               double var10002 = this.getX();
               double var10003 = this.getEyeY();
               double var10004 = this.getZ();
               SoundEvent var10005 = SoundEvents.SHIELD_BLOCK;
               this.getSoundSource();
               var10000.playSound(var10001, var10002, var10003, var10004, var10005, SoundSource.VOICE, 5.0F, 1.0F);
               this.setDeltaMovement(this.getDeltaMovement().add((double)0.0F, 0.2, (double)0.0F));
               return false;
            } else {
               return super.hurt(source, amount);
            }
         } else {
            return false;
         }
      }
   }

   public int m_695198_() {
      return (Integer)this.entityData.get(ATK_ID);
   }

   public int m_696298_() {
      return (Integer)this.entityData.get(ATK_TICK);
   }

   public void setAttackID(int id) {
      this.entityData.set(ATK_ID, id);
      this.setAttackTick(0);
      this.level().broadcastEntityEvent(this, (byte)(-this.m_695198_()));
   }

   private void setAttackTick(int id) {
      this.entityData.set(ATK_TICK, id);
   }

   protected void spawnBomb() {
      C849374 k = new C849374((EntityType)C843086.CRAZY_KNIGHT.get(), this.level());
      k.setPos(this.getX() + (double)this.random.nextInt(20) - (double)10.0F, this.getY(), this.getZ() + (double)this.random.nextInt(20) - (double)10.0F);
      k.setBomb();
      k.setAttackID(666);
      this.level().addFreshEntity(k);
   }

   protected void castSpell() {
      LivingEntity entitylivingbase = this.getAttackTarget();
      if (entitylivingbase != null) {
         double d0 = Math.min(entitylivingbase.getY(), this.getY());
         double d1 = Math.max(entitylivingbase.getY(), this.getY()) + (double)1.0F;
         float f = (float)Mth.atan2(entitylivingbase.getZ() - this.getZ(), entitylivingbase.getX() - this.getX());

         for(int l = 0; l < 16; ++l) {
            double d2 = (double)1.25F * (double)(l + 1);
            int j = 1 * l;
            this.spawnFangs(this.getX() + (double)Mth.cos(f) * d2, this.getZ() + (double)Mth.sin(f) * d2, d0, d1, f, j);
         }

         for(int l = 0; l < 16; ++l) {
            double d2 = (double)1.25F * (double)(l + 1);
            int j = 1 * l;
            this.spawnFangs(this.getX() + (double)Mth.cos(f) * d2 * (double)2.2F, this.getZ() + (double)Mth.sin(f) * d2, d0, d1, f, j);
         }

         for(int l = 0; l < 16; ++l) {
            double d2 = (double)1.25F * (double)(l + 1);
            int j = 1 * l;
            this.spawnFangs(this.getX() + (double)Mth.cos(f) * d2, this.getZ() + (double)Mth.sin(f) * d2 * (double)2.2F, d0, d1, f, j);
         }
      }

   }

   private void spawnFangs(double p_190876_1_, double p_190876_3_, double p_190876_5_, double p_190876_7_, float p_190876_9_, int p_190876_10_) {
      BlockPos blockpos = new BlockPos((int)p_190876_1_, (int)p_190876_7_, (int)p_190876_3_);
      boolean flag = false;
      double d0 = (double)0.0F;

      do {
         BlockPos blockpos1 = blockpos.below();
         BlockState blockstate = this.level().getBlockState(blockpos1);
         if (blockstate.isFaceSturdy(this.level(), blockpos1, Direction.UP)) {
            if (!this.level().isEmptyBlock(blockpos)) {
               BlockState blockstate1 = this.level().getBlockState(blockpos);
               VoxelShape voxelshape = blockstate1.getCollisionShape(this.level(), blockpos);
               if (!voxelshape.isEmpty()) {
                  d0 = voxelshape.max(Axis.Y);
               }
            }

            flag = true;
            break;
         }

         blockpos = blockpos.below();
      } while(blockpos.getY() >= Mth.floor(p_190876_5_) - 1);

      if (flag) {
         this.level().addFreshEntity(new EvokerFangs(this.level(), p_190876_1_, (double)blockpos.getY() + d0, p_190876_3_, p_190876_9_, p_190876_10_, this));
      }

   }

   private void throwArrow() {
      if (!this.level().isClientSide && this.getAttackTarget() != null) {
         double d3 = this.getAttackTarget().getX() - this.getX();
         double d4 = this.getAttackTarget().getY() - this.getY() - (double)1.0F;
         double d5 = this.getAttackTarget().getZ() - this.getZ();
         double d6 = (double)Mth.sqrt((float)(d3 * d3 + d5 * d5));
         Arrow abstractarrowentity = new Arrow(this.level(), this) {
            public void onHitBlock(BlockHitResult r) {
               this.discard();
            }
         };
         abstractarrowentity.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
         abstractarrowentity.setDeltaMovement(d3 * 0.1, d4, d5 * 0.1);
         abstractarrowentity.shoot(d3, d4 + d6 * (double)0.2F, d5, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(abstractarrowentity);
      }

   }

   private void throwPotion(float Yamount) {
      if (!this.level().isClientSide && this.getAttackTarget() != null) {
         Potion potiontype = Potions.HARMING;
         if (this.getAttackTarget().getMobType().equals(MobType.UNDEAD)) {
            potiontype = Potions.HEALING;
         }

         if (!this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && this.tickCount % 100 == 0) {
            potiontype = Potions.STRONG_HARMING;
         }

         if (this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && this.tickCount % 100 == 0) {
            potiontype = Potions.STRONG_HEALING;
         }

         if (!(this.getAttackTarget() instanceof Spider) && !(this.getAttackTarget() instanceof CaveSpider) && !this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && !this.getAttackTarget().hasEffect(MobEffects.POISON) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_POISON;
         }

         if (!this.getAttackTarget().hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_SLOWNESS;
         }

         if (!this.getAttackTarget().hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_WEAKNESS;
         }

         ThrownPotion entityarrow = new ThrownPotion(this.level(), this);
         entityarrow.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potiontype));
         entityarrow.setXRot(entityarrow.getXRot() - 20.0F);
         double d0 = this.getAttackTarget().getX() - this.getX();
         double d1 = this.getAttackTarget().getY() - entityarrow.getY();
         double d2 = this.getAttackTarget().getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         entityarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.WITCH_THROW, 1.0F, 10.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(entityarrow);
      }

   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (p_213333_1_.getEntity() instanceof Player && !this.level().isClientSide) {
         for(int count = 100; count > 0; --count) {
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
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)2400.0F).add(Attributes.MOVEMENT_SPEED, (double)0.3F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ATTACK_DAMAGE, (double)17.0F).add(Attributes.ARMOR, (double)17.0F);
   }

   public boolean causeFallDamage(float p_225503_1_, float p_225503_2_) {
      return false;
   }

   public MobType getCreatureAttribute() {
      return MobType.UNDEFINED;
   }

   static {
      VANISH = SynchedEntityData.defineId(C842371.class, EntityDataSerializers.BOOLEAN);
      ENEMY_ID = SynchedEntityData.defineId(C842371.class, EntityDataSerializers.INT);
      ENEMY_CLOTHE = SynchedEntityData.defineId(C842371.class, EntityDataSerializers.INT);
      ATK_ID = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.INT);
      ATK_TICK = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.INT);
      attackDamage = 17;
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            boolean f = p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
            return f || p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).attackable();
         }
      };
   }

   class C843090 extends Goal {
      private static final double knockbackAmount = 1.2;
      private static final double knockbackAmount2 = (double)3.0F;
      private LivingEntity attackTarget;

      public C843090() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 1;
      }

      public void start() {
         C842371.this.setAttackID(1);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 25;
      }

      public void tick() {
         try {
            C842371.this.getNavigator().stop();
            if (C842371.this.m_696298_() < 18) {
               C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
            }

            if (C842371.this.m_696298_() == 18) {
               double x = this.attackTarget.getX() - C842371.this.getX();
               double y = this.attackTarget.getY() - C842371.this.getY();
               double z = this.attackTarget.getZ() - C842371.this.getZ();
               if (y > 0.3 && y < (double)1.0F) {
                  this.attackTarget.setDeltaMovement(++x * 1.2, ++y * (double)3.0F, ++z * 1.2);
               } else {
                  this.attackTarget.setDeltaMovement(++x * 1.2, (double)1.0F, ++z * 1.2);
               }

               if (this.attackTarget instanceof Player) {
                  if (this.attackTarget.isAlive()) {
                     this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
                     int randomInt = C842371.this.rand.nextInt(ForgeRegistries.POTIONS.getValues().size());
                     MobEffect it = MobEffect.byId(randomInt);
                     this.attackTarget.addEffect(new MobEffectInstance(it, 200, 3));
                  }
               } else {
                  this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
                  int randomInt = C842371.this.rand.nextInt(ForgeRegistries.POTIONS.getValues().size());
                  MobEffect it = MobEffect.byId(randomInt);
                  this.attackTarget.addEffect(new MobEffectInstance(it, 200, 3));
               }

               if (!C842371.this.hurt(this.attackTarget, C840694.causeMobDamage(C842371.this), 17.0F)) {
                  this.attackTarget.setHealth(this.attackTarget.getHealth() - this.attackTarget.getHealth() / 2.0F);
               }

               if (!(this.attackTarget instanceof Player)) {
                  this.attackTarget.addEffect(new MobEffectInstance((MobEffect)C843086.UNKNOWNDAMAGE.get(), 1, 17));
               }

               if (!(this.attackTarget instanceof C844609) && !(this.attackTarget instanceof C840057) && !(this.attackTarget instanceof C845701) && !(this.attackTarget instanceof C846851) && !this.attackTarget.hasEffect(MobEffects.UNLUCK)) {
                  this.attackTarget.setHealth(0.0F);
                  if (this.attackTarget.isAlive() && this.attackTarget instanceof Player) {
                     this.attackTarget.setRemoved(RemovalReason.DISCARDED);
                  }
               }
            }
         } catch (Exception var9) {
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C849887 extends Goal {
      private static final double knockbackAmount = 1.2;
      private static final double knockbackAmount2 = (double)3.0F;
      private LivingEntity attackTarget;
      private C842371 k;

      public C849887() {
      }

      public boolean canUse() {
         this.k = C842371.this;
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 41;
      }

      public void start() {
         C842371.this.setAttackID(41);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 25;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 18) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() == 18) {
            this.k.level().explode(this.k, this.k.getX(), this.k.getY(), this.k.getZ(), 3.0F, true, ExplosionInteraction.MOB);
            this.k.setRemoved(RemovalReason.DISCARDED);
            this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C843781 extends Goal {
      private static final double knockbackAmount = 0.01;
      private static final double knockbackAmount2 = 0.05;
      private LivingEntity attackTarget;

      public C843781() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 11;
      }

      public void start() {
         C842371.this.setAttackID(11);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 150;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 150) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() < 150 && C842371.this.m_696298_() > 17) {
            double x = this.attackTarget.getX() - C842371.this.getX();
            double y = this.attackTarget.getY() - C842371.this.getY();
            double z = this.attackTarget.getZ() - C842371.this.getZ();
            if (y > 0.3) {
               C842371.this.setDeltaMovement(++x * 0.01, ++y * 0.015, ++z * 0.01);
            } else {
               C842371.this.setDeltaMovement(++x * 0.01, ++y * 0.01, ++z * 0.01);
            }

            this.attackTarget.invulnerableTime = 0;
            C842371.this.invulnerableTime = 100;
            C842371.this.setDeltaMovement((double)0.0F, (double)0.0F, (double)0.0F);
            if (C842371.this.getAttackTarget() != null && !C842371.this.hurt(this.attackTarget, C840694.causeMobDamage(C842371.this), 17.0F)) {
               C842371.this.getAttackTarget().setHealth(this.attackTarget.getHealth() - this.attackTarget.getHealth() / 2.0F);
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C847783 extends Goal {
      private LivingEntity attackTarget;

      public C847783() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 2;
      }

      public void start() {
         C842371.this.setAttackID(2);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 25;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 8) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() == 8) {
            double x = this.attackTarget.getX() - C842371.this.getX();
            double y = this.attackTarget.getY() - C842371.this.getY();
            double z = this.attackTarget.getZ() - C842371.this.getZ();
            if (y > 0.3) {
               C842371.this.setDeltaMovement(++x * 0.2, ++y * 0.15, ++z * 0.2);
            } else {
               C842371.this.setDeltaMovement(++x * 0.2, ++y * 0.1, ++z * 0.2);
            }
         }

         if (!C842371.this.onGround() && ForgeEventFactory.getMobGriefingEvent(C842371.this.level(), C842371.this)) {
            int i1 = Mth.floor(C842371.this.getY());
            int l1 = Mth.floor(C842371.this.getX());
            int i2 = Mth.floor(C842371.this.getZ());
            boolean flag = false;
            boolean ItemDrop = true;

            for(int k2 = -1; k2 <= 1; ++k2) {
               for(int l2 = -1; l2 <= 1; ++l2) {
                  for(int j = 0; j <= 3; ++j) {
                     int i3 = l1 + k2;
                     int k = i1 + j;
                     int l = i2 + l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = C842371.this.level().getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     if (!C842371.this.getTags().contains("CastleMob") && !C842371.this.level().isEmptyBlock(blockpos) && block.canEntityDestroy(iblockstate, C842371.this.level(), blockpos, C842371.this) && ForgeEventFactory.onEntityDestroyBlock(C842371.this, blockpos, iblockstate)) {
                        flag = C842371.this.level().destroyBlock(blockpos, ItemDrop) || flag;
                     }
                  }
               }
            }

            if (flag) {
               C842371.this.level().levelEvent((Player)null, 1022, C842371.this.blockPosition(), 0);
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C841125 extends Goal {
      private static final double knockbackAmount = 1.2;
      private static final double knockbackAmount2 = (double)3.0F;
      private LivingEntity attackTarget;

      public C841125() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 31;
      }

      public void start() {
         C842371.this.setAttackID(31);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 125;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 98) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() == 98) {
            C842371.this.castSpell();
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C846575 extends Goal {
      private static final double knockbackAmount = 0.01;
      private static final double knockbackAmount2 = 0.05;
      private LivingEntity attackTarget;

      public C846575() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 33;
      }

      public void start() {
         C842371.this.setAttackID(33);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 150;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 98) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() < 150 && C842371.this.m_696298_() > 98 && C842371.this.m_696298_() % 10 == 0) {
            switch (C842371.this.getRandom().nextInt(2)) {
               case 0 -> C842371.this.spawnBomb();
               case 1 -> C842371.this.castSpell();
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C846983 extends Goal {
      private LivingEntity attackTarget;

      public C846983() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 22;
      }

      public void start() {
         C842371.this.setAttackID(22);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 25;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 8) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() == 8) {
            double x = C842371.this.getX() - this.attackTarget.getX();
            double y = C842371.this.getY() - this.attackTarget.getY();
            double z = C842371.this.getZ() - this.attackTarget.getZ();
            if (x != (double)0.0F && y != (double)0.0F && z != (double)0.0F) {
               if (y > 0.3) {
                  C842371.this.setDeltaMovement(C842371.this.getDeltaMovement().x + (double)2.0F / x, C842371.this.getDeltaMovement().y + (double)2.0F / y, C842371.this.getDeltaMovement().z + (double)2.0F / z);
               } else {
                  C842371.this.setDeltaMovement(C842371.this.getDeltaMovement().x + (double)2.0F / x, (double)1.0F, C842371.this.getDeltaMovement().z + (double)2.0F / z);
               }
            }
         }

         if (!C842371.this.onGround() && ForgeEventFactory.getMobGriefingEvent(C842371.this.level(), C842371.this)) {
            int i1 = Mth.floor(C842371.this.getY());
            int l1 = Mth.floor(C842371.this.getX());
            int i2 = Mth.floor(C842371.this.getZ());
            boolean flag = false;
            boolean ItemDrop = true;

            for(int k2 = -1; k2 <= 1; ++k2) {
               for(int l2 = -1; l2 <= 1; ++l2) {
                  for(int j = 0; j <= 3; ++j) {
                     int i3 = l1 + k2;
                     int k = i1 + j;
                     int l = i2 + l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = C842371.this.level().getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     if (!C842371.this.getTags().contains("CastleMob") && !C842371.this.level().isEmptyBlock(blockpos) && block.canEntityDestroy(iblockstate, C842371.this.level(), blockpos, C842371.this) && ForgeEventFactory.onEntityDestroyBlock(C842371.this, blockpos, iblockstate)) {
                        flag = C842371.this.level().destroyBlock(blockpos, ItemDrop) || flag;
                     }
                  }
               }
            }

            if (flag) {
               C842371.this.level().levelEvent((Player)null, 1022, C842371.this.blockPosition(), 0);
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C846615 extends Goal {
      private static final double knockbackAmount = 1.2;
      private static final double knockbackAmount2 = (double)3.0F;
      private LivingEntity attackTarget;

      public C846615() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 21;
      }

      public void start() {
         C842371.this.setAttackID(21);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 25;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 18) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() == 18) {
            switch (C842371.this.rand.nextInt(2)) {
               case 0 -> C842371.this.throwArrow();
               case 1 -> C842371.this.throwPotion(0.0F);
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C840336 extends Goal {
      private static final double knockbackAmount = 0.01;
      private static final double knockbackAmount2 = 0.05;
      private LivingEntity attackTarget;

      public C840336() {
      }

      public boolean canUse() {
         this.attackTarget = C842371.this.getAttackTarget();
         return this.attackTarget != null && C842371.this.m_695198_() == 23;
      }

      public void start() {
         C842371.this.setAttackID(23);
      }

      public boolean canContinueToUse() {
         return C842371.this.m_696298_() < 150;
      }

      public void tick() {
         C842371.this.getNavigator().stop();
         if (C842371.this.m_696298_() < 18) {
            C842371.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C842371.this.m_696298_() < 150 && C842371.this.m_696298_() > 17) {
            switch (C842371.this.rand.nextInt(2)) {
               case 0 -> C842371.this.throwArrow();
               case 1 -> C842371.this.throwPotion(1.0F);
            }
         }

      }

      public void stop() {
         C842371.this.setAttackID(0);
         this.attackTarget = null;
      }
   }
}


package net.madness.entity.crazy;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.damagesource.C840694;
import net.madness.entity.C843285;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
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
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

public class C849374 extends C843285 {
   private static final EntityDataAccessor ENEMY_ID;
   private static final EntityDataAccessor ENEMY_CLOTHE;
   private static final EntityDataAccessor ATK_ID;
   private static final EntityDataAccessor ATK_TICK;
   public static int attackDamage;
   int addHealth = 40;
   public boolean isSpawned = false;
   private int idleTime2;
   private static final Predicate NOT_UNDEAD;

   public C849374(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.setSize(0.6F, 1.8F);
      this.fireImmune();
      this.xpReward = 50;
      this.setEnemyID(Integer.valueOf(this.rand.nextInt(3) + 1));
   }

   public static boolean checkAnyLightMonsterSpawnRules2(EntityType p_219020_, LevelAccessor p_219021_, MobSpawnType p_219022_, BlockPos p_219023_, RandomSource p_219024_) {
      if (p_219022_ == MobSpawnType.CHUNK_GENERATION) {
         return p_219021_.getBlockState(p_219023_.below()).isSolid();
      } else {
         if (p_219021_ instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)p_219021_;
            if ((serverLevel.dimension() == Level.NETHER || serverLevel.dimension() == Level.END) && serverLevel.getRandom().nextInt(20) != 0) {
               return false;
            }

            if (serverLevel.dimension() == Level.OVERWORLD && serverLevel.getRandom().nextInt(10) != 0 || serverLevel.dayTime() < 23000L) {
               return false;
            }
         }

         return p_219021_.getDifficulty() != Difficulty.PEACEFUL && checkMobSpawnRules(p_219020_, p_219021_, p_219022_, p_219023_, p_219024_);
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(1, new C843090());
      this.goalSelector.addGoal(1, new C849887());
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
      this.entityData.define(ATK_ID, 0);
      this.entityData.define(ATK_TICK, 0);
      this.entityData.define(ENEMY_ID, 0);
      this.entityData.define(ENEMY_CLOTHE, rand.nextInt(3) + 1);
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putInt("a_id", this.m_695198_());
      p_70037_1_.putInt("a_Tick", this.m_696298_());
      p_70037_1_.putInt("e_id", this.getEnemyID());
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setAttackID(p_70037_1_.getInt("a_id"));
      this.setAttackTick(p_70037_1_.getInt("a_Tick"));
      this.setEnemyID(p_70037_1_.getInt("e_id"));
   }

   private void setEnemyID(int c) {
      this.entityData.set(ENEMY_ID, c);
   }

   public int getEnemyID() {
      return (Integer)this.entityData.get(ENEMY_ID);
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

   public void tick() {
      super.tick();
      this.updateAnimation();
   }

   public void setBomb() {
      this.setEnemyID(4);
      this.setSize(0.3F, 0.8F);
   }

   public void aiStep() {
      super.aiStep();
      if (this.isBomb()) {
         this.setSize(0.3F, 0.8F);
         if (this.m_695198_() == 666) {
            if (!this.level.isClientSide) {
               this.setDeltaMovement(Vec3.ZERO);
               this.navigation.stop();
               this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 10, 100, false, false));
               if (this.m_696298_() > 60) {
                  this.setAttackID(0);
               }
            }

            double time = (double)this.tickCount * 0.01;
            double outer = (double)3.0F * Math.min((double)this.m_696298_() * 0.03, (double)1.0F);
            double inner = 1.8 * Math.min((double)this.m_696298_() * 0.03, (double)1.0F);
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

         if (this.m_696298_() == 18 && this.m_695198_() == 41 && this.level().isClientSide) {
            for(int i = 0; i < 2; ++i) {
               this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (this.rand.nextDouble() - (double)0.5F) * (double)this.getDimensions(Pose.STANDING).width, this.getY() + this.rand.nextDouble() * (double)this.getDimensions(Pose.STANDING).height, this.getZ() + (this.rand.nextDouble() - (double)0.5F) * (double)this.getDimensions(Pose.STANDING).width, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }
      }

      if (this.isBomb() && this.isNoAi()) {
         ++this.idleTime2;
         if (this.level().isClientSide) {
            for(int i = 0; i < 2; ++i) {
               this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (this.rand.nextDouble() - (double)0.5F) * (double)this.getDimensions(Pose.STANDING).width, this.getY() + this.rand.nextDouble() * (double)this.getDimensions(Pose.STANDING).height, this.getZ() + (this.rand.nextDouble() - (double)0.5F) * (double)this.getDimensions(Pose.STANDING).width, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }

         if (this.idleTime2 > 10) {
         }
      }

      if (this.m_696298_() > 18 && this.m_695198_() == 11) {
         for(int i2 = 0; i2 < 45; ++i2) {
            Vec3 vec3 = this.getViewVector(1.0F);
            double dx = vec3.x * (double)i2;
            double dy = (double)this.getEyeHeight() + vec3.y * (double)i2;
            double dz = vec3.z * (double)i2;
            int y = Mth.floor(this.getY() + dy);
            int x = Mth.floor(this.getX() + dx);
            int z = Mth.floor(this.getZ() + dz);
            if (this.level().isClientSide) {
               int i1 = Mth.floor((float)y);
               int l1 = Mth.floor((float)x);
               int i23 = Mth.floor((float)z);
               boolean flag = true;

               for(int k2 = -1; k2 <= 1; ++k2) {
                  for(int l2 = -1; l2 <= 1; ++l2) {
                     for(int j = -1; j <= 1; ++j) {
                        int i3 = l1 + k2;
                        int k = i1 + j;
                        int l = i23 + l2;

                        for(int i = 0; i < 1; ++i) {
                           this.level().addParticle(ParticleTypes.SWEEP_ATTACK, (double)i3, (double)k, (double)l, this.rand.nextDouble(), this.rand.nextDouble(), this.rand.nextDouble());
                        }
                     }
                  }
               }
            }
         }
      }

   }

   protected void customServerAiStep() {
      if (!this.getTags().contains("CastleMob") && this.getAttackTarget() == null && this.getRandom().nextInt(10) == 0 && this.level().getServer() != null && this.level().getServer().getPlayerList() != null) {
         List list = this.level().getServer().getPlayerList().getPlayers();
         if (list != null && !list.isEmpty()) {
            int ran = this.rand.nextInt(list.size());
            Entity entity = (Entity)list.get(ran);
            if (entity instanceof Player && !((Player)entity).getAbilities().instabuild) {
               this.setAttackTarget((Player)entity);
               this.setLastHurtByMob((Player)entity);
            }
         }
      }

      if (!this.level().isClientSide && this.getAttackTarget() != null && this.getTags().contains("CastleMob")) {
         if (this.hasLineOfSight(this.getAttackTarget())) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3000000238418579);
         } else {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((double)0.0F);
            this.setAttackID(0);
         }
      }

      if (this.isArcher()) {
         if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)225.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)40.0F) {
            this.setAttackID(21);
         }

         if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)490.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)140.0F) {
            this.setAttackID(23);
         }

         if (this.m_695198_() == 0 && this.getAttackTarget() != null && (this.distanceToSqr(this.getAttackTarget()) < (double)49.0F || Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)5.0F) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0) {
            this.setAttackID(22);
         }
      } else if (this.isMage()) {
         if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)225.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)40.0F) {
            this.setAttackID(31);
         }

         if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)490.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)140.0F) {
            this.setAttackID(33);
         }

         if (this.m_695198_() == 0 && this.getAttackTarget() != null && (this.distanceToSqr(this.getAttackTarget()) < (double)49.0F || Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)5.0F) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0) {
            this.setAttackID(22);
         }
      } else if (this.isBomb()) {
         if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)7.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)3.0F) {
            this.setAttackID(41);
         }

         if ((this.m_695198_() != 0 || this.getAttackTarget() == null || !(this.distanceToSqr(this.getAttackTarget()) < (double)100.0F) || !(Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)25.0F)) && this.m_695198_() == 0 && this.rand.nextInt(80) == 0) {
            this.setAttackID(2);
         }
      } else {
         if (this.m_695198_() == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)16.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)8.0F) {
            this.setAttackID(1);
         }

         if (this.level().getDifficulty() == Difficulty.HARD && this.m_695198_() == 0 && this.rand.nextInt(80) == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)49.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)14.0F) {
            this.setAttackID(11);
         }

         if ((this.m_695198_() != 0 || this.getAttackTarget() == null || !(this.distanceToSqr(this.getAttackTarget()) < (double)100.0F) || !(Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)25.0F)) && this.m_695198_() == 0 && this.rand.nextInt(40) == 0) {
            this.setAttackID(2);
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

   public boolean hurt(DamageSource source, float amount) {
      Entity entity = source.getEntity();
      if (entity instanceof C849374) {
         return false;
      } else if (entity instanceof C842371) {
         return false;
      } else {
         if (entity instanceof LivingEntity) {
            List<LivingEntity> list = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)32.0F, (double)32.0F, (double)32.0F));

            for(int i = 0; i < list.size(); ++i) {
               Entity entity2 = (Entity)list.get(i);
               this.setAttackTarget((LivingEntity)entity);
               this.setRevengeTarget((LivingEntity)entity);
            }
         }

         if (source.getEntity() != null && this.rand.nextInt(3) == 0) {
            float rotationYawHead = this.yHeadRot;
            this.setYRot(rotationYawHead);
            this.yRotO = rotationYawHead;
            switch (this.rand.nextInt(4)) {
               case 0:
                  this.xxa = -1.0F;
                  this.yya = -2.0F;
                  this.zza = 0.99F;
                  break;
               case 1:
                  this.xxa = -0.6F;
                  this.yya = 0.0F;
                  this.zza = 0.25F;
                  break;
               case 2:
                  this.xxa = 0.6F;
                  this.yya = 0.0F;
                  this.zza = 0.25F;
                  break;
               case 3:
                  this.xxa = 1.0F;
                  this.yya = 0.0F;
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
            this.setJumping(true);
            return false;
         } else {
            return super.hurt(source, amount);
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
         this.level().addFreshEntity(new EvokerFangs(this.level(), p_190876_1_, (double)blockpos.getY() + d0, p_190876_3_, p_190876_9_, p_190876_10_, this) {
            public void tick() {
               super.tick();
               if (C842411.m_692351_() && this.level().isClientSide && this.tickCount == 14) {
                  for(LivingEntity livingentity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2, (double)0.0F, 0.2))) {
                     this.dealDamageTo(livingentity);
                  }
               }

            }

            private void dealDamageTo(LivingEntity p_36945_) {
               LivingEntity livingentity = this.getOwner();
               if (p_36945_.isAlive() && !p_36945_.isInvulnerable() && p_36945_ != livingentity) {
                  if (livingentity == null) {
                     p_36945_.hurt(this.damageSources().magic(), 6.0F);
                  } else {
                     if (livingentity.isAlliedTo(p_36945_)) {
                        return;
                     }

                     p_36945_.hurt(C840694.causeMobDamage((C843285)livingentity), Float.MAX_VALUE);
                  }
               }

            }
         });
      }

   }

   private void throwArrow() {
      if (!this.level().isClientSide && this.getAttackTarget() != null) {
         double d3 = this.getAttackTarget().getX() - this.getX();
         double d4 = this.getAttackTarget().getY() - this.getY() - (double)1.0F;
         double d5 = this.getAttackTarget().getZ() - this.getZ();
         double d6 = (double)Mth.sqrt((float)(d3 * d3 + d5 * d5));
         Arrow abstractarrowentity = this.getArrow();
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

         ThrownPotion entityarrow = new ThrownPotion(this.level(), this) {
            public void onHitEntity(EntityHitResult r) {
               C843285.setAngryProjectile(r, this);
               super.onHitEntity(r);
            }
         };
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
      if (!this.level().isClientSide) {
         for(int count = 5; count > 0; --count) {
            switch (this.rand.nextInt(7)) {
               case 0:
                  this.spawnAtLocation(Items.SUGAR, this.rand.nextInt(5));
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
                  this.spawnAtLocation(Items.GOLDEN_APPLE, this.rand.nextInt(9));
            }
         }
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)40.0F).add(Attributes.MOVEMENT_SPEED, (double)0.3F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ATTACK_DAMAGE, (double)17.0F).add(Attributes.ARMOR, (double)17.0F);
   }

   public boolean causeFallDamage(float p_225503_1_, float p_225503_2_) {
      return false;
   }

   public MobType getCreatureAttribute() {
      return MobType.UNDEFINED;
   }

   static {
      ENEMY_ID = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.INT);
      ENEMY_CLOTHE = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.INT);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 1;
      }

      public void start() {
         C849374.this.setAttackID(1);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 25;
      }

      public void tick() {
         try {
            C849374.this.getNavigator().stop();
            if (C849374.this.m_696298_() < 18) {
               C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
            }

            if (C849374.this.m_696298_() == 18) {
               double x = this.attackTarget.getX() - C849374.this.getX();
               double y = this.attackTarget.getY() - C849374.this.getY();
               double z = this.attackTarget.getZ() - C849374.this.getZ();
               if (y > 0.3 && y < (double)1.0F) {
                  this.attackTarget.setDeltaMovement(++x * 1.2, ++y * (double)3.0F, ++z * 1.2);
               } else {
                  this.attackTarget.setDeltaMovement(++x * 1.2, (double)1.0F, ++z * 1.2);
               }

               if (this.attackTarget instanceof Player) {
                  if (this.attackTarget.isAlive()) {
                     this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
                     int randomInt = C849374.this.rand.nextInt(ForgeRegistries.POTIONS.getValues().size());
                     MobEffect it = MobEffect.byId(randomInt);
                     this.attackTarget.addEffect(new MobEffectInstance(it, 200, 3));
                  }
               } else {
                  this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
                  int randomInt = C849374.this.rand.nextInt(ForgeRegistries.POTIONS.getValues().size());
                  MobEffect it = MobEffect.byId(randomInt);
                  this.attackTarget.addEffect(new MobEffectInstance(it, 200, 3));
               }

               if (!this.attackTarget.hurt(C840694.causeMobDamage(C849374.this), 17.0F)) {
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
         C849374.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C849887 extends Goal {
      private static final double knockbackAmount = 1.2;
      private static final double knockbackAmount2 = (double)3.0F;
      private LivingEntity attackTarget;
      private C849374 k;

      public C849887() {
      }

      public boolean canUse() {
         this.k = C849374.this;
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 41;
      }

      public void start() {
         C849374.this.setAttackID(41);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 25;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 18) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() == 18) {
            this.k.level().explode(this.k, this.k.getX(), this.k.getY(), this.k.getZ(), 3.0F, true, ExplosionInteraction.MOB);
            this.k.setRemoved(RemovalReason.DISCARDED);
            this.attackTarget.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 100, 5));
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 11;
      }

      public void start() {
         C849374.this.setAttackID(11);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 150;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 150) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() < 150 && C849374.this.m_696298_() > 17) {
            double x = this.attackTarget.getX() - C849374.this.getX();
            double y = this.attackTarget.getY() - C849374.this.getY();
            double z = this.attackTarget.getZ() - C849374.this.getZ();
            if (y > 0.3) {
               C849374.this.setDeltaMovement(++x * 0.01, ++y * 0.015, ++z * 0.01);
            } else {
               C849374.this.setDeltaMovement(++x * 0.01, ++y * 0.01, ++z * 0.01);
            }

            this.attackTarget.invulnerableTime = 0;
            C849374.this.invulnerableTime = 100;
            C849374.this.setDeltaMovement((double)0.0F, (double)0.0F, (double)0.0F);
            if (C849374.this.getAttackTarget() != null && !this.attackTarget.hurt(C840694.causeMobDamage(C849374.this), 17.0F)) {
               C849374.this.getAttackTarget().setHealth(this.attackTarget.getHealth() - this.attackTarget.getHealth() / 2.0F);
            }
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C847783 extends Goal {
      private LivingEntity attackTarget;

      public C847783() {
      }

      public boolean canUse() {
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 2;
      }

      public void start() {
         C849374.this.setAttackID(2);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 25;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 8) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() == 8) {
            double x = this.attackTarget.getX() - C849374.this.getX();
            double y = this.attackTarget.getY() - C849374.this.getY();
            double z = this.attackTarget.getZ() - C849374.this.getZ();
            if (y > 0.3) {
               C849374.this.setDeltaMovement(++x * 0.2, ++y * 0.15, ++z * 0.2);
            } else {
               C849374.this.setDeltaMovement(++x * 0.2, ++y * 0.1, ++z * 0.2);
            }
         }

         if (!C849374.this.onGround() && ForgeEventFactory.getMobGriefingEvent(C849374.this.level(), C849374.this)) {
            int i1 = Mth.floor(C849374.this.getY());
            int l1 = Mth.floor(C849374.this.getX());
            int i2 = Mth.floor(C849374.this.getZ());
            boolean flag = false;
            boolean ItemDrop = true;

            for(int k2 = -1; k2 <= 1; ++k2) {
               for(int l2 = -1; l2 <= 1; ++l2) {
                  for(int j = 0; j <= 3; ++j) {
                     int i3 = l1 + k2;
                     int k = i1 + j;
                     int l = i2 + l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = C849374.this.level().getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     if (!C849374.this.getTags().contains("CastleMob") && !C849374.this.level().isEmptyBlock(blockpos) && block.canEntityDestroy(iblockstate, C849374.this.level(), blockpos, C849374.this) && ForgeEventFactory.onEntityDestroyBlock(C849374.this, blockpos, iblockstate)) {
                        flag = C849374.this.level().destroyBlock(blockpos, ItemDrop) || flag;
                     }
                  }
               }
            }

            if (flag) {
               C849374.this.level().levelEvent((Player)null, 1022, C849374.this.blockPosition(), 0);
            }
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 31;
      }

      public void start() {
         C849374.this.setAttackID(31);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 125;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 98) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() == 98) {
            C849374.this.castSpell();
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 33;
      }

      public void start() {
         C849374.this.setAttackID(33);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 150;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 98) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() < 150 && C849374.this.m_696298_() > 98 && C849374.this.m_696298_() % 10 == 0) {
            C849374.this.castSpell();
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
         this.attackTarget = null;
      }
   }

   class C846983 extends Goal {
      private LivingEntity attackTarget;

      public C846983() {
      }

      public boolean canUse() {
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 22;
      }

      public void start() {
         C849374.this.setAttackID(22);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 25;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 8) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() == 8) {
            double x = C849374.this.getX() - this.attackTarget.getX();
            double y = C849374.this.getY() - this.attackTarget.getY();
            double z = C849374.this.getZ() - this.attackTarget.getZ();
            if (x != (double)0.0F && y != (double)0.0F && z != (double)0.0F) {
               if (y > 0.3) {
                  C849374.this.setDeltaMovement(C849374.this.getDeltaMovement().x + (double)2.0F / x, C849374.this.getDeltaMovement().y + (double)2.0F / y, C849374.this.getDeltaMovement().z + (double)2.0F / z);
               } else {
                  C849374.this.setDeltaMovement(C849374.this.getDeltaMovement().x + (double)2.0F / x, (double)1.0F, C849374.this.getDeltaMovement().z + (double)2.0F / z);
               }
            }
         }

         if (!C849374.this.onGround() && ForgeEventFactory.getMobGriefingEvent(C849374.this.level(), C849374.this)) {
            int i1 = Mth.floor(C849374.this.getY());
            int l1 = Mth.floor(C849374.this.getX());
            int i2 = Mth.floor(C849374.this.getZ());
            boolean flag = false;
            boolean ItemDrop = true;

            for(int k2 = -1; k2 <= 1; ++k2) {
               for(int l2 = -1; l2 <= 1; ++l2) {
                  for(int j = 0; j <= 3; ++j) {
                     int i3 = l1 + k2;
                     int k = i1 + j;
                     int l = i2 + l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = C849374.this.level().getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     if (!C849374.this.getTags().contains("CastleMob") && !C849374.this.level().isEmptyBlock(blockpos) && block.canEntityDestroy(iblockstate, C849374.this.level(), blockpos, C849374.this) && ForgeEventFactory.onEntityDestroyBlock(C849374.this, blockpos, iblockstate)) {
                        flag = C849374.this.level().destroyBlock(blockpos, ItemDrop) || flag;
                     }
                  }
               }
            }

            if (flag) {
               C849374.this.level().levelEvent((Player)null, 1022, C849374.this.blockPosition(), 0);
            }
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 21;
      }

      public void start() {
         C849374.this.setAttackID(21);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 25;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 18) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() == 18) {
            switch (C849374.this.rand.nextInt(2)) {
               case 0 -> C849374.this.throwArrow();
               case 1 -> C849374.this.throwPotion(0.0F);
            }
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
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
         this.attackTarget = C849374.this.getAttackTarget();
         return this.attackTarget != null && C849374.this.m_695198_() == 23;
      }

      public void start() {
         C849374.this.setAttackID(23);
      }

      public boolean canContinueToUse() {
         return C849374.this.m_696298_() < 150;
      }

      public void tick() {
         C849374.this.getNavigator().stop();
         if (C849374.this.m_696298_() < 18) {
            C849374.this.getLookHelper().setLookAt(this.attackTarget, 30.0F, 30.0F);
         }

         if (C849374.this.m_696298_() < 150 && C849374.this.m_696298_() > 17) {
            switch (C849374.this.rand.nextInt(2)) {
               case 0 -> C849374.this.throwArrow();
               case 1 -> C849374.this.throwPotion(1.0F);
            }
         }

      }

      public void stop() {
         C849374.this.setAttackID(0);
         this.attackTarget = null;
      }
   }
}


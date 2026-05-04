package net.madness.entity.labo;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.entity.C843285;
import net.madness.entity.ai.C847063;
import net.madness.entity.ai.object.C842167;
import net.madness.entity.ai.object.C848610;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

public class C849790 extends C843285 {
   private static final EntityDataAccessor SPAWN_X;
   private static final EntityDataAccessor SPAWN_Z;
   private static final EntityDataAccessor LEFT_ARM;
   private static final EntityDataAccessor LEFT_LEG;
   private static final EntityDataAccessor RIGHT_ARM;
   private static final EntityDataAccessor RIGHT_LEG;
   private static final EntityDataAccessor ALL;
   private static final EntityDataAccessor BODY;
   public static int attackDamage;
   int addHealth = 40;
   private int attackID;
   public int attackTick;
   public boolean isSpawned = false;
   private int idleTime2;
   private static final Predicate NOT_UNDEAD;
   private int deathTick = 0;
   private double deathY = (double)20.0F;

   public C849790(EntityType that, Level levelIn) {
      super(that, levelIn);
      this.setSize(0.6F, 1.8F);
      this.setPersistenceRequired();
      this.xpReward = 50;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(2, new C847063(this, 1.2));
      this.targetSelector.addGoal(0, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 0, false, false, NOT_UNDEAD));
   }

   public C848610 enemytype() {
      return C848610.CRAZY_HUMAN;
   }

   public C842167 getMode() {
      return C842167.PUNCH;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      new Random();
      this.entityData.define(SPAWN_X, 0);
      this.entityData.define(SPAWN_Z, 0);
      this.entityData.define(LEFT_ARM, new BlockPos(0, 0, 0));
      this.entityData.define(LEFT_LEG, new BlockPos(0, 0, 0));
      this.entityData.define(RIGHT_ARM, new BlockPos(0, 0, 0));
      this.entityData.define(RIGHT_LEG, new BlockPos(0, 0, 0));
      this.entityData.define(ALL, new BlockPos(0, 0, 0));
      this.entityData.define(BODY, new BlockPos(0, 0, 0));
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putInt("a_id", this.m_695198_());
      p_70037_1_.putInt("a_Tick", this.m_696298_());
      p_70037_1_.putInt("all_x", (int)this.getAngle(0, 0));
      p_70037_1_.putInt("all_y", (int)this.getAngle(0, 1));
      p_70037_1_.putInt("all_z", (int)this.getAngle(0, 2));
      p_70037_1_.putInt("right_arm_x", (int)this.getAngle(1, 0));
      p_70037_1_.putInt("right_arm_y", (int)this.getAngle(1, 1));
      p_70037_1_.putInt("right_arm_z", (int)this.getAngle(1, 2));
      p_70037_1_.putInt("left_arm_x", (int)this.getAngle(2, 0));
      p_70037_1_.putInt("left_arm_y", (int)this.getAngle(2, 1));
      p_70037_1_.putInt("left_arm_z", (int)this.getAngle(2, 2));
      p_70037_1_.putInt("right_leg_x", (int)this.getAngle(3, 0));
      p_70037_1_.putInt("right_leg_y", (int)this.getAngle(3, 1));
      p_70037_1_.putInt("right_leg_z", (int)this.getAngle(3, 2));
      p_70037_1_.putInt("left_leg_x", (int)this.getAngle(4, 0));
      p_70037_1_.putInt("left_leg_y", (int)this.getAngle(4, 1));
      p_70037_1_.putInt("left_leg_z", (int)this.getAngle(4, 2));
      p_70037_1_.putInt("body_x", (int)this.getAngle(5, 0));
      p_70037_1_.putInt("body_y", (int)this.getAngle(5, 1));
      p_70037_1_.putInt("body_z", (int)this.getAngle(5, 2));
      p_70037_1_.putInt("spawn_x", this.getSpawn(0));
      p_70037_1_.putInt("spawn_z", this.getSpawn(2));
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      if (p_70037_1_.contains("a_id")) {
         this.setAttackID(p_70037_1_.getInt("a_id"));
      }

      if (p_70037_1_.contains("a_Tick")) {
         this.setAttackTick(p_70037_1_.getInt("a_Tick"));
      }

      if (p_70037_1_.contains("all_x") && p_70037_1_.contains("all_y") && p_70037_1_.contains("all_z")) {
         this.setAngle(0, new BlockPos(p_70037_1_.getInt("all_x"), p_70037_1_.getInt("all_y"), p_70037_1_.getInt("all_z")));
      }

      if (p_70037_1_.contains("right_arm_x") && p_70037_1_.contains("right_arm_y") && p_70037_1_.contains("right_arm_z")) {
         this.setAngle(1, new BlockPos(p_70037_1_.getInt("right_arm_x"), p_70037_1_.getInt("right_arm_y"), p_70037_1_.getInt("right_arm_z")));
      }

      if (p_70037_1_.contains("left_arm_x") && p_70037_1_.contains("left_arm_y") && p_70037_1_.contains("left_arm_z")) {
         this.setAngle(2, new BlockPos(p_70037_1_.getInt("left_arm_x"), p_70037_1_.getInt("left_arm_y"), p_70037_1_.getInt("left_arm_z")));
      }

      if (p_70037_1_.contains("right_leg_x") && p_70037_1_.contains("right_leg_y") && p_70037_1_.contains("right_leg_z")) {
         this.setAngle(3, new BlockPos(p_70037_1_.getInt("right_leg_x"), p_70037_1_.getInt("right_leg_y"), p_70037_1_.getInt("right_leg_z")));
      }

      if (p_70037_1_.contains("left_leg_x") && p_70037_1_.contains("left_leg_y") && p_70037_1_.contains("left_leg_z")) {
         this.setAngle(4, new BlockPos(p_70037_1_.getInt("left_leg_x"), p_70037_1_.getInt("left_leg_y"), p_70037_1_.getInt("left_leg_z")));
      }

      if (p_70037_1_.contains("body_x") && p_70037_1_.contains("body_y") && p_70037_1_.contains("body_z")) {
         this.setAngle(5, new BlockPos(p_70037_1_.getInt("body_x"), p_70037_1_.getInt("body_y"), p_70037_1_.getInt("body_z")));
      }

      this.setSpawn(p_70037_1_.getInt("spawn_x"), p_70037_1_.getInt("spawn_z"));
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.VILLAGER_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.VILLAGER_HURT;
   }

   public float getVoicePitch() {
      return this.isAlive() ? 0.6F : super.getVoicePitch();
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.VILLAGER_DEATH;
   }

   public int getSpawn(int xyz) {
      switch (xyz) {
         case 0 -> {
            return (Integer)this.entityData.get(SPAWN_X);
         }
         case 2 -> {
            return (Integer)this.entityData.get(SPAWN_Z);
         }
         default -> {
            return 0;
         }
      }
   }

   protected void setSpawn(int x, int z) {
      this.entityData.set(SPAWN_X, x);
      this.entityData.set(SPAWN_Z, z);
   }

   public float getAngle(int id, int xyz) {
      new BlockPos(0, 0, 0);
      EntityDataAccessor<BlockPos> p = ALL;
      switch (id) {
         case 0 -> p = ALL;
         case 1 -> p = RIGHT_ARM;
         case 2 -> p = LEFT_ARM;
         case 3 -> p = RIGHT_LEG;
         case 4 -> p = LEFT_LEG;
         case 5 -> p = BODY;
      }

      switch (xyz) {
         case 0 -> {
            return (float)this.getBlockPos(p).getX();
         }
         case 1 -> {
            return (float)this.getBlockPos(p).getY();
         }
         case 2 -> {
            return (float)this.getBlockPos(p).getZ();
         }
         default -> {
            return 0.0F;
         }
      }
   }

   protected void setAngle(int id, BlockPos pos) {
      this.setAngle(id, 0, (float)pos.getX());
      this.setAngle(id, 1, (float)pos.getY());
      this.setAngle(id, 2, (float)pos.getZ());
   }

   protected void setAngle(int id, int xyz, float a) {
      BlockPos rot = new BlockPos(0, 0, 0);
      EntityDataAccessor<BlockPos> p = ALL;
      switch (id) {
         case 0 -> p = ALL;
         case 1 -> p = RIGHT_ARM;
         case 2 -> p = LEFT_ARM;
         case 3 -> p = RIGHT_LEG;
         case 4 -> p = LEFT_LEG;
         case 5 -> p = BODY;
      }

      a *= 100.0F;
      switch (xyz) {
         case 0 -> rot = new BlockPos((int)a, this.getBlockPos(p).getY(), this.getBlockPos(p).getZ());
         case 1 -> rot = new BlockPos(this.getBlockPos(p).getX(), (int)a, this.getBlockPos(p).getZ());
         case 2 -> rot = new BlockPos(this.getBlockPos(p).getX(), this.getBlockPos(p).getY(), (int)a);
      }

      this.entityData.set(p, rot);
   }

   private BlockPos getBlockPos(EntityDataAccessor p) {
      return new BlockPos(((BlockPos)this.entityData.get(p)).getX(), ((BlockPos)this.entityData.get(p)).getY(), ((BlockPos)this.entityData.get(p)).getZ());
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

   public void endPhase() {
      ++this.deathTick;
      if (!this.getTags().contains("Death0")) {
         this.deathY = (double)C842411.getSpawnY(this.level, new BlockPos(this.getSpawn(0), 0, this.getSpawn(2)));
         BlockPos p = new BlockPos(this.getSpawn(0), 18, this.getSpawn(2));
         double dx = this.getX() - (double)p.getX();
         double dy = this.getY() - (double)p.getY();
         double dz = this.getZ() - (double)p.getZ();
         double dis = Math.sqrt(dx * dx + dy * dy + dz * dz);
         this.setDeltaMovement(-dx / dis * 0.1, -dy / dis * 0.1 - 0.1, -dz / dis * 0.1);
         if (dis < (double)3.0F || this.deathTick > 400) {
            this.addTag("Death0");
            if (!this.level.isClientSide) {
               for(int x = -3; x < 2; ++x) {
                  for(int z = -3; z < 2; ++z) {
                     this.level.setBlockAndUpdate(new BlockPos(this.getSpawn(0) + x, (int)this.deathY, this.getSpawn(2) + z), Blocks.NETHERITE_BLOCK.defaultBlockState());
                  }
               }

               for(int y = 18; (double)y < this.deathY + (double)1.0F; ++y) {
                  this.level.setBlockAndUpdate(new BlockPos(this.getSpawn(0) - 1, y, this.getSpawn(2)), Blocks.QUARTZ_PILLAR.defaultBlockState());
                  Block b = Blocks.LADDER;
                  BlockState st = b.defaultBlockState();
                  this.level.setBlockAndUpdate(new BlockPos(this.getSpawn(0), y, this.getSpawn(2)), b.rotate(st, Rotation.CLOCKWISE_90));
               }
            }
         }
      }

      if (this.getTags().contains("Death0") && !this.getTags().contains("Death1")) {
         this.deathY = (double)(C842411.getSpawnY(this.level, new BlockPos(this.getSpawn(0), 0, this.getSpawn(2))) + 3);
         BlockPos p = new BlockPos(this.getSpawn(0), (int)this.deathY, this.getSpawn(2));
         double dx = this.getX() - (double)p.getX();
         double dy = this.getY((double)0.5F) - (double)(p.getY() + 5);
         double dz = this.getZ() - (double)p.getZ();
         double dis = Math.sqrt(dx * dx + dy * dy + dz * dz);
         this.setDeltaMovement(-dx / dis * 0.2, -dy / dis * 0.2, -dz / dis * 0.2);

         for(int x = 0; x < (int)dis; ++x) {
            for(int i = 0; i < 5; ++i) {
               double ddx = this.rand.nextGaussian() * 0.1;
               double ddy = this.rand.nextGaussian() * 0.1;
               double ddz = this.rand.nextGaussian() * 0.1;
               this.level.addParticle(ParticleTypes.END_ROD, this.getX() + ddx - dx / dis * (double)x, this.getY((double)0.5F) + ddy - dy / dis * (double)x, this.getZ() + ddz - dz / dis * (double)x, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }

         if (dis < (double)3.0F) {
            this.noPhysics = false;
            this.addTag("Death1");
         } else {
            this.noPhysics = true;
         }
      }

      if (this.getTags().contains("Death1") && !this.getTags().contains("Death2")) {
         List<Player> list = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate((double)5.0F));
         if (list != null && !list.isEmpty()) {
            for(Player p : list) {
               if (p.hasLineOfSight(this)) {
                  this.addTag("Death2");
                  this.deathTick = 100000;
               }
            }
         }
      }

      if (this.getTags().contains("Death2") && !this.getTags().contains("Death3")) {
         if (!this.level.isClientSide && this.deathTick == 100010) {
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("There is only one things that could possibly go wrong..."));
         }

         if (this.deathTick == 100100) {
            for(int i = 0; i < 5; ++i) {
               float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
               float f2 = (this.rand.nextFloat() - 0.5F) * 8.0F;
               float f3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
               this.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + (double)0.5F + (double)f2, this.getZ() + (double)f3, (double)0.0F, (double)0.0F, (double)0.0F);
            }

            if (!this.level.isClientSide) {
               C849495 e = new C849495((EntityType)C843086.CRAZY_BOSS.get(), this.level);
               e.setPos(this.getX(), this.getY() + (double)300.0F, this.getZ());
               e.addTag("J");
               this.level.addFreshEntity(e);
            }

            this.addTag("Death3");
         }
      }

      if (this.getTags().contains("Death3")) {
         this.setOut(RemovalReason.DISCARDED);
      }

   }

   public void tick() {
      super.tick();
      this.updateAnimation();
   }

   public void aiStep() {
      super.aiStep();
   }

   protected void customServerAiStep() {
      if (this.tickCount == 1) {
         this.setSpawn((int)this.getX(), (int)this.getZ());
      }

      if (this.m_696298_() > 0) {
         this.setAttackTick(this.m_696298_() - 1);
      }

      if (this.m_695198_() == 1) {
         if (this.m_696298_() >= 30) {
            int ti = 5;
            int nt = 35;
            this.addRotDegree(3, (double)56.0F, (double)-30.0F, (double)0.0F, 91.79, (double)-32.25F, 58.24, ti, nt - this.m_696298_());
            this.addRotDegree(4, 78.4, (double)0.0F, (double)0.0F, 33.6, (double)0.0F, (double)0.0F, ti, nt - this.m_696298_());
            this.addRotDegree(5, -125.58, (double)0.0F, (double)0.0F, -38.22, (double)0.0F, (double)0.0F, ti, nt - this.m_696298_());
         } else if (this.m_696298_() < 25 && this.m_696298_() >= 20) {
            int ti = 5;
            int nt = 25;
            this.addRotDegree(3, 91.79, (double)-32.25F, 58.24, -42.74, -0.86, 82.88, ti, nt - this.m_696298_());
            this.addRotDegree(4, 33.6, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F, ti, nt - this.m_696298_());
            this.addRotDegree(5, -38.22, (double)0.0F, (double)0.0F, -38.22, 33.61, (double)0.0F, ti, nt - this.m_696298_());
         }
      }

      if (this.attackID == 0 && this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)16.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)8.0F) {
         this.attackID = 1;
      }

      super.customServerAiStep();
   }

   private void updateAnimation() {
      if (this.attackID != 0) {
         this.getViewVector(1.0F);
         ++this.attackTick;
      }

   }

   public int AddHealth() {
      return this.addHealth = (int)this.getMaxHealth() + this.rand.nextInt(5);
   }

   public boolean hurt(DamageSource source, float amount) {
      Entity entity = source.getEntity();
      if (entity instanceof C849790) {
         return false;
      } else {
         if (entity instanceof LivingEntity) {
            List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)32.0F, (double)32.0F, (double)32.0F));

            for(int i = 0; i < list.size(); ++i) {
               Entity entity2 = (Entity)list.get(i);
               this.setAttackTarget((LivingEntity)entity);
               this.setRevengeTarget((LivingEntity)entity);
            }
         }

         return super.hurt(source, amount);
      }
   }

   public int m_695198_() {
      return this.attackID;
   }

   public int m_696298_() {
      return this.attackTick;
   }

   public void setAttackTick(int a) {
      this.attackTick = a;
   }

   private void setAttackID(int attackID) {
      this.attackID = attackID;
      this.attackTick = 0;
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level.isClientSide) {
         for(int count = 15; count > 0; --count) {
            switch (this.rand.nextInt(9)) {
               case 0:
                  this.spawnAtLocation(Items.BOOK, this.rand.nextInt(5));
                  break;
               case 1:
                  this.spawnAtLocation(Items.EMERALD, this.rand.nextInt(3));
                  break;
               case 2:
                  this.spawnAtLocation(Items.PRISMARINE, this.rand.nextInt(6));
                  break;
               case 3:
                  this.spawnAtLocation(Items.BONE, this.rand.nextInt(9));
                  break;
               case 4:
                  this.spawnAtLocation(Items.DIAMOND, this.rand.nextInt(9));
                  break;
               case 5:
                  this.spawnAtLocation(Items.GOLDEN_APPLE, this.rand.nextInt(9));
                  break;
               case 6:
                  this.spawnAtLocation((ItemLike)C843086.upperDiamond.get(), this.rand.nextInt(5));
                  break;
               case 7:
                  this.spawnAtLocation((ItemLike)C843086.resistance.get(), this.rand.nextInt(5));
            }
         }

         this.spawnAtLocation((ItemLike)C843086.OmegaSword.get(), 1);
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)2780.0F).add(Attributes.MOVEMENT_SPEED, (double)0.3F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ARMOR, (double)17.0F).add(Attributes.ATTACK_DAMAGE, (double)17.0F);
   }

   public boolean causeFallDamage(float p_225503_1_, float p_225503_2_) {
      return false;
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   static {
      SPAWN_X = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.INT);
      SPAWN_Z = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.INT);
      LEFT_ARM = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      LEFT_LEG = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      RIGHT_ARM = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      RIGHT_LEG = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      ALL = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      BODY = SynchedEntityData.defineId(C849790.class, EntityDataSerializers.BLOCK_POS);
      attackDamage = 17;
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            return p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).attackable();
         }
      };
   }
}


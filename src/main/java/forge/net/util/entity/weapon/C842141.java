package net.madness.entity.weapon;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class C842141 extends LightningBolt {
   private int life;
   public long seed;
   private int flashes;
   public float red;
   public float green;
   public float blue;
   public float alpha;
   private boolean visualOnly;
   @Nullable
   private ServerPlayer cause;
   private float damage;

   public C842141(EntityType p_i231491_1_, Level worldIn) {
      this(p_i231491_1_, worldIn, (double)0.0F, (double)0.0F, (double)0.0F, false, false);
   }

   public C842141(EntityType that, Level worldIn, double x, double y, double z, boolean hitEntities, boolean spreadFire) {
      this(that, worldIn, x, y, z, hitEntities, spreadFire, (float)(worldIn.random.nextInt(100) + 1) * 0.01F, (float)(worldIn.random.nextInt(100) + 1) * 0.01F, (float)(worldIn.random.nextInt(100) + 1) * 0.01F, 0.5F + (float)(worldIn.random.nextInt(45) + 1));
   }

   public C842141(EntityType that, Level worldIn, double x, double y, double z, boolean hitEntities, boolean spreadFire, float red, float green, float blue, float alpha) {
      super(that, worldIn);
      this.damage = 5.0F;
      this.noCulling = true;
      this.life = 2;
      this.red = red;
      this.green = green;
      this.blue = blue;
      this.alpha = alpha;
      this.setPos(x, y, z);
      this.seed = this.random.nextLong();
      this.flashes = this.random.nextInt(3) + 1;
   }

   public void setVisualOnly(boolean p_233623_1_) {
      this.visualOnly = p_233623_1_;
   }

   public SoundSource getSoundSource() {
      return SoundSource.WEATHER;
   }

   public void setColor(float red, float green, float blue) {
      this.red = red;
      this.blue = blue;
      this.green = green;
   }

   public void setCause(@Nullable ServerPlayer p_204809_1_) {
      this.cause = p_204809_1_;
   }

   public void setDamage(float damage) {
      this.damage = damage;
   }

   public float getDamage() {
      return this.damage;
   }

   public void tick() {
      super.tick();
      if (this.life == 2) {
         Difficulty difficulty = this.level().getDifficulty();
         if (difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD) {
            this.spawnFire(4);
         }

         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0F, 0.8F + this.random.nextFloat());
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() + 0.1F);
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() + 0.2F);
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 10000.0F, 0.8F + this.random.nextFloat() + 0.3F);
         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2.0F, 0.7F);
      }

      --this.life;
      if (this.life < 0) {
         if (this.flashes == 0) {
            this.discard();
         } else if (this.life < -this.random.nextInt(10)) {
            --this.flashes;
            this.life = 1;
            this.seed = this.random.nextLong();
            this.spawnFire(0);
         }
      }

      if (this.life >= 0) {
         if (!(this.level() instanceof ServerLevel)) {
            this.level().setSkyFlashTime(2);
         } else if (!this.visualOnly) {
            double d0 = (double)3.0F;
            List<Entity> list = this.level().getEntities(this, new AABB(this.getX() - (double)3.0F, this.getY() - (double)3.0F, this.getZ() - (double)3.0F, this.getX() + (double)3.0F, this.getY() + (double)6.0F + (double)3.0F, this.getZ() + (double)3.0F), Entity::isAlive);
            if (this.cause != null) {
               CriteriaTriggers.CHANNELED_LIGHTNING.trigger(this.cause, list);
            }
         }
      }

   }

   private void spawnFire(int p_195053_1_) {
      if (!this.visualOnly && !this.level().isClientSide && this.level().getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
         BlockPos blockpos = this.blockPosition();
         BlockState blockstate = FireBlock.getState(this.level(), blockpos);
         if (this.level().getBlockState(blockpos).isAir() && blockstate.canSurvive(this.level(), blockpos)) {
            this.level().setBlockAndUpdate(blockpos, blockstate);
         }

         for(int i = 0; i < p_195053_1_; ++i) {
            BlockPos blockpos1 = blockpos.offset(this.random.nextInt(3) - 1, this.random.nextInt(3) - 1, this.random.nextInt(3) - 1);
            blockstate = FireBlock.getState(this.level(), blockpos);
            if (this.level().getBlockState(blockpos1).isAir() && blockstate.canSurvive(this.level(), blockpos1)) {
               this.level().setBlockAndUpdate(blockpos1, blockstate);
            }
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public boolean shouldRenderAtSqrDistance(double p_70112_1_) {
      double d0 = (double)64.0F * getViewScale();
      return p_70112_1_ < d0 * d0;
   }

   protected void defineSynchedData() {
   }

   protected void readAdditionalSaveData(CompoundTag tag) {
      this.red = tag.getFloat("red");
      this.green = tag.getFloat("green");
      this.blue = tag.getFloat("blue");
      this.alpha = tag.getFloat("alpha");
   }

   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("red", this.red);
      tag.putFloat("green", this.green);
      tag.putFloat("blue", this.blue);
      tag.putFloat("alpha", this.alpha);
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public void isExploded() {
      this.level().explode(this, this.position().x, this.position().y, this.position().z, 3.0F, ExplosionInteraction.NONE);
   }
}


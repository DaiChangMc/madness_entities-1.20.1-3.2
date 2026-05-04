package net.madness.entity.weapon;

import java.util.List;
import net.madness.damagesource.C840694;
import net.madness.entity.C843285;
import net.madness.event.C843086;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class C840193 extends Snowball {
   private int summonticks;
   private double xPower;
   private double yPower;
   private double zPower;
   private static final EntityDataAccessor POS;
   private static final EntityDataAccessor Damage;

   public C840193(EntityType p_i50154_1_, Level p_i50154_2_) {
      super(p_i50154_1_, p_i50154_2_);
      this.entityData.set(POS, this.blockPosition());
   }

   public C840193(Level p_i1780_1_, LivingEntity p_i1780_2_) {
      this((EntityType)C843086.BLOOD_RAIN.get(), p_i1780_1_);
      this.setOwner(p_i1780_2_);
   }

   public C840193(Level p_i1781_1_, double p_i1781_2_, double p_i1781_4_, double p_i1781_6_) {
      this((EntityType)C843086.BLOOD_RAIN.get(), p_i1781_1_);
      this.moveTo(p_i1781_2_, p_i1781_4_, p_i1781_6_, this.getYRot(), this.getXRot());
      this.reapplyPosition();
      this.xPower = p_i1781_2_ * 0.01;
      this.yPower = p_i1781_4_ * 0.01;
      this.zPower = p_i1781_6_ * 0.01;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(POS, new BlockPos(0, 0, 0));
      this.entityData.define(Damage, 0);
   }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte p_70103_1_) {
      if (p_70103_1_ == 3) {
         double d0 = 0.08;

         for(int i = 0; i < 8; ++i) {
         }
      }

   }

   public void setSummonTick(int tick) {
      this.summonticks = tick;
   }

   public int getSummonTick() {
      return this.summonticks;
   }

   public void setDamage(int tick) {
      this.entityData.set(Damage, tick);
   }

   public int getDamage() {
      return (Integer)this.entityData.get(Damage);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         List<Entity> list = this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate((double)2.0F, (double)3.0F, (double)2.0F));
         list.remove(this.getOwner());
         if (list != null && !list.isEmpty()) {
            for(Entity e : list) {
               if (e instanceof LivingEntity) {
                  float skilldamage = Math.max(((LivingEntity)e).getMaxHealth(), ((LivingEntity)e).getHealth()) * 0.1F;
                  DamageSource ds1 = this.level.damageSources().fellOutOfWorld();
                  DamageSource ds = this.level.damageSources().fellOutOfWorld();
                  if (this.getOwner() != null && this.getOwner() instanceof LivingEntity) {
                     ds = this.level.damageSources().mobAttack((LivingEntity)this.getOwner());
                  }

                  if (this.getOwner() != null && this.getOwner() instanceof C843285) {
                     ds = C840694.causeMobDamage((C843285)this.getOwner());
                  }

                  if (e instanceof LivingEntity && !(e instanceof Player)) {
                     C841676.forceHurt(ds, (LivingEntity)e, 2.0F, skilldamage);
                  }

                  if (e.hurt(ds1, skilldamage)) {
                  }
               }
            }
         }
      }

      if (!this.level().isClientSide && this.getOwner() != null && this.tickCount > 240) {
         this.setRemoved(RemovalReason.DISCARDED);
      }

   }

   protected void onHitEntity(EntityHitResult p_213868_1_) {
      super.onHitEntity(p_213868_1_);
      Entity e = p_213868_1_.getEntity();
      if (!this.level.isClientSide && e != null && e instanceof LivingEntity) {
         float skilldamage = Math.max(((LivingEntity)e).getMaxHealth(), ((LivingEntity)e).getHealth()) * 0.1F;
         DamageSource ds = this.level.damageSources().fellOutOfWorld();
         if (this.getOwner() instanceof LivingEntity) {
            ds = this.level.damageSources().mobAttack((LivingEntity)this.getOwner());
         }

         if (this.getOwner() instanceof C843285) {
            ds = C840694.causeMobDamage((C843285)this.getOwner());
         }

         if (e instanceof LivingEntity && !(e instanceof Player)) {
            C841676.forceHurt(ds, (LivingEntity)e, 2.0F, skilldamage);
         }

         if (e.hurt(ds, skilldamage)) {
         }
      }

   }

   protected void onHit(HitResult p_70227_1_) {
      if (this.level().isClientSide) {
         this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.SHOCKWAVE.get(), true, this.getX(), this.getY() + 0.1, this.getZ(), (double)20.0F, (double)0.0F, (double)0.0F);
      } else {
         this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.SHOCKWAVE.get(), true, this.getX(), this.getY() + 0.1, this.getZ(), (double)20.0F, (double)0.0F, (double)0.0F);
         if (this.random.nextBoolean()) {
            for(int x = -5; x < 5; ++x) {
               for(int y = -5; y < 5; ++y) {
                  for(int z = -5; z < 5; ++z) {
                     if (x * x + y * y + z * z <= 25) {
                        BlockPos pos = new BlockPos((int)(this.getX() + (double)x), (int)(this.getY() + (double)y), (int)(this.getZ() + (double)z));
                        if (!this.level.isEmptyBlock(pos)) {
                           this.level.setBlockAndUpdate(pos, Blocks.SOUL_SAND.defaultBlockState());
                        }
                     }
                  }
               }
            }
         } else {
            for(int x = -5; x < 5; ++x) {
               for(int y = -5; y < 5; ++y) {
                  for(int z = -5; z < 5; ++z) {
                     if (x * x + y * y + z * z <= 25) {
                        BlockPos pos = new BlockPos((int)(this.getX() + (double)x), (int)(this.getY() + (double)y), (int)(this.getZ() + (double)z));
                        if (!this.level.isEmptyBlock(pos)) {
                           this.level.setBlockAndUpdate(pos, Blocks.NETHERRACK.defaultBlockState());
                        }
                     }
                  }
               }
            }
         }

         this.level().broadcastEntityEvent(this, (byte)3);
      }

      super.onHit(p_70227_1_);
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public BlockPos getBeamTarget() {
      return (BlockPos)this.entityData.get(POS);
   }

   public void setBeamTarget(double x, double y, double z) {
      this.entityData.set(POS, new BlockPos((int)x, (int)y, (int)z));
   }

   static {
      POS = SynchedEntityData.defineId(C840193.class, EntityDataSerializers.BLOCK_POS);
      Damage = SynchedEntityData.defineId(C840193.class, EntityDataSerializers.INT);
   }
}


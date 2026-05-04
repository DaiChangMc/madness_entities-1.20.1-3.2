package net.madness.entity.weapon;

import java.util.List;
import net.madness.damagesource.C840694;
import net.madness.entity.C843285;
import net.madness.entity.labo.C849495;
import net.madness.event.C843086;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class C840490 extends AbstractHurtingProjectile {
   private int summonticks;
   private static final EntityDataAccessor POS;
   private static final EntityDataAccessor Damage;

   public C840490(EntityType p_i50154_1_, Level p_i50154_2_) {
      super(p_i50154_1_, p_i50154_2_);
      this.entityData.set(POS, this.blockPosition());
   }

   public C840490(Level p_i1780_1_, LivingEntity p_i1780_2_) {
      this((EntityType)C843086.SWORD_SLASH.get(), p_i1780_1_);
      this.setOwner(p_i1780_2_);
   }

   public C840490(Level p_i1781_1_, double p_i1781_2_, double p_i1781_4_, double p_i1781_6_) {
      this((EntityType)C843086.SWORD_SLASH.get(), p_i1781_1_);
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
      if (!this.level().isClientSide && this.getOwner() != null) {
         List<Entity> list = this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate((double)5.0F, (double)5.0F, (double)5.0F));
         list.remove(this.getOwner());
         if (list != null && !list.isEmpty()) {
            for(Entity e : list) {
               if (e instanceof LivingEntity) {
                  float skilldamage = 1200.0F;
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

                  if (e.hurt(ds, skilldamage) && !(e instanceof C849495)) {
                     double dxa = Math.min(Math.max((double)-1.5F, e.getX() - this.getX()), (double)1.5F);
                     double dya = Math.min(Math.abs(e.getY() - this.getY()), (double)0.5F);
                     double dza = Math.min(Math.max((double)-1.5F, e.getZ() - this.getZ()), (double)1.5F);
                     if (dya != (double)0.0F) {
                        e.setDeltaMovement(dxa * (double)4.0F, (dya + (double)0.0F) * (double)3.0F, dza * (double)4.0F);
                     } else {
                        e.setDeltaMovement(dxa * (double)4.0F, (dya + (double)0.5F) * (double)3.0F, dza * (double)4.0F);
                     }
                  }
               }
            }
         }
      }

      if (this.tickCount % 1 == 0) {
         double nu = (double)0.5F;
         double px = this.getDeltaMovement().x * (double)-60000.0F;
         double py = this.getDeltaMovement().y * (double)-60000.0F;
         double pz = this.getDeltaMovement().z * (double)-60000.0F;
         if (px > nu) {
            px = nu;
         }

         if (px < -nu) {
            px = -nu;
         }

         if (py > nu) {
            py = nu;
         }

         if (py < -nu) {
            py = -nu;
         }

         if (pz > nu) {
            pz = nu;
         }

         if (pz < -nu) {
            pz = -nu;
         }

         px = this.getViewVector(1.0F).x * (double)2.0F;
         py = this.getViewVector(1.0F).y * (double)2.0F;
         pz = this.getViewVector(1.0F).z * (double)2.0F;
         this.setBeamTarget(this.getX() + px, this.getY() + py, this.getZ() + pz);
      }

      if (!this.level().isClientSide && this.getOwner() != null && (this.getOwner().distanceTo(this) > 120.0F || this.tickCount > 40)) {
         this.setRemoved(RemovalReason.DISCARDED);
      }

   }

   protected void onHitEntity(EntityHitResult p_213868_1_) {
      super.onHitEntity(p_213868_1_);
   }

   protected void onHit(HitResult p_70227_1_) {
      super.onHit(p_70227_1_);
      if (!this.level().isClientSide) {
         this.level().broadcastEntityEvent(this, (byte)3);
      }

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
      POS = SynchedEntityData.defineId(C840490.class, EntityDataSerializers.BLOCK_POS);
      Damage = SynchedEntityData.defineId(C840490.class, EntityDataSerializers.INT);
   }
}


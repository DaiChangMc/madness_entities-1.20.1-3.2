package net.madness.entity.weapon;

import java.util.ArrayList;
import java.util.List;
import net.madness.entity.C841539;
import net.madness.entity.invaders.C849815;
import net.madness.entitymodel.render.C842542;
import net.madness.event.C843086;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class C847399 extends ThrowableItemProjectile {
   private int summonticks;
   private double xPower = (double)0.0F;
   private double yPower = (double)0.0F;
   private double zPower = (double)0.0F;
   public LivingEntity target;
   private C842542 trail = new C842542(5, 0.75F);
   private static final EntityDataAccessor R;
   private static final EntityDataAccessor G;
   private static final EntityDataAccessor B;
   private static final EntityDataAccessor RF;
   private static final EntityDataAccessor GF;
   private static final EntityDataAccessor BF;
   private static final EntityDataAccessor POS_X;
   private static final EntityDataAccessor POS_Y;
   private static final EntityDataAccessor POS_Z;

   public C847399(EntityType p_i50154_1_, Level p_i50154_2_) {
      super(p_i50154_1_, p_i50154_2_);
      this.entityData.set(POS_X, (float)this.blockPosition().getX());
      this.entityData.set(POS_Y, (float)this.blockPosition().getY());
      this.entityData.set(POS_Z, (float)this.blockPosition().getZ());
   }

   public C842542 getTrailRenderer() {
      return this.trail;
   }

   public C847399(Level p_i1780_1_, LivingEntity p_i1780_2_) {
      super((EntityType)C843086.PROJECTILE_RAINBOW_STAR.get(), p_i1780_2_, p_i1780_1_);
   }

   public C847399(Level p_i1780_1_, LivingEntity livingentity, double dx, double dy, double dz) {
      super((EntityType)C843086.PROJECTILE_RAINBOW_STAR.get(), livingentity, p_i1780_1_);
      double d0 = (double)Mth.sqrt((float)(dx * dx + dy * dy + dz * dz));
      if (d0 != (double)0.0F) {
         this.xPower = dx / d0 * 0.05;
         this.yPower = dy / d0 * 0.05;
         this.zPower = dz / d0 * 0.05;
      }

      this.setNoGravity(true);
      Vec3 vector3d = this.getDeltaMovement();
      float f = Mth.sqrt(this.getHorizontalDistanceSqr(vector3d));
      this.setYRot((float)(Mth.atan2(vector3d.x, vector3d.z) * (double)(180F / (float)Math.PI)));
      this.setXRot((float)(Mth.atan2(vector3d.y, (double)f) * (double)(180F / (float)Math.PI)));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   public C847399(Level p_i1781_1_, double p_i1781_2_, double p_i1781_4_, double p_i1781_6_) {
      super((EntityType)C843086.PROJECTILE_RAINBOW_STAR.get(), p_i1781_2_, p_i1781_4_, p_i1781_6_, p_i1781_1_);
   }

   public float getHorizontalDistanceSqr(Vec3 v) {
      return (float)Math.sqrt(v.x * v.x + v.z * v.z);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(POS_X, 0.0F);
      this.entityData.define(POS_Y, 0.0F);
      this.entityData.define(POS_Z, 0.0F);
      this.entityData.define(R, 255);
      this.entityData.define(G, 255);
      this.entityData.define(B, 0);
      this.entityData.define(RF, 1.0F);
      this.entityData.define(GF, 1.0F);
      this.entityData.define(BF, 0.0F);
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

   public void tick() {
      super.tick();
      Vec3 vector3d = this.getDeltaMovement();
      this.setDeltaMovement(vector3d.add(this.xPower, this.yPower, this.zPower));
      this.setPos(this.getX() + vector3d.x, this.getY() + vector3d.y, this.getZ() + vector3d.z);
      int mm = this.isSilent() ? 1 : 3;
      mm += this.isInvulnerable() ? 1 : 0;
      if (this.tickCount > 5 && this.target != null && this.random.nextInt(mm) == 0) {
         double d1 = this.target.getX() - this.getX();
         double d2 = this.target.getY() - this.getY();
         double d3 = this.target.getZ() - this.getZ();
         double d0 = (double)Mth.sqrt((float)(d1 * d1 + d2 * d2 + d3 * d3));
         if (d0 != (double)0.0F) {
            this.xPower = d1 / d0 * 0.05;
            this.yPower = d2 / d0 * 0.05;
            this.zPower = d3 / d0 * 0.05;
         }
      }

      List<LivingEntity> list = new ArrayList(this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)1.0F)));
      list.remove(this.getOwner());
      if (list != null && !list.isEmpty()) {
         for(LivingEntity e : list) {
            if (!(e instanceof C841539) && !(e instanceof C849815)) {
               e.hurt(this.level.damageSources().mobAttack((LivingEntity)this.getOwner()), 15.0F);
            }
         }
      }

      if (!this.level().isClientSide) {
         if (this.getOwner() != null) {
            Entity livingentity = this.getOwner();
            if (this.getOwner().distanceTo(this) > 220.0F || this.tickCount > 250) {
               this.discard();
            }
         } else {
            this.discard();
         }
      }

   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setRGB(p_70037_1_.getInt("R"), p_70037_1_.getInt("G"), p_70037_1_.getInt("B"));
      this.setBeamTarget((double)p_70037_1_.getFloat("TargetX"), (double)p_70037_1_.getFloat("TargetY"), (double)p_70037_1_.getFloat("TargetZ"));
      this.setRGBF(p_70037_1_.getFloat("RF"), p_70037_1_.getFloat("GF"), p_70037_1_.getFloat("BF"));
   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      p_213281_1_.putFloat("TargetX", this.getBeamTargetX());
      p_213281_1_.putFloat("TargetY", this.getBeamTargetY());
      p_213281_1_.putFloat("TargetZ", this.getBeamTargetZ());
      p_213281_1_.putInt("R", this.getR());
      p_213281_1_.putInt("G", this.getG());
      p_213281_1_.putInt("B", this.getB());
      p_213281_1_.putFloat("RF", this.getRF());
      p_213281_1_.putFloat("GF", this.getGF());
      p_213281_1_.putFloat("BF", this.getBF());
   }

   protected void onHit(HitResult p_70227_1_) {
      super.onHit(p_70227_1_);
      if (!this.level().isClientSide) {
      }

   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public float getRF() {
      return (Float)this.entityData.get(RF);
   }

   public float getGF() {
      return (Float)this.entityData.get(GF);
   }

   public float getBF() {
      return (Float)this.entityData.get(BF);
   }

   public void setRGBF(float r, float g, float b) {
      this.entityData.set(RF, r);
      this.entityData.set(GF, g);
      this.entityData.set(BF, b);
   }

   public int getR() {
      return (Integer)this.entityData.get(R);
   }

   public int getG() {
      return (Integer)this.entityData.get(G);
   }

   public int getB() {
      return (Integer)this.entityData.get(B);
   }

   public void setRGB(int r, int g, int b) {
      this.entityData.set(R, r);
      this.entityData.set(G, g);
      this.entityData.set(B, b);
   }

   public float getBeamTargetX() {
      return (Float)this.entityData.get(POS_X);
   }

   public float getBeamTargetY() {
      return (Float)this.entityData.get(POS_Y);
   }

   public float getBeamTargetZ() {
      return (Float)this.entityData.get(POS_Z);
   }

   public void setBeamTarget(double x, double y, double z) {
      this.entityData.set(POS_X, (float)x);
      this.entityData.set(POS_Y, (float)y);
      this.entityData.set(POS_Z, (float)z);
   }

   protected Item getDefaultItem() {
      return null;
   }

   static {
      R = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.INT);
      G = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.INT);
      B = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.INT);
      RF = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
      GF = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
      BF = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
      POS_X = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
      POS_Y = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
      POS_Z = SynchedEntityData.defineId(C847399.class, EntityDataSerializers.FLOAT);
   }
}


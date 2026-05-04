package net.madness.entity.weapon;

import java.util.ArrayList;
import java.util.List;
import net.madness.entity.C841539;
import net.madness.entity.invaders.C849815;
import net.madness.event.C843086;
import net.minecraft.crazyentity.C847421.C841676;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;

public class C840953 extends ThrowableItemProjectile {
   private int summonticks;
   private double xPower = (double)0.0F;
   private double yPower = (double)0.0F;
   private double zPower = (double)0.0F;
   public LivingEntity target;
   private static final EntityDataAccessor Tick;
   private static final EntityDataAccessor R;
   private static final EntityDataAccessor G;
   private static final EntityDataAccessor B;
   private static final EntityDataAccessor RF;
   private static final EntityDataAccessor GF;
   private static final EntityDataAccessor BF;
   private static final EntityDataAccessor POS_X;
   private static final EntityDataAccessor POS_Y;
   private static final EntityDataAccessor POS_Z;
   private static final EntityDataAccessor TargetX;
   private static final EntityDataAccessor TargetY;
   private static final EntityDataAccessor TargetZ;
   private static final EntityDataAccessor OriginX;
   private static final EntityDataAccessor OriginY;
   private static final EntityDataAccessor OriginZ;

   public C840953(EntityType p_i50154_1_, Level p_i50154_2_) {
      super(p_i50154_1_, p_i50154_2_);
      this.entityData.set(POS_X, (float)this.blockPosition().getX());
      this.entityData.set(POS_Y, (float)this.blockPosition().getY());
      this.entityData.set(POS_Z, (float)this.blockPosition().getZ());
   }

   public C840953(Level p_i1780_1_, LivingEntity p_i1780_2_) {
      super((EntityType)C843086.PROJECTILE_LANCE.get(), p_i1780_2_, p_i1780_1_);
   }

   public C840953(Level p_i1780_1_, LivingEntity livingentity, double dx, double dy, double dz) {
      super((EntityType)C843086.PROJECTILE_LANCE.get(), livingentity, p_i1780_1_);
      this.setRot(livingentity.getYRot(), livingentity.getXRot());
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

   public float getHorizontalDistanceSqr(Vec3 v) {
      return (float)Math.sqrt(v.x * v.x + v.z * v.z);
   }

   public C840953(Level p_i1781_1_, double p_i1781_2_, double p_i1781_4_, double p_i1781_6_) {
      super((EntityType)C843086.PROJECTILE_LANCE.get(), p_i1781_2_, p_i1781_4_, p_i1781_6_, p_i1781_1_);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(Tick, 0);
      this.entityData.define(R, 255);
      this.entityData.define(G, 255);
      this.entityData.define(B, 0);
      this.entityData.define(RF, 1.0F);
      this.entityData.define(GF, 1.0F);
      this.entityData.define(BF, 0.0F);
      this.entityData.define(POS_X, 0.0F);
      this.entityData.define(POS_Y, 0.0F);
      this.entityData.define(POS_Z, 0.0F);
      this.entityData.define(TargetX, 0.0F);
      this.entityData.define(TargetY, 0.0F);
      this.entityData.define(TargetZ, 0.0F);
      this.entityData.define(OriginX, 0.0F);
      this.entityData.define(OriginY, 0.0F);
      this.entityData.define(OriginZ, 0.0F);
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
      this.setTick(this.getTick() + 1);
      if (this.getTick() > 20) {
         Vec3 vector3d = this.getDeltaMovement();
         double iS = this.isSilent() ? (double)2.0F : (double)1.0F;
         iS *= this.isSprinting() ? (double)2.0F : (double)1.0F;
         this.setDeltaMovement(vector3d.add(this.xPower * iS, this.yPower * iS, this.zPower * iS));
         this.setPos(this.getX() + vector3d.x, this.getY() + vector3d.y, this.getZ() + vector3d.z);
      }

      List<LivingEntity> list = new ArrayList(this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate((double)1.0F)));
      list.remove(this.getOwner());
      if (list != null && !list.isEmpty()) {
         for(LivingEntity e : list) {
            if (!(e instanceof C841539) && !(e instanceof C849815)) {
               if (C841676.isMCreator(e)) {
                  C841676.forceHurt(this.level.damageSources().mobAttack((LivingEntity)this.getOwner()), e, 30.0F, 0, 15.0F);
               } else {
                  e.hurt(this.level.damageSources().mobAttack((LivingEntity)this.getOwner()), 15.0F);
               }
            }
         }
      }

      if (!this.level().isClientSide) {
         if ((this.getOwner() == null || !this.getOwner().isAlive()) && !this.getTags().contains("NG")) {
            this.discard();
         } else {
            Entity livingentity = this.getOwner();
            if (this.getOwner() != null && this.getOwner().distanceTo(this) < 10.0F && this.getTags().contains("DeathNearVoid") || this.getOwner() != null && this.getOwner().distanceTo(this) > 120.0F || this.tickCount > 150 || this.getTags().contains("DoG") && this.tickCount > 60) {
               this.discard();
            }
         }
      }

   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setBeamTarget((double)p_70037_1_.getFloat("BTargetX"), (double)p_70037_1_.getFloat("BTargetY"), (double)p_70037_1_.getFloat("BTargetZ"));
      this.setRGB(p_70037_1_.getInt("R"), p_70037_1_.getInt("G"), p_70037_1_.getInt("B"));
      this.setRGBF(p_70037_1_.getFloat("RF"), p_70037_1_.getFloat("GF"), p_70037_1_.getFloat("BF"));
      this.setTargetX(p_70037_1_.getFloat("TargetX"));
      this.setTargetY(p_70037_1_.getFloat("TargetY"));
      this.setTargetZ(p_70037_1_.getFloat("TargetZ"));
      this.setOriginX(p_70037_1_.getFloat("OriginX"));
      this.setOriginY(p_70037_1_.getFloat("OriginY"));
      this.setOriginZ(p_70037_1_.getFloat("OriginZ"));
      this.setTick(p_70037_1_.getInt("Tick"));
   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      p_213281_1_.putInt("Tick", this.getTick());
      p_213281_1_.putFloat("BTargetX", this.getBeamTargetX());
      p_213281_1_.putFloat("BTargetY", this.getBeamTargetY());
      p_213281_1_.putFloat("BTargetZ", this.getBeamTargetZ());
      p_213281_1_.putFloat("TargetX", this.getTargetX());
      p_213281_1_.putFloat("TargetY", this.getTargetY());
      p_213281_1_.putFloat("TargetZ", this.getTargetZ());
      p_213281_1_.putFloat("OriginX", this.getOriginX());
      p_213281_1_.putFloat("OriginY", this.getOriginY());
      p_213281_1_.putFloat("OriginZ", this.getOriginZ());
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

   public void setTick(int t) {
      this.entityData.set(Tick, t);
   }

   public int getTick() {
      return (Integer)this.entityData.get(Tick);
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

   public float getTargetX() {
      return (Float)this.entityData.get(TargetX);
   }

   public float getTargetY() {
      return (Float)this.entityData.get(TargetY);
   }

   public float getTargetZ() {
      return (Float)this.entityData.get(TargetZ);
   }

   public void setTargetX(float a) {
      this.entityData.set(TargetX, a);
   }

   public void setTargetY(float a) {
      this.entityData.set(TargetY, a);
   }

   public void setTargetZ(float a) {
      this.entityData.set(TargetZ, a);
   }

   public float getOriginX() {
      return (Float)this.entityData.get(OriginX);
   }

   public float getOriginY() {
      return (Float)this.entityData.get(OriginY);
   }

   public float getOriginZ() {
      return (Float)this.entityData.get(OriginZ);
   }

   public void setOriginX(float a) {
      this.entityData.set(OriginX, a);
   }

   public void setOriginY(float a) {
      this.entityData.set(OriginY, a);
   }

   public void setOriginZ(float a) {
      this.entityData.set(OriginZ, a);
   }

   protected Item getDefaultItem() {
      return Items.DIAMOND;
   }

   static {
      Tick = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.INT);
      R = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.INT);
      G = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.INT);
      B = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.INT);
      RF = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      GF = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      BF = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      POS_X = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      POS_Y = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      POS_Z = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      TargetX = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      TargetY = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      TargetZ = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      OriginX = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      OriginY = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
      OriginZ = SynchedEntityData.defineId(C840953.class, EntityDataSerializers.FLOAT);
   }
}


package net.madness.entity.weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.madness.damagesource.C840694;
import net.madness.entity.C841539;
import net.madness.entity.C843285;
import net.madness.entity.crazy.C842116;
import net.madness.entity.invaders.C849815;
import net.madness.entitymodel.render.C842542;
import net.madness.event.C843086;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.crazyentity.C846623;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkHooks;

public class C846992 extends ThrowableItemProjectile {
   private int summonticks;
   private double xPower = (double)0.0F;
   private double yPower = (double)0.0F;
   private double zPower = (double)0.0F;
   public LivingEntity target;
   private C842542 trail = new C842542(15, 12.75F);
   private C842542 trail2 = new C842542(5, 12.75F);
   private static final EntityDataAccessor R;
   private static final EntityDataAccessor G;
   private static final EntityDataAccessor B;
   private static final EntityDataAccessor RF;
   private static final EntityDataAccessor GF;
   private static final EntityDataAccessor BF;
   private static final EntityDataAccessor POS_X;
   private static final EntityDataAccessor POS_Y;
   private static final EntityDataAccessor POS_Z;

   public C846992(EntityType p_i50154_1_, Level p_i50154_2_) {
      super(p_i50154_1_, p_i50154_2_);
      this.entityData.set(POS_X, (float)this.blockPosition().getX());
      this.entityData.set(POS_Y, (float)this.blockPosition().getY());
      this.entityData.set(POS_Z, (float)this.blockPosition().getZ());
      this.trail = new C842542(125, 12.75F);
      Random rand = new Random();
      double dx = rand.nextGaussian() * 0.02;
      double dy = rand.nextGaussian() * (double)0.0F;
      double dz = rand.nextGaussian() * 0.02;
      this.xPower = dx;
      this.yPower = dy;
      this.zPower = dz;
   }

   public C842542 getTrailRenderer() {
      return this.isSilent() ? this.trail2 : this.trail;
   }

   public C846992(Level p_i1780_1_, LivingEntity p_i1780_2_) {
      super((EntityType)C843086.METEOR.get(), p_i1780_2_, p_i1780_1_);
   }

   public C846992(Level p_i1780_1_, LivingEntity livingentity, double dx, double dy, double dz) {
      super((EntityType)C843086.METEOR.get(), livingentity, p_i1780_1_);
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

   public C846992(Level p_i1781_1_, double p_i1781_2_, double p_i1781_4_, double p_i1781_6_) {
      super((EntityType)C843086.METEOR.get(), p_i1781_2_, p_i1781_4_, p_i1781_6_, p_i1781_1_);
      Random rand = new Random();
      double dx = rand.nextGaussian() * 0.003;
      double dy = rand.nextGaussian() * -0.003 + 0.002;
      double dz = rand.nextGaussian() * 0.003;
      this.xPower = p_i1781_2_;
      this.yPower = p_i1781_4_;
      this.zPower = p_i1781_6_;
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
      if (this.tickCount > 5 && this.target != null && !this.level().isClientSide) {
         List<Entity> list = this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate((double)5.0F, (double)5.0F, (double)5.0F));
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

      if (this.tickCount > 5 && this.target != null && this.tickCount % 10 == 1) {
         Vec3 motion = this.getDeltaMovement();
         double d1 = this.target.getX() - this.getX();
         double d2 = this.target.getY() - this.getY();
         double d3 = this.target.getZ() - this.getZ();
         double d0 = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
         if (d0 != (double)0.0F) {
            Vec3 desiredDir = new Vec3(d1 / d0, d2 / d0, d3 / d0);
            Vec3 currentDir = motion.length() > (double)0.0F ? motion.normalize() : desiredDir;
            double turnStrength = (double)0.5F;
            Vec3 newDir = currentDir.lerp(desiredDir, turnStrength).normalize();
            double speed = motion.length() + 0.02;
            motion = newDir.scale(speed);
         }

         if (motion.length() < 0.3) {
            this.target = null;
            if (d0 != (double)0.0F) {
               this.xPower = d1 / d0 * 0.05;
               this.yPower = d2 / d0 * 0.05;
               this.zPower = d3 / d0 * 0.05;
            }
         }

         this.setDeltaMovement(motion);
         this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
      } else if (this.tickCount > 5 && this.target != null) {
         Vec3 vector3d = this.getDeltaMovement();
         this.setDeltaMovement(vector3d.add(this.xPower, this.yPower, this.zPower));
         this.setPos(this.getX() + vector3d.x, this.getY() + vector3d.y, this.getZ() + vector3d.z);
      } else {
         Vec3 vector3d = this.getDeltaMovement();
         this.setDeltaMovement(vector3d.add(this.xPower, this.yPower, this.zPower));
         this.setPos(this.getX() + vector3d.x, this.getY() + vector3d.y, this.getZ() + vector3d.z);
         this.yPower -= 1.0E-4;
      }

      boolean fr = false;
      if (!this.level.isEmptyBlock(this.blockPosition) || !this.level.isEmptyBlock(this.blockPosition.offset(0, -1, 0)) || !this.level.isEmptyBlock(this.blockPosition.offset(0, -2, 0))) {
         fr = true;
      }

      if (fr && !this.level().isClientSide) {
         double dx = this.getX() + this.getViewVector(1.0F).x * (double)10.0F;
         double dy = this.getY() + (double)0.5F;
         double dz = this.getZ() + this.getViewVector(1.0F).z * (double)10.0F;
         Random rand = new Random();

         for(ServerPlayer player : ((ServerLevel)this.level).players()) {
            C842116.SimpleNetworkWrapper.sendTo(new C846623(dx, dy, dz, (double)80.0F, (double)0.0F, (double)0.0F, 0), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);

            for(int i = 0; i < 20; ++i) {
               double var23 = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)15.0F;
               double e = this.getY() + rand.nextDouble() * (double)10.0F;
               double var33 = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)15.0F;
               C842116.SimpleNetworkWrapper.sendTo(new C846623(var23, e, var33, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F, 1), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
               dx = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)11.0F;
               dy = this.getY() + rand.nextDouble() * (double)10.0F;
               dz = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)11.0F;
               C842116.SimpleNetworkWrapper.sendTo(new C846623(dx, dy, dz, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F, 2), player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
            }
         }

         for(int x = -10; x < 10; ++x) {
            for(int y = -10; y < 10; ++y) {
               for(int z = -10; z < 10; ++z) {
                  if (x * x + y * y + z * z <= 100) {
                     BlockPos pos = new BlockPos((int)(this.getX() + (double)x), (int)(this.getY() + (double)y), (int)(this.getZ() + (double)z));
                     if (!this.level.isEmptyBlock(pos)) {
                        this.level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
                     }
                  }
               }
            }
         }

         this.discard();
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
         } else if (this.tickCount > 500) {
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
         this.discard();
      } else {
         double dx = this.getX() + this.getViewVector(1.0F).x * (double)10.0F;
         double dy = this.getY() + (double)0.5F;
         double dz = this.getZ() + this.getViewVector(1.0F).z * (double)10.0F;

         for(int i = 0; i < 2; ++i) {
            this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.SHOCKWAVE.get(), true, dx, dy + 0.1 * (double)i, dz, (double)60.0F - (double)(i * 15), (double)0.0F, (double)0.0F);
         }

         Random rand = new Random();

         for(int i = 0; i < 50; ++i) {
            dx = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)15.0F;
            dy = this.getY() + rand.nextDouble() * (double)10.0F;
            dz = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)15.0F;
            this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.LAND.get(), true, dx, dy, dz, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F);
            dx = this.getX() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).x * (double)11.0F;
            dy = this.getY() + rand.nextDouble() * (double)10.0F;
            dz = this.getZ() + rand.nextGaussian() * (double)5.0F + this.getViewVector(1.0F).z * (double)11.0F;
            this.level().addAlwaysVisibleParticle((ParticleOptions)C843086.LAND_DIRT.get(), true, dx, dy, dz, (double)0.0F + rand.nextGaussian() * (double)0.5F, (double)0.0F, (double)0.0F + rand.nextGaussian() * (double)0.5F);
         }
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
      R = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.INT);
      G = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.INT);
      B = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.INT);
      RF = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
      GF = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
      BF = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
      POS_X = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
      POS_Y = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
      POS_Z = SynchedEntityData.defineId(C846992.class, EntityDataSerializers.FLOAT);
   }
}


package net.madness.entity.others;

import java.util.UUID;
import net.madness.C842087;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class C846812 extends Monster {
   public static boolean goneToWorld = false;
   private final Minecraft mc = Minecraft.getInstance();
   private double hp;
   private int hpTime;
   private static final EntityDataAccessor HP;

   public C846812(EntityType type, Level world) {
      super(type, world);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   public Packet getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected void registerGoals() {
      super.registerGoals();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(HP, 20.0F);
   }

   protected void setHealthEx(float hp) {
      this.entityData.set(HP, Math.min(hp, this.getMaxHealth()));
   }

   protected float getHealthEx() {
      return (Float)this.entityData.get(HP);
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putFloat("power", this.getHealthEx());
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.setHealthEx(p_70037_1_.getFloat("power"));
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean canUpdate() {
      return true;
   }

   public void onClientRemoval() {
   }

   public @NotNull UUID getUUID() {
      return UUID.randomUUID();
   }

   public @NotNull String getStringUUID() {
      UUID uuid = UUID.randomUUID();
      return uuid.toString();
   }

   public void setUUID(@NotNull UUID p_20085_) {
      super.setUUID(UUID.randomUUID());
   }

   public @NotNull Component getName() {
      return C842087.INSTANCE.color144_(Component.literal(this.hp <= (double)0.0F && this.hpTime > 1 ? "SUPREME DUMMY" : "" + this.hp));
   }

   public boolean removeTag(@NotNull String p_20138_) {
      return false;
   }

   public boolean isDeadOrDying() {
      return false;
   }

   public boolean isInvisible() {
      return false;
   }

   public void setInvulnerable(boolean p_20332_) {
      super.setInvulnerable(p_20332_);
   }

   public boolean isCustomNameVisible() {
      return true;
   }

   public boolean isInvulnerable() {
      return super.isInvulnerable();
   }

   public boolean isInvulnerableTo(@NotNull DamageSource p_20122_) {
      return super.isInvulnerableTo(p_20122_);
   }

   public boolean isInvisibleTo(@NotNull Player p_20178_) {
      return super.isInvisibleTo(p_20178_);
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.1);
      builder = builder.add(Attributes.ARMOR, (double)0.0F);
      builder = builder.add(Attributes.MAX_HEALTH, (double)20.0F);
      builder = builder.add(Attributes.ATTACK_DAMAGE, (double)0.0F);
      builder = builder.add(Attributes.FOLLOW_RANGE, (double)16.0F);
      return builder;
   }

   public void kill() {
   }

   public void setHealth(float p_21154_) {
      this.setHealthEx(p_21154_);
   }

   public void unsetRemoved() {
      super.unsetRemoved();
   }

   public void removeVehicle() {
   }

   public boolean isAlive() {
      return true;
   }

   protected void markHurt() {
   }

   public void move(@NotNull MoverType p_19973_, @NotNull Vec3 p_19974_) {
   }

   public void moveTo(@NotNull Vec3 p_20220_) {
   }

   public void moveTo(double p_20105_, double p_20106_, double p_20107_) {
   }

   public void moveTo(@NotNull BlockPos p_20036_, float p_20037_, float p_20038_) {
   }

   public void moveTo(double p_20108_, double p_20109_, double p_20110_, float p_20111_, float p_20112_) {
   }

   public void absMoveTo(double p_20249_, double p_20250_, double p_20251_) {
   }

   public void absMoveTo(double p_19891_, double p_19892_, double p_19893_, float p_19894_, float p_19895_) {
   }

   public void setPos(double p_20210_, double p_20211_, double p_20212_) {
      super.setPos((double)0.0F, (double)-60.0F, (double)0.0F);
   }

   public boolean displayFireAnimation() {
      return false;
   }

   public boolean fireImmune() {
      return true;
   }

   public boolean isOnFire() {
      return false;
   }

   public void remove(@NotNull Entity.@NotNull RemovalReason p_276115_) {
   }

   protected void onBelowWorld() {
   }

   public void tick() {
      super.tick();
      if (this.hp <= (double)0.0F && this.hpTime <= 0) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue((double)20.0F);
         this.hp = (double)(this.getMaxHealth() - this.getHealth());
         this.hpTime = 1;
      }

      if (this.hpTime > 0) {
         if (this.hpTime > 20) {
            this.hpTime = 0;
            this.hp = (double)0.0F;
         } else {
            if (this.hpTime == 2) {
               this.hp = (double)(this.getMaxHealth() - this.getHealth());
               this.setHealth(this.getMaxHealth());
            }

            ++this.hpTime;
         }
      }

   }

   @Nullable
   public Entity.@Nullable RemovalReason getRemovalReason() {
      return null;
   }

   public boolean addTag(@NotNull String p_20050_) {
      return false;
   }

   public float getHealth() {
      return this.getHealthEx();
   }

   public boolean hasCustomName() {
      return true;
   }

   public void setRemoved(@NotNull Entity.@NotNull RemovalReason p_146876_) {
   }

   protected void removePassenger(@NotNull Entity p_20352_) {
   }

   public void onRemovedFromWorld() {
   }

   protected void tickDeath() {
   }

   public boolean hurt(@NotNull DamageSource p_21016_, float p_21017_) {
      this.setHealthEx(this.getHealthEx() - p_21017_);
      return super.hurt(p_21016_, p_21017_ * 0.1F);
   }

   static {
      HP = SynchedEntityData.defineId(C846812.class, EntityDataSerializers.FLOAT);
   }
}


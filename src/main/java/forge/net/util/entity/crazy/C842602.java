package net.madness.entity.crazy;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class C842602 extends C840341 {
   public C842602(EntityType p_i50194_1_, Level p_i50194_2_) {
      super(p_i50194_1_, p_i50194_2_);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_AMBIENT;
   }

   protected SoundEvent getHurtSound(DamageSource p_184601_1_) {
      return SoundEvents.SKELETON_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.SKELETON_STEP;
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level().isClientSide) {
         for(int count = 5; count > 0; --count) {
            switch (this.rand.nextInt(7)) {
               case 2:
                  this.spawnAtLocation(Items.BONE_MEAL, this.rand.nextInt(5));
                  break;
               case 3:
                  this.spawnAtLocation(Items.BOW, this.rand.nextInt(5));
                  break;
               case 4:
               default:
                  this.spawnAtLocation(Items.BONE, this.rand.nextInt(5));
                  break;
               case 5:
                  this.spawnAtLocation(Items.ARROW, this.rand.nextInt(5));
            }
         }
      }

   }
}


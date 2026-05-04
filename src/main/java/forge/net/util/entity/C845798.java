package net.madness.entity;

import java.util.Random;
import net.madness.event.event_entity.C842411;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class C845798 extends Mob {
   private int Id;
   public Random rand = new Random();

   protected void registerGoals() {
      super.registerGoals();
   }

   public C845798(EntityType p_i50190_1_, Level p_i50190_2_) {
      super(p_i50190_1_, p_i50190_2_);
   }

   public void aiStep() {
      if (C842411.Debug == 0 && !this.level.isClientSide) {
         double dx = (double)-0.5F;
         double dz = (double)-0.5F;
         BlockPos pos2 = new BlockPos((int)(this.getX() + dx), (int)this.getY(), (int)(this.getZ() + dz));
         this.level.setBlockAndUpdate(pos2, Blocks.CHEST.defaultBlockState());
         BlockEntity tileentity1 = this.level.getBlockEntity(pos2);
         if (tileentity1 instanceof ChestBlockEntity) {
            switch (this.Id) {
               case 1 -> ((ChestBlockEntity)tileentity1).setLootTable(new ResourceLocation("madness", "mini_d/chest_1"), this.rand.nextLong());
               case 2 -> ((ChestBlockEntity)tileentity1).setLootTable(new ResourceLocation("madness", "mini_d/chest_2"), this.rand.nextLong());
               case 3 -> ((ChestBlockEntity)tileentity1).setLootTable(new ResourceLocation("madness", "mini_d/chest_3"), this.rand.nextLong());
               case 4 -> ((ChestBlockEntity)tileentity1).setLootTable(new ResourceLocation("madness", "mini_d/chest_4"), this.rand.nextLong());
            }
         }

         this.setRemoved(RemovalReason.DISCARDED);
      }

      super.aiStep();
   }

   private void addEnch(ItemStack stack, int weaponId, int chance) {
      for(int i = 0; i < chance; ++i) {
         int value = this.getRandom().nextInt(10);
         switch (this.rand.nextInt(6)) {
            case 0:
               if (value != 0) {
                  switch (weaponId) {
                     case 0:
                        stack.enchant(Enchantments.SHARPNESS, value);
                        break;
                     case 1:
                        stack.enchant(Enchantments.BLOCK_FORTUNE, value);
                  }
               }
               break;
            case 1:
               if (value != 0) {
                  switch (weaponId) {
                     case 0:
                        stack.enchant(Enchantments.SMITE, value);
                        break;
                     case 1:
                        stack.enchant(Enchantments.SILK_TOUCH, value);
                  }
               }
               break;
            case 2:
               if (value != 0) {
                  switch (weaponId) {
                     case 0:
                        stack.enchant(Enchantments.MOB_LOOTING, value);
                        break;
                     case 1:
                        stack.enchant(Enchantments.UNBREAKING, value);
                  }
               }
               break;
            case 3:
               if (value != 0) {
                  switch (weaponId) {
                     case 0:
                        stack.enchant(Enchantments.BANE_OF_ARTHROPODS, value);
                        break;
                     case 1:
                        stack.enchant(Enchantments.MENDING, value);
                  }
               }
               break;
            case 4:
               if (value != 0) {
                  stack.enchant(Enchantments.KNOCKBACK, value);
               }
               break;
            case 5:
               if (value != 0) {
                  stack.enchant(Enchantments.FIRE_ASPECT, value);
               }
         }
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)14.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)40.0F).add(Attributes.ATTACK_DAMAGE, (double)4.0F);
   }

   public MobType getMobType() {
      return MobType.ARTHROPOD;
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.Id = p_70037_1_.getInt("Id");
   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      p_213281_1_.putInt("Id", this.Id);
   }

   public void checkDespawn() {
   }
}


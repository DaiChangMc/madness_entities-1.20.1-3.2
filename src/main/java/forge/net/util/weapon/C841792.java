package net.madness.weapon;

import java.util.List;
import javax.annotation.Nullable;
import net.madness.entity.labo.C849495;
import net.madness.event.event_entity.C842411;
import net.madness.item.C844940;
import net.minecraft.crazyentity.C842086;
import net.minecraft.crazyentity.C846853;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class C841792 extends C842086 {
   public C841792(String name) {
      super(C844940.OMEGA_SWORD, 0, 2.0F, new Item.Properties(), name);
   }

   public void setDamage(ItemStack itemStack, int damage) {
      super.setDamage(itemStack, 0);
   }

   public boolean isDamageable(ItemStack i) {
      return false;
   }

   public int getDamage(ItemStack stack) {
      return 0;
   }

   public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List tooltip, TooltipFlag flag) {
      if (C842411.m_692351_()) {
         this.badinfo(stack, worldIn, tooltip, flag);
      } else {
         tooltip.add(C842411.makeColour5(Component.translatable("omega_sword_infomation")));
      }

      super.appendHoverText(stack, worldIn, tooltip, flag);
   }

   public boolean swing(ItemStack stack, LivingEntity entityLiving) {
      if (!entityLiving.level().isClientSide) {
         entityLiving.heal(entityLiving.getMaxHealth() * 0.15F);
         if (!entityLiving.isShiftKeyDown() && entityLiving instanceof Player) {
            for(int i2 = 0; i2 < 20; ++i2) {
               Vec3 vec3 = entityLiving.getViewVector(1.0F);
               double dx = vec3.x * (double)i2;
               double dy = (double)entityLiving.getEyeHeight() + vec3.y * (double)i2;
               double dz = vec3.z * (double)i2;
               double dx2 = vec3.x;
               double dy2 = (double)entityLiving.getEyeHeight() + vec3.y;
               double dz2 = vec3.z;
               List list2 = entityLiving.level().getEntities(entityLiving, entityLiving.getBoundingBox().inflate((double)8.0F, (double)8.0F, (double)8.0F).move(dx, dy, dz));
               list2.remove(entityLiving);
               if (list2 != null && !list2.isEmpty()) {
                  for(int i3 = 0; i3 < list2.size(); ++i3) {
                     Entity entity2 = (Entity)list2.get(i3);
                     if (entity2 instanceof LivingEntity && entity2 != null) {
                        entityLiving.doEnchantDamageEffects(entityLiving, entity2);
                        float damage = 380.0F;
                        if (C846853.dawnOnTheWorld) {
                           damage *= 1.5F;
                        }

                        if (C846853.getFixedBoi) {
                           damage *= 2.0F;
                        }

                        if (!entity2.hurt(entityLiving.level().damageSources().mobAttack(entityLiving), damage)) {
                           if (!entity2.hurt(entityLiving.level().damageSources().thorns(entityLiving), damage) && !(entity2 instanceof C849495)) {
                              ((LivingEntity)entity2).setHealth(((LivingEntity)entity2).getHealth() - damage);
                           }

                           this.hurtEnemy(stack, (LivingEntity)entity2, entityLiving);
                        }
                     }
                  }
               }
            }
         } else {
            for(int i2 = 0; i2 < 2; ++i2) {
               entityLiving.level().playSound((Player)null, entityLiving.getX(), entityLiving.getEyeY(), entityLiving.getZ(), SoundEvents.BLAZE_SHOOT, entityLiving.getSoundSource(), Float.MAX_VALUE, 0.0F);
            }

            for(int i2 = 0; i2 < 1; ++i2) {
               LargeFireball entitywitherskull3 = new LargeFireball(entityLiving.level, entityLiving, (double)0.0F, (double)0.0F, (double)0.0F, 3);
               switch (entityLiving.getRandom().nextInt(3)) {
                  case 0 -> entitywitherskull3.setItem(Items.FIRE_CHARGE.getDefaultInstance());
                  case 1 -> entitywitherskull3.setItem(Items.BLAZE_POWDER.getDefaultInstance());
                  default -> entitywitherskull3.setItem(Items.WITHER_SKELETON_SKULL.getDefaultInstance());
               }

               double dx = entityLiving.getViewVector(1.0F).x * (double)2.0F + entityLiving.getRandom().nextGaussian() * (double)0.0F;
               double dy = entityLiving.getViewVector(1.0F).y * (double)2.0F;
               double dz = entityLiving.getViewVector(1.0F).z * (double)2.0F + entityLiving.getRandom().nextGaussian() * (double)0.0F;
               double d0 = Math.sqrt(dx * dx + dy * dy + dz * dz);
               entitywitherskull3.xPower = dx / d0 * 0.2;
               entitywitherskull3.yPower = dy / d0 * 0.2;
               entitywitherskull3.zPower = dz / d0 * 0.2;
               entitywitherskull3.setPos(entityLiving.getX() + entityLiving.getViewVector(1.0F).x, entityLiving.getY() + (double)1.0F, entityLiving.getZ() + entityLiving.getViewVector(1.0F).z);
               entityLiving.level().addFreshEntity(entitywitherskull3);
            }
         }
      }

      return false;
   }

   public void inventorytick(ItemStack stack, Level levelIn, Entity entityIn, int itemSlot, boolean isSelected) {
      if (entityIn != null && entityIn instanceof Player player) {
         if (!stack.isEnchanted()) {
            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.SMITE, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.BANE_OF_ARTHROPODS, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.FIRE_ASPECT, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.KNOCKBACK, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.POWER_ARROWS, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.INFINITY_ARROWS, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.SHARPNESS, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.MOB_LOOTING, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.MENDING, 300);
            }

            if (player.getRandom().nextBoolean()) {
               stack.enchant(Enchantments.UNBREAKING, 300);
            }
         }
      }

   }

   public UseAnim getUseAnimation(ItemStack p_41452_) {
      return UseAnim.BOW;
   }
}


package net.madness.entity;

import java.util.List;
import java.util.Random;
import net.madness.entity.crazy.C842371;
import net.madness.entity.crazy.C849374;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.madness.event.event_entity.C844597;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class C848009 extends Mob {
   private int Id;
   public Random rand = new Random();

   public C848009(EntityType type, Level level) {
      super(type, level);
   }

   protected void registerGoals() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)64.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)40.0F).add(Attributes.ARMOR, (double)4.0F);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   public void addAdditionalSaveData(CompoundTag p_213281_1_) {
      super.addAdditionalSaveData(p_213281_1_);
      p_213281_1_.putInt("Id", this.Id);
   }

   public void readAdditionalSaveData(CompoundTag p_70037_1_) {
      super.readAdditionalSaveData(p_70037_1_);
      this.Id = p_70037_1_.getInt("Id");
   }

   public void checkDespawn() {
   }

   public void aiStep() {
      if (C842411.Debug == 0 && !this.level.isClientSide) {
         List<Player> list333 = this.level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate((double)20.0F));
         if (list333 != null && !list333.isEmpty()) {
            for(int i1 = 0; i1 < list333.size(); ++i1) {
               Entity entity = (Entity)list333.get(i1);
               if (entity instanceof Player) {
                  Player player = (Player)entity;
                  if (this.distanceToSqr(player) < (double)400.0F) {
                     if (!this.isRemoved()) {
                        label63:
                        switch (this.Id) {
                           case 1:
                              switch (this.rand.nextInt(2)) {
                                 case 0:
                                    int max = this.rand.nextInt(20);
                                    ++max;

                                    for(int i = -max; i < max; ++i) {
                                       for(int i2 = 0; i2 < max / 2; ++i2) {
                                          for(int i3 = -max; i3 < max; ++i3) {
                                             BlockPos p = new BlockPos((int)this.getX() + i, (int)this.getY() + i2, (int)this.getZ() + i3);
                                             if (this.level.isEmptyBlock(p) && this.getRandom().nextInt((max + max) * (max + max)) == 0) {
                                                C849374 k = new C849374((EntityType)C843086.CRAZY_KNIGHT.get(), this.level);
                                                k.setPos((double)p.getX(), (double)p.getY(), (double)p.getZ());
                                                k.addTag("CastleMob");
                                                this.level.addFreshEntity(k);
                                             }
                                          }
                                       }
                                    }
                                 default:
                                    break label63;
                              }
                           case 2:
                              C842371 k1 = new C842371((EntityType)C843086.CRAZY_KNIGHT_BOSS.get(), this.level);
                              k1.setPos(this.getX(), this.getY(), this.getZ());
                              k1.addTag("CastleMob");
                              this.level.addFreshEntity(k1);
                              break;
                           case 3:
                              C844597 k2 = new C844597((EntityType)C843086.HANGER.get(), this.level);
                              k2.setPos(this.getX(), this.getY(), this.getZ());
                              this.level.addFreshEntity(k2);
                           case 4:
                        }
                     }

                     this.setRemoved(RemovalReason.DISCARDED);
                  }
               }
            }
         }
      }

      super.aiStep();
   }
}


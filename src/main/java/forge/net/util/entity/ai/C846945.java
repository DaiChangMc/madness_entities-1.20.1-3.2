package net.madness.entity.ai;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import net.madness.event.event_entity.C840548;
import net.madness.event.event_entity.C848650;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

public class C846945 extends C845832 {
   private static final C847450 HURT_BY_TARGETING = (new C847450()).allowUnseeable().ignoreInvisibilityTesting();
   private boolean alertSameType;
   private int timestamp;
   private final Class[] toIgnoreDamage;
   private Class[] toIgnoreAlert;

   public C846945(C840548 p_i50317_1_, Class... p_i50317_2_) {
      super(p_i50317_1_, true);
      this.toIgnoreDamage = p_i50317_2_;
      this.setFlags(EnumSet.of(Flag.TARGET));
   }

   public boolean canUse() {
      int i = this.mob.getLastHurtByMobTimestamp();
      LivingEntity livingentity = this.mob.getLastHurtByMob();
      if (i != this.timestamp && livingentity != null) {
         if (livingentity.getType() == EntityType.PLAYER && this.mob.level().getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) {
            return false;
         } else {
            for(Class oclass : this.toIgnoreDamage) {
               if (oclass.isAssignableFrom(livingentity.getClass())) {
                  return false;
               }
            }

            return this.canAttack(livingentity, HURT_BY_TARGETING);
         }
      } else {
         return false;
      }
   }

   public C846945 setAlertOthers(Class... p_220794_1_) {
      this.alertSameType = true;
      this.toIgnoreAlert = p_220794_1_;
      return this;
   }

   public void start() {
      this.mob.setTarget(this.mob.getLastHurtByMob());
      this.targetEntityCrazyLiving = this.mob.getTarget();
      this.timestamp = this.mob.getLastHurtByMobTimestamp();
      this.unseenMemoryTicks = 300;
      if (this.alertSameType) {
         this.alertOthers();
      }

      super.start();
   }

   protected void alertOthers() {
      double d0 = this.getFollowDistance();
      AABB axisalignedbb = AABB.unitCubeFromLowerCorner(this.mob.position()).inflate(d0, (double)10.0F, d0);
      List<? extends C848650> list = this.mob.level().getEntitiesOfClass(this.mob.getClass(), axisalignedbb);
      Iterator iterator = list.iterator();

      while(true) {
         C848650 mobentity;
         while(true) {
            if (!iterator.hasNext()) {
               return;
            }

            mobentity = (C848650)iterator.next();
            if (this.mob != mobentity && mobentity.getTarget() == null && !mobentity.isAlliedTo(this.mob.getLastHurtByMob())) {
               if (this.toIgnoreAlert == null) {
                  break;
               }

               boolean flag = false;

               for(Class oclass : this.toIgnoreAlert) {
                  if (mobentity.getClass() == oclass) {
                     flag = true;
                     break;
                  }
               }

               if (!flag) {
                  break;
               }
            }
         }

         this.alertOther(mobentity, this.mob.getLastHurtByMob());
      }
   }

   protected void alertOther(C848650 p_220793_1_, LivingEntity p_220793_2_) {
      p_220793_1_.setTarget(p_220793_2_);
   }
}


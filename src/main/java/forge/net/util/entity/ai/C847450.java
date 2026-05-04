package net.madness.entity.ai;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.madness.event.event_entity.C845445;
import net.madness.event.event_entity.C848650;
import net.minecraft.world.entity.LivingEntity;

public class C847450 {
   public static final C847450 DEFAULT = new C847450();
   private double range = (double)-1.0F;
   private boolean allowInvulnerable;
   private boolean allowSameTeam;
   private boolean allowUnseeable;
   private boolean allowNonAttackable;
   private boolean testInvisible = true;
   public Predicate selector;

   public C847450 range(double p_221013_1_) {
      this.range = p_221013_1_;
      return this;
   }

   public C847450 allowInvulnerable() {
      this.allowInvulnerable = true;
      return this;
   }

   public C847450 allowSameTeam() {
      this.allowSameTeam = true;
      return this;
   }

   public C847450 allowUnseeable() {
      this.allowUnseeable = true;
      return this;
   }

   public C847450 allowNonAttackable() {
      this.allowNonAttackable = true;
      return this;
   }

   public C847450 ignoreInvisibilityTesting() {
      this.testInvisible = false;
      return this;
   }

   public C847450 selector(@Nullable Predicate p_221012_1_) {
      this.selector = p_221012_1_;
      return this;
   }

   public boolean test(@Nullable C845445 p_221015_1_, LivingEntity p_221015_2_) {
      if (p_221015_2_.isSpectator()) {
         return false;
      } else if (!p_221015_2_.isAlive()) {
         return false;
      } else if (!this.allowInvulnerable && p_221015_2_.isInvulnerable()) {
         return false;
      } else if (this.selector != null && !this.selector.test(p_221015_2_)) {
         return false;
      } else {
         if (p_221015_1_ != null) {
            if (!this.allowNonAttackable && !p_221015_1_.canAttackType(p_221015_2_.getType())) {
               return false;
            }

            if (this.range > (double)0.0F) {
               double d0 = (double)1.0F;
               double d1 = Math.max(this.range * d0, (double)2.0F);
               double d2 = p_221015_1_.distanceToSqr(p_221015_2_.getX(), p_221015_2_.getY(), p_221015_2_.getZ());
               if (d2 > d1 * d1) {
                  return false;
               }
            }

            if (!this.allowUnseeable && p_221015_1_ instanceof C848650 && !((C848650)p_221015_1_).getSensing().hasLineOfSight(p_221015_2_)) {
               return false;
            }
         }

         return true;
      }
   }
}


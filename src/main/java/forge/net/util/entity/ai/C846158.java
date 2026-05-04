package net.madness.entity.ai;

import net.madness.event.event_entity.C848650;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.control.Control;

public class C846158 implements Control {
   private final C848650 mob;
   private static final int HEAD_STABLE_ANGLE = 15;
   private static final int DELAY_UNTIL_STARTING_TO_FACE_FORWARD = 10;
   private static final int HOW_LONG_IT_TAKES_TO_FACE_FORWARD = 10;
   private int headStableTime;
   private float lastStableYHeadRot;

   public C846158(C848650 p_24879_) {
      this.mob = p_24879_;
   }

   public void clientTick() {
      if (this.isMoving()) {
         this.mob.yBodyRot = this.mob.getYRot();
         this.rotateHeadIfNecessary();
         this.lastStableYHeadRot = this.mob.yHeadRot;
         this.headStableTime = 0;
      } else if (this.notCarryingEntityCrazyLivingPassengers()) {
         if (Math.abs(this.mob.yHeadRot - this.lastStableYHeadRot) > 15.0F) {
            this.headStableTime = 0;
            this.lastStableYHeadRot = this.mob.yHeadRot;
            this.rotateBodyIfNecessary();
         } else {
            ++this.headStableTime;
            if (this.headStableTime > 10) {
               this.rotateHeadTowardsFront();
            }
         }
      }

   }

   private void rotateBodyIfNecessary() {
      this.mob.yBodyRot = Mth.rotateIfNecessary(this.mob.yBodyRot, this.mob.yHeadRot, (float)this.mob.getMaxHeadYRot());
   }

   private void rotateHeadIfNecessary() {
      this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, (float)this.mob.getMaxHeadYRot());
   }

   private void rotateHeadTowardsFront() {
      int i = this.headStableTime - 10;
      float f = Mth.clamp((float)i / 10.0F, 0.0F, 1.0F);
      float f1 = (float)this.mob.getMaxHeadYRot() * (1.0F - f);
      this.mob.yBodyRot = Mth.rotateIfNecessary(this.mob.yBodyRot, this.mob.yHeadRot, f1);
   }

   private boolean notCarryingEntityCrazyLivingPassengers() {
      return !(this.mob.getFirstPassenger() instanceof C848650);
   }

   private boolean isMoving() {
      double d0 = this.mob.getX() - this.mob.xo;
      double d1 = this.mob.getZ() - this.mob.zo;
      return d0 * d0 + d1 * d1 > (double)2.5000003E-7F;
   }
}


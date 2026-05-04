package net.madness.entity.ai;

import net.madness.event.event_entity.C848650;

public class C843046 {
   private final C848650 mob;
   protected boolean jump;

   public C843046(C848650 p_i1612_1_) {
      this.mob = p_i1612_1_;
   }

   public void jump() {
      this.jump = true;
   }

   public void tick() {
      this.mob.setJumping(this.jump);
      this.jump = false;
   }
}


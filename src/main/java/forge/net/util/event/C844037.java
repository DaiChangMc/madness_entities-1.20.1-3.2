package net.madness.event;

import net.madness.event.event_entity.C845445;
import net.madness.event.event_entity.C847449;

public class C844037 extends C847449 {
   private final C845445 entityLiving;

   public C844037(C845445 entity) {
      super(entity);
      this.entityLiving = entity;
   }

   public C845445 getEntityLiving() {
      return this.entityLiving;
   }
}


package net.minecraft.madcrazy.mixin;

import java.lang.StackWalker.Option;
import java.lang.reflect.Method;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PersistentEntitySectionManager.Callback.class})
public class C846826 {
   @Shadow
   private EntityAccess entity;
   private static final StackWalker walker;
   private static final Logger LOGGER;

   @Inject(
      at = {@At("HEAD")},
      method = {"onRemove"},
      cancellable = true
   )
   public void preventStopTicking(Entity.RemovalReason p_157619_, CallbackInfo ci) {
      if ((this.entity.getClass().getName().startsWith("net.madness") || this.entity.getClass().getName().startsWith("net.minecraft.madcrazy")) && this.entity instanceof LivingEntity) {
         LivingEntity entity1 = (LivingEntity)this.entity;
         boolean b = false;

         try {
            Method m = entity1.getClass().getDeclaredMethod("m_998422_", LivingEntity.class);
            b = (Boolean)m.invoke(m, entity1);
         } catch (Exception e) {
            e.printStackTrace();
         }

         if (entity1.getHealth() > 0.0F && !b) {
            boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
            if (shouldStop) {
               System.out.println("CANCEL DEAD");
               ci.cancel();
            }
         }
      }

   }

   private static boolean isAllowed(Class clazz) {
      String name = clazz.getName();
      if (name.startsWith("net.madness")) {
         return true;
      } else if (!name.startsWith("jdk") && !name.startsWith("it.unimi")) {
         if (name.startsWith("java")) {
            return true;
         } else {
            boolean g = clazz.getName().startsWith("net.minecraft") || clazz.getName().contains("C84");
            return g;
         }
      } else {
         return true;
      }
   }

   static {
      walker = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE));
      LOGGER = LogManager.getLogger("BadCoreMixin");
   }
}


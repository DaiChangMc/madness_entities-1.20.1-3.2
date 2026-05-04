package net.minecraft.madcrazy.mixin;

import java.lang.reflect.Constructor;
import net.minecraft.madcrazy.ModLoadingHelper3;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.Visibility;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntitySection.class})
public class C846735 {
   @Shadow
   public ClassInstanceMultiMap storage;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void init(Class clazz, Visibility vis, CallbackInfo ci) {
      try {
         String name = ModLoadingHelper3.name.toString();
         Class<?> targetClass = Class.forName("net.minecraft." + name + ".C840003", true, ModLoadingHelper3.m_164432_());
         Constructor<?> constructor = targetClass.getConstructor(Class.class);
         this.storage = (ClassInstanceMultiMap)constructor.newInstance(clazz);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }
}


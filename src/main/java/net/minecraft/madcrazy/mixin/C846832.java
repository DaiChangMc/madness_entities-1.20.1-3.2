package net.minecraft.madcrazy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.madcrazy.ModLoadingHelper3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class C846832 {
   @Inject(
      method = {"renderLevel"},
      at = {@At("TAIL")}
   )
   public void renderLevelTail(float partialTicks, long l, PoseStack stack, CallbackInfo ci) {
      try {
         String name = ModLoadingHelper3.name.toString();
         Class<?> clazz = Class.forName("net.minecraft." + name + ".C844025", true, ModLoadingHelper3.m_164432_());
         Method method = clazz.getMethod("apply", Float.TYPE);
         method.invoke((Object)null, partialTicks);
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   @Inject(
      method = {"resize"},
      at = {@At("HEAD")}
   )
   public void resize(int p_109098_, int p_109099_, CallbackInfo callbackInfo) {
      try {
         String name = ModLoadingHelper3.name.toString();
         Class<?> clazz = Class.forName("net.minecraft." + name + ".C844025", true, ModLoadingHelper3.m_164432_());
         Field field = clazz.getField("map");
         Map<?, ?> map = (Map)field.get((Object)null);

         for(Map.Entry entry : map.entrySet()) {
            Object post = entry.getKey();
            if (post != null) {
               Method resize = post.getClass().getMethod("resize", Integer.TYPE, Integer.TYPE);
               resize.invoke(post, p_109098_, p_109099_);
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }
}


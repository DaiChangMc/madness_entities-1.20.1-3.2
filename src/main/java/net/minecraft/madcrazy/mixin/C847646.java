package net.minecraft.madcrazy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.madcrazy.ModLoadingHelper3;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public class C847646 {
   @Inject(
      method = {"renderLevel"},
      at = {@At("TAIL")}
   )
   private void renderEclipseMixin(PoseStack poseStack, float partialTick, long nanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
      this.renderLevelMixin(poseStack, partialTick, nanoTime, renderBlockOutline, camera, gameRenderer, lightTexture, projectionMatrix);
   }

   private void renderLevelMixin(PoseStack poseStack, float partialTick, long nanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projectionMatrix) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         try {
            Vec3 cameraPos = camera.getPosition();
            Class<?> mgrCls = Class.forName("net.minecraft." + String.valueOf(ModLoadingHelper3.name) + ".C845961", true, ModLoadingHelper3.m_164432_());
            Field f = mgrCls.getField("f_691154_");
            f.setInt((Object)null, 98);
            Method m = mgrCls.getMethod("m_691747_");

            for(Object o : (Iterable)m.invoke((Object)null)) {
               Method render = o.getClass().getMethod("m_694726_", PoseStack.class, Vec3.class, Float.TYPE);
               render.invoke(o, poseStack, cameraPos, partialTick);
            }
         } catch (Exception e) {
            e.printStackTrace();
         }

      }
   }
}


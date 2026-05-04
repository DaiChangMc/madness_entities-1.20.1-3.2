package net.madness.entitymodel.render.layer;

import net.madness.entity.crazy.C840397;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class C846784 extends EnergySwirlLayer {
   private static ResourceLocation POWER_LOCATION = new ResourceLocation("madness:textures/entity/crazy_creeper_layer.png");
   private final CreeperModel model;

   public C846784(RenderLayerParent p_174471_, EntityModelSet p_174472_) {
      super(p_174471_);
      this.model = new CreeperModel(p_174472_.bakeLayer(ModelLayers.CREEPER_ARMOR));
   }

   protected float xOffset(float p_116683_) {
      return p_116683_ * 0.01F;
   }

   protected ResourceLocation getTextureLocation() {
      return POWER_LOCATION;
   }

   protected EntityModel model() {
      return this.model;
   }
}


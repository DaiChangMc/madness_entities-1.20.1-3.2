package net.madness.entitymodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.madness.event.event_entity.C844597;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class C849356 extends C848047 {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("madness", "hanger3"), "main");
   ModelPart clothe_2;
   ModelPart shape13_6;
   ModelPart shape13_2;
   ModelPart shape13_1;
   ModelPart shape13_4;
   ModelPart all;
   ModelPart shape1_7;
   ModelPart shape1_2;
   ModelPart shape13_3;
   ModelPart shape1_6;
   ModelPart shape13;
   ModelPart shape1_1;
   ModelPart shape1_3;
   ModelPart shape1_8;
   ModelPart shape13_5;
   ModelPart shape1;
   ModelPart shape1_5;
   ModelPart hanger_main;
   ModelPart clothe_1;
   ModelPart clothe_3;
   ModelPart shape1_4;

   public C849356(ModelPart root) {
      super(root);
      this.all = root.getChild("all");
      this.clothe_1 = this.all.getChild("clothe_1");
      this.clothe_2 = this.all.getChild("clothe_2");
      this.clothe_3 = this.all.getChild("clothe_3");
      this.hanger_main = this.all.getChild("hanger_main");
      this.shape1 = this.hanger_main.getChild("shape1");
      this.shape1_1 = this.hanger_main.getChild("shape1_1");
      this.shape1_2 = this.hanger_main.getChild("shape1_2");
      this.shape1_3 = this.hanger_main.getChild("shape1_3");
      this.shape1_4 = this.shape1_3.getChild("shape1_4");
      this.shape1_5 = this.shape1_4.getChild("shape1_5");
      this.shape1_6 = this.shape1_5.getChild("shape1_6");
      this.shape1_7 = this.shape1_6.getChild("shape1_7");
      this.shape1_8 = this.shape1_7.getChild("shape1_8");
      this.shape13 = this.clothe_1.getChild("shape13");
      this.shape13_1 = this.clothe_1.getChild("shape13_1");
      this.shape13_2 = this.clothe_2.getChild("shape13_2");
      this.shape13_3 = this.clothe_2.getChild("shape13_3");
      this.shape13_4 = this.clothe_3.getChild("shape13_4");
      this.shape13_5 = this.clothe_3.getChild("shape13_5");
      this.shape13_6 = this.clothe_3.getChild("shape13_6");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition rootR = mesh.getRoot();
      PartDefinition allR = rootR.addOrReplaceChild("all", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition clothe_2R = allR.addOrReplaceChild("clothe_2", CubeListBuilder.create().texOffs(115, 0).addBox(-9.0F, 0.0F, -2.0F, 18.0F, 24.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition clothe_3R = allR.addOrReplaceChild("clothe_3", CubeListBuilder.create().texOffs(161, 0).addBox(-9.0F, 0.0F, -2.0F, 18.0F, 24.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition shape13_6R = clothe_3R.addOrReplaceChild("shape13_6", CubeListBuilder.create().texOffs(163, 0).addBox(-6.0F, 0.0F, -2.0F, 11.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(1.1F, 0.0F, 0.0F, 0.63739425F, 0.0F, 0.0F));
      PartDefinition shape13_2R = clothe_2R.addOrReplaceChild("shape13_2", CubeListBuilder.create().texOffs(115, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(-7.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18203785F));
      PartDefinition clothe_1R = allR.addOrReplaceChild("clothe_1", CubeListBuilder.create().texOffs(68, 0).addBox(-9.0F, 0.0F, -2.0F, 18.0F, 24.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition shape13_1R = clothe_1R.addOrReplaceChild("shape13_1", CubeListBuilder.create().texOffs(71, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(7.4F, 0.0F, 0.0F, 0.0F, (float)Math.PI, -0.18203785F));
      PartDefinition shape13_4R = clothe_3R.addOrReplaceChild("shape13_4", CubeListBuilder.create().texOffs(162, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(-7.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18203785F));
      PartDefinition hanger_mainR = allR.addOrReplaceChild("hanger_main", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -0.5F, -0.5F, 24.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition shape1_1R = hanger_mainR.addOrReplaceChild("shape1_1", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.6179938F));
      PartDefinition shape1_3R = hanger_mainR.addOrReplaceChild("shape1_3", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offset(0.0F, -5.9F, 0.0F));
      PartDefinition shape1_4R = shape1_3R.addOrReplaceChild("shape1_4", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.609469F));
      PartDefinition shape1_5R = shape1_4R.addOrReplaceChild("shape1_5", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.95609134F));
      PartDefinition shape1_6R = shape1_5R.addOrReplaceChild("shape1_6", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.95609134F));
      PartDefinition shape1_7R = shape1_6R.addOrReplaceChild("shape1_7", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.95609134F));
      PartDefinition shape1_2R = hanger_mainR.addOrReplaceChild("shape1_2", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F), PartPose.offset(0.0F, -5.9F, 0.0F));
      PartDefinition shape13_3R = clothe_2R.addOrReplaceChild("shape13_3", CubeListBuilder.create().texOffs(117, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(7.4F, 0.0F, 0.0F, 0.0F, (float)Math.PI, -0.18203785F));
      PartDefinition shape13R = clothe_1R.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(71, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(-7.4F, 0.0F, 0.0F, 0.0F, 0.0F, 0.18203785F));
      PartDefinition shape1_8R = shape1_7R.addOrReplaceChild("shape1_8", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.95609134F));
      PartDefinition shape13_5R = clothe_3R.addOrReplaceChild("shape13_5", CubeListBuilder.create().texOffs(163, 0).addBox(-6.0F, 0.0F, -2.0F, 6.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(7.4F, 0.0F, 0.0F, 0.0F, (float)Math.PI, -0.18203785F));
      PartDefinition shape1R = hanger_mainR.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, ((float)Math.PI / 6F)));
      return LayerDefinition.create(mesh, 256, 128);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      this.all.render(poseStack, buffer, packedLight, packedOverlay);
   }

   public void setupAnim(Entity entityIn, float par1, float par2, float par3, float par4, float par5) {
      C844597 watcher = (C844597)entityIn;
      if (!watcher.isAttackMode()) {
         this.clothe_1.visible = false;
         this.clothe_3.visible = false;
      }

   }
}


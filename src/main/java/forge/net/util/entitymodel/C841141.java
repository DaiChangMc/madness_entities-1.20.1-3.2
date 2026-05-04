package net.madness.entitymodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class C841141 extends EntityModel {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("madness", "d_blaze"), "main");
   ModelPart shape1;
   ModelPart horn_1_2;
   ModelPart shape2_1;
   ModelPart shape2;
   ModelPart horn_1_3;
   ModelPart shape2_2;
   ModelPart shape2_3;
   ModelPart horn_1;
   ModelPart horn_1_1;

   public C841141(ModelPart root) {
      this.shape1 = root.getChild("shape1");
      this.horn_1_2 = this.horn_1.getChild("horn_1_2");
      this.shape2_1 = this.shape1.getChild("shape2_1");
      this.shape2 = this.shape1.getChild("shape2");
      this.horn_1_3 = this.horn_1_1.getChild("horn_1_3");
      this.shape2_2 = this.shape1.getChild("shape2_2");
      this.shape2_3 = this.shape1.getChild("shape2_3");
      this.horn_1 = this.shape1.getChild("horn_1");
      this.horn_1_1 = this.shape1.getChild("horn_1_1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition rootR = mesh.getRoot();
      PartDefinition shape1R = rootR.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 18.0F, 8.0F), PartPose.offset(0.0F, -6.0F, 0.0F));
      PartDefinition horn_1R = shape1R.addOrReplaceChild("horn_1", CubeListBuilder.create().texOffs(36, -1).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-6.6F, -3.5F, -0.5F, 0.0F, 0.0F, 0.2617994F));
      PartDefinition horn_1_1R = shape1R.addOrReplaceChild("horn_1_1", CubeListBuilder.create().texOffs(36, -1).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(7.0F, -3.5F, -0.5F, 0.0F, (float)Math.PI, -0.2617994F));
      PartDefinition horn_1_2R = horn_1R.addOrReplaceChild("horn_1_2", CubeListBuilder.create().texOffs(36, -1).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-0.8F, -0.3F, 0.0F, 0.0F, 0.0F, 1.4570009F));
      PartDefinition shape2_1R = shape1R.addOrReplaceChild("shape2_1", CubeListBuilder.create().texOffs(36, -1).addBox(0.0F, -6.5F, -6.5F, 1.0F, 13.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, ((float)Math.PI / 4F), 0.0F, ((float)Math.PI / 2F)));
      PartDefinition shape2R = shape1R.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(36, -1).addBox(0.0F, -6.5F, -6.5F, 1.0F, 13.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 7.3F, 0.0F, 0.0F, 0.0F, ((float)Math.PI / 2F)));
      PartDefinition horn_1_3R = horn_1_1R.addOrReplaceChild("horn_1_3", CubeListBuilder.create().texOffs(36, -1).addBox(-0.5F, -6.5F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-0.8F, -0.3F, 0.0F, 0.0F, 0.0F, 1.4570009F));
      PartDefinition shape2_2R = shape1R.addOrReplaceChild("shape2_2", CubeListBuilder.create().texOffs(36, -1).addBox(0.0F, -6.5F, -6.5F, 1.0F, 13.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 3.7F, 0.0F, 0.0F, 0.0F, ((float)Math.PI / 2F)));
      PartDefinition shape2_3R = shape1R.addOrReplaceChild("shape2_3", CubeListBuilder.create().texOffs(36, -1).addBox(0.0F, -6.5F, -6.5F, 1.0F, 13.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 9.4F, 0.0F, ((float)Math.PI / 4F), 0.0F, ((float)Math.PI / 2F)));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      this.shape1.render(poseStack, buffer, packedLight, packedOverlay);
   }

   public void setupAnim(Entity entityIn, float par1, float par2, float par3, float par4, float par5) {
      this.shape1.yRot = par4 / 28.647888F;
      this.shape1.xRot = par5 / 28.647888F;
      this.shape1.setPos(0.0F, -12.0F + 6.0F * Mth.cos(0.1F * par3), 0.0F);
      ModelPart var10000 = this.shape2;
      var10000.xRot += 0.01F;
      var10000 = this.shape2_1;
      var10000.xRot += -0.01F;
      var10000 = this.shape2_2;
      var10000.xRot += 0.01F;
      var10000 = this.shape2_3;
      var10000.xRot += -0.01F;
   }
}


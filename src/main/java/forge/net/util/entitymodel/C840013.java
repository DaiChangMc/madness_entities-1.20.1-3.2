package net.madness.entitymodel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.madness.entity.others.C841102;
import net.madness.entitymodel.render.C842020;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class C840013 extends HierarchicalModel {
   public static ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("madness", "prototype_2"), "main");
   private final C842020.C849912 animator = new C842020.C849912();
   private final ModelPart all;
   private final ModelPart root;
   private final ModelPart part13;
   private final ModelPart spine;
   private final ModelPart spine_1;
   private final ModelPart spine_2;
   private final ModelPart spine_3;
   private final ModelPart part22;
   private final ModelPart part22_1;
   private final ModelPart part22_2;
   private final ModelPart head;
   private final ModelPart part22_7;
   private final ModelPart part22_54;
   private final ModelPart part22_57;
   private final ModelPart part22_58;
   private final ModelPart eye;
   private final ModelPart eye_1;
   private final ModelPart eye_2;
   private final ModelPart eye_3;
   private final ModelPart part13_4;
   private final ModelPart light;
   private final ModelPart light_1;
   private final ModelPart light_2;

   public C840013(ModelPart root) {
      this.root = root.getChild("root");
      this.all = this.root.getChild("all");
      this.part13 = this.all.getChild("part13");
      this.spine = this.part13.getChild("spine");
      this.spine_1 = this.spine.getChild("spine_1");
      this.spine_2 = this.spine_1.getChild("spine_2");
      this.spine_3 = this.spine_2.getChild("spine_3");
      this.part22 = this.spine_3.getChild("part22");
      this.part22_1 = this.spine_3.getChild("part22_1");
      this.part22_2 = this.spine_3.getChild("part22_2");
      this.head = this.part22_2.getChild("head");
      this.part22_7 = this.head.getChild("part22_7");
      this.part22_54 = this.part22_7.getChild("part22_54");
      this.part22_57 = this.part22_54.getChild("part22_57");
      this.part22_58 = this.part22_57.getChild("part22_58");
      this.eye = this.part22_58.getChild("eye");
      this.eye_1 = this.eye.getChild("eye_1");
      this.eye_2 = this.eye_1.getChild("eye_2");
      this.eye_3 = this.eye_2.getChild("eye_3");
      this.part13_4 = this.part13.getChild("part13_4");
      this.light = this.part13_4.getChild("light");
      this.light_1 = this.light.getChild("light_1");
      this.light_2 = this.light.getChild("light_2");
      this.animator.init(this, C841102.spawn);
      this.animator.init(this, C841102.attack1);
      this.animator.init(this, C841102.attack2);
      this.animator.init(this, C841102.attack3);
      this.animator.init(this, C841102.attack3_old);
      this.animator.init(this, C841102.attack4);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition all = root.addOrReplaceChild("all", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition part13 = all.addOrReplaceChild("part13", CubeListBuilder.create().texOffs(0, 0).addBox(-6.9F, -1.0F, -4.0F, 13.9F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition spine = part13.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.8F, -13.7F, 0.0F, 0.0F, 0.0F, 0.078F));
      PartDefinition spine_1 = spine.addOrReplaceChild("spine_1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, 0.0F, 0.0F, 0.1173F));
      PartDefinition spine_2 = spine_1.addOrReplaceChild("spine_2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1562F));
      PartDefinition spine_3 = spine_2.addOrReplaceChild("spine_3", CubeListBuilder.create().texOffs(89, 70).addBox(-1.0F, -3.8F, -1.3F, 2.6F, 3.9F, 2.6F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));
      spine_3.addOrReplaceChild("part22", CubeListBuilder.create().texOffs(100, 100).addBox(-1.8F, 0.0F, -0.5F, 1.8F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.4F, -4.8F, -0.6F));
      spine_3.addOrReplaceChild("part22_1", CubeListBuilder.create().texOffs(100, 100).addBox(-1.8F, 0.0F, -0.5F, 1.8F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(1.4F, -4.8F, 0.6F));
      PartDefinition part22_2 = spine_3.addOrReplaceChild("part22_2", CubeListBuilder.create().texOffs(16, 82).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, -4.3F, 0.0F, 0.0F, 0.0F, -3.1416F));
      PartDefinition head = part22_2.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 82).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 0.1F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.4F, 0.0F));
      PartDefinition part22_7 = head.addOrReplaceChild("part22_7", CubeListBuilder.create().texOffs(85, 82).addBox(-1.5F, 0.0F, -0.8F, 2.5F, 0.2F, 1.6F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 4.2F, 0.0F, 3.1416F, 0.0F, 0.0F));
      PartDefinition part22_54 = part22_7.addOrReplaceChild("part22_54", CubeListBuilder.create().texOffs(62, 69).addBox(-1.2F, 0.0F, -0.9F, 2.2F, 0.2F, 1.8F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.3F, 0.0F));
      PartDefinition part22_57 = part22_54.addOrReplaceChild("part22_57", CubeListBuilder.create().texOffs(62, 69).addBox(-1.2F, 0.0F, -1.4F, 2.2F, 0.8F, 2.8F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.2F, 0.0F));
      PartDefinition part22_58 = part22_57.addOrReplaceChild("part22_58", CubeListBuilder.create().texOffs(62, 69).addBox(-1.2F, 0.0F, -1.5F, 2.2F, 0.6F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.8F, 0.0F));
      PartDefinition eye = part22_58.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(51, 98).addBox(-1.0F, -0.15F, -0.1F, 1.0F, 0.1F, 0.2F, new CubeDeformation(0.0F)), PartPose.offset(-0.3F, 0.1F, -0.6F));
      PartDefinition eye_1 = eye.addOrReplaceChild("eye_1", CubeListBuilder.create().texOffs(51, 98).addBox(-1.0F, -0.15F, -0.1F, 1.0F, 0.1F, 0.2F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.2F, 0.0F));
      PartDefinition eye_2 = eye_1.addOrReplaceChild("eye_2", CubeListBuilder.create().texOffs(51, 98).addBox(-1.0F, -0.2F, -0.15F, 1.0F, 0.2F, 0.1F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.1F, 0.0F));
      eye_2.addOrReplaceChild("eye_3", CubeListBuilder.create().texOffs(51, 98).addBox(-1.0F, -0.2F, -0.15F, 1.0F, 0.2F, 0.1F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.2F));
      PartDefinition part13_4 = part13.addOrReplaceChild("part13_4", CubeListBuilder.create().texOffs(76, 0).addBox(-0.7F, -2.0F, -2.0F, 2.7F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(9.9F, -13.7F, 0.0F, 0.0F, 0.0F, -0.1955F));
      PartDefinition light = part13_4.addOrReplaceChild("light", CubeListBuilder.create().texOffs(46, 98).addBox(-2.0F, -1.2F, -1.2F, 4.0F, 2.4F, 2.4F, new CubeDeformation(0.0F)), PartPose.offset(0.8F, 0.0F, 0.0F));
      light.addOrReplaceChild("light_1", CubeListBuilder.create().texOffs(42, 98).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
      light.addOrReplaceChild("light_2", CubeListBuilder.create().texOffs(39, 97).addBox(-2.0F, -1.5F, -1.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
      this.all.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
   }

   public void setupAnim(Entity entityIn, float par1, float par2, float par3, float par4, float par5) {
      this.root().getAllParts().forEach(ModelPart::m_233569_);
      this.root.yRot = ((float)Math.PI / 2F);
      this.all.y = (float)Math.cos((double)(par1 * 0.15F)) * 2.0F;
      this.head.yRot = par4 / (180F / (float)Math.PI);
      this.head.xRot = par5 / (180F / (float)Math.PI);
      if (entityIn instanceof C841102 p) {
         float ageInTicks = (float)p.getAttackTick3() + Minecraft.getInstance().getPartialTick();
         if (p.spawnCondition.isStarted()) {
            this.animator.animate(p.spawnCondition, C841102.spawn, ageInTicks, 1.5F);
         }

         if (p.attack1Condition.isStarted()) {
            this.animator.animate(p.attack1Condition, C841102.attack1, ageInTicks, 1.5F);
         }

         if (p.attack2Condition.isStarted()) {
            this.animator.animate(p.attack2Condition, C841102.attack2, ageInTicks, 1.5F);
         }

         if (p.attack3Condition.isStarted()) {
            this.animator.animate(p.attack3Condition, C841102.attack3, ageInTicks, 1.5F);
         }

         if (p.attack3_2Condition.isStarted()) {
            this.animator.animate(p.attack3_2Condition, C841102.attack3_old, ageInTicks, 1.5F);
         }

         if (p.attack4Condition.isStarted()) {
            this.animator.animate(p.attack4Condition, C841102.attack4, ageInTicks, 1.5F);
         }
      }

   }

   protected void animateWalk(@NotNull AnimationDefinition animationDefinition, float v, float v1, float v2, float v3) {
      super.animateWalk(animationDefinition, v, v1, v2, v3);
   }

   public ModelPart root() {
      return this.root;
   }
}


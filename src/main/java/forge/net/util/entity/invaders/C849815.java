package net.madness.entity.invaders;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.madness.entity.C842217;
import net.madness.entity.C843285;
import net.madness.entity.C845125;
import net.madness.entity.weapon.C840953;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class C849815 extends C843285 {
   private static final Predicate CREATURE_ = new Predicate() {
      public boolean apply(@Nullable LivingEntity p_apply_1_) {
         return (p_apply_1_ instanceof Player || p_apply_1_ instanceof Villager || p_apply_1_ instanceof AbstractGolem || p_apply_1_ instanceof AmbientCreature || p_apply_1_ instanceof Player) && !(p_apply_1_ instanceof C845125) && !(p_apply_1_ instanceof C842217) && p_apply_1_.attackable();
      }
   };
   private MoveControl control;
   private int attackID = 0;
   private int attackTick = 0;
   private int phaseInt = 0;
   private double moveSpeed;
   private double targetZ = (double)0.0F;
   private double targetY = (double)0.0F;
   private double targetX = (double)0.0F;
   private double targetZ1 = (double)0.0F;
   private double targetY1 = (double)0.0F;
   private double targetX1 = (double)0.0F;
   private boolean hasWanted;
   private int flyTime;
   private double velocityY;
   private double velocityX;
   private double velocityZ;

   public C849815(EntityType that, Level worldIn) {
      super(that, worldIn);
      this.setInvulnerable(true);
      this.attackTick = this.rand.nextInt(150);
      this.attackID = this.rand.nextInt(2);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)250.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ATTACK_DAMAGE, (double)4.0F);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, (double)1.0F, false));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, (new HurtByTargetGoal(this, new Class[0])).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, false, CREATURE_));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   public void aiStep() {
      super.aiStep();
   }

   public void customServerAiStep() {
      super.customServerAiStep();
      if (!this.isNoGravity() && this.onGround()) {
         this.setInvulnerable(false);
         if (this.attackID == 2 && this.getTarget() != null) {
            this.setNoGravity(true);
            this.noPhysics = true;
            this.navigation.stop();
         }
      }

      if (this.attackTick <= 0) {
         switch (this.phaseInt) {
            case 0:
               this.attackID = 1;
               this.attackTick = 100;
               break;
            case 1:
               this.attackID = 2;
               this.attackTick = 150;
               break;
            default:
               this.phaseInt = -1;
         }

         ++this.phaseInt;
      } else {
         --this.attackTick;
      }

      if (this.level.isDay()) {
         this.attackID = 1;
         this.attackTick = 150;
         this.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10, 20, false, false));
      }

      if (this.attackID == 1) {
         this.setNoGravity(false);
         this.noPhysics = false;
         this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3, false, false));
         if (this.getTarget() != null && this.attackTick % 50 == 2) {
         }
      }

      if (this.attackID == 2) {
         if (this.getTarget() != null && this.attackTick % 10 == 1) {
            this.targetX1 = this.getTarget().getX();
            this.targetY1 = this.getTarget().getY((double)0.5F);
            this.targetZ1 = this.getTarget().getZ();
         }

         if (this.getTarget() != null && this.attackTick % 10 == 2) {
            LivingEntity livingentity = this.getTarget();
            double rX = this.getX() + this.getRandom().nextGaussian() * (double)0.0F;
            double rY = this.getY((double)0.5F) + this.getRandom().nextGaussian() * (double)0.0F;
            double rZ = this.getZ() + this.getRandom().nextGaussian() * (double)0.0F;
            double time = (double)this.distanceTo(this.getTarget()) / (double)8.5F;
            double d10 = this.getTarget().getX() + (this.getTarget().getX() - this.targetX1) * time;
            double d20 = this.getTarget().getY((double)0.5F) + (this.getTarget().getY((double)0.5F) - this.targetY1) * time;
            double d30 = this.getTarget().getZ() + (this.getTarget().getZ() - this.targetZ1) * time;
            double d1 = d10 - rX;
            double d2 = d20 - rY;
            double d3 = d30 - rZ;
            double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
            double dxx = d1 / dis * (double)750.0F;
            double dyy = d2 / dis * (double)750.0F;
            double dzz = d3 / dis * (double)750.0F;
            C840953 smallfireballentity = new C840953(livingentity.level(), this, d1, d2, d3);
            smallfireballentity.setRGB(255, 165, 10);
            smallfireballentity.setRGBF(1.0F, 0.5F, 0.1F);
            smallfireballentity.setTargetX((float)(livingentity.getX() + dxx));
            smallfireballentity.setTargetY((float)(livingentity.getY() + dyy));
            smallfireballentity.setTargetZ((float)(livingentity.getZ() + dzz));
            smallfireballentity.setOriginX((float)rX);
            smallfireballentity.setOriginY((float)rY);
            smallfireballentity.setOriginZ((float)rZ);
            smallfireballentity.setOwner(this);
            smallfireballentity.setSilent(true);
            smallfireballentity.setInvulnerable(true);
            smallfireballentity.setSprinting(true);
            double PhaseNum = (double)2.0F;
            double forwardX = (double)0.0F;
            double forwardZ = (double)0.0F;
            float ia = 1.0F;
            float f = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
            float f1 = Mth.cos(f);
            forwardX = (double)f1 * 1.3 * (double)2.0F * (double)ia + this.getForward().x * PhaseNum;
            float ff = (this.yBodyRot + 180.0F * (ia - 1.0F)) * ((float)Math.PI / 180F);
            float ff1 = Mth.sin(ff);
            forwardZ = (double)ff1 * 1.3 * (double)2.0F * (double)ia + this.getForward().z * PhaseNum;
            smallfireballentity.setTick(25);
            smallfireballentity.setPos(rX, rY, rZ);
            this.level().addFreshEntity(smallfireballentity);
         }
      }

      if (this.attackID == 2 && this.getTarget() != null) {
         if (this.tickCount % 100 == 0) {
            this.targetX = this.getTarget().getX() + (double)this.rand.nextInt(60) - (double)30.0F;
            this.targetY = this.getTarget().getY() + (double)this.rand.nextInt(30);
            this.targetZ = this.getTarget().getZ() + (double)this.rand.nextInt(60) - (double)30.0F;
            this.addTag("canReset");
            this.flyTime = 0;
         }

         double d1 = this.targetX - this.getX();
         double d2 = this.targetY - this.getY((double)1.0F);
         double d3 = this.targetZ - this.getZ();
         double dis = Math.sqrt(d1 * d1 + d2 * d2 + d3 * d3);
         this.flyTime = this.flyTime > 0 ? --this.flyTime : 0;
         if (dis < (double)5.0F) {
            if (this.flyTime <= 0) {
               this.flyTime = 3;
            }
         } else if (this.getTags().contains("canReset")) {
            this.velocityX += d1 / dis * 0.1;
            this.velocityY += d2 / dis * 0.1;
            this.velocityZ += d3 / dis * 0.1;
            this.setDeltaMovement(this.velocityX, this.velocityY, this.velocityZ);
         }

         this.velocityX *= 0.9;
         this.velocityY *= 0.9;
         this.velocityZ *= 0.9;
         if (this.flyTime == 1) {
            this.tickCount = 99;
         }
      }

   }

   private void setWantedPosition(double d, double e, double f, double g) {
      this.targetX = d;
      this.targetY = e;
      this.targetZ = f;
      this.moveSpeed = g;
      this.hasWanted = true;
   }
}


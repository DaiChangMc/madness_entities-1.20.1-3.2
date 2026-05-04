package net.madness.entity.ai;

import javax.annotation.Nonnull;
import net.madness.damagesource.C840694;
import net.madness.event.event_entity.C840548;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class C848995 extends C842375 {
   protected DamageSource damageSource;
   protected float damage;
   protected boolean canDamageThroughBlocks;

   public C848995(C840548 entityCrazyCreature, double speedIn, boolean useLongMemory, float f) {
      super(entityCrazyCreature, speedIn, useLongMemory);
      this.damage = f;
      this.damageSource = C840694.causeMobDamage(this.mob);
   }

   public C848995(C840548 entityCrazyCreature, double speedFactor, boolean longMemory) {
      this(entityCrazyCreature, speedFactor, longMemory, false);
   }

   public C848995(C840548 creature, double speedFactor, boolean longMemory, boolean canDamageThroughBlocks) {
      this(creature, speedFactor, longMemory, 1.0F);
      this.canDamageThroughBlocks = canDamageThroughBlocks;
   }

   public void tick() {
      if (this.mob.getTarget() != null && (this.canDamageThroughBlocks || this.mob.hasLineOfSight(this.mob.getTarget()))) {
         super.tick();
      }

      this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
   }

   public double getAttackReachSqr(LivingEntity attackTarget) {
      return super.getAttackReachSqr(attackTarget);
   }

   protected void func_190102_a(@Nonnull LivingEntity target, double distance) {
      double d0 = this.getAttackReachSqr(target);
      d0 = Mth.clamp(d0, (double)3.0F, (double)16.0F);
      if (distance <= d0 && this.ticksUntilNextAttack <= 0) {
         this.ticksUntilNextAttack = 20;
         float f;
         if (this.mob.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            float attack = (float)this.mob.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue();
            if (attack > 0.0F) {
               f = attack;
            } else {
               f = this.damage;
            }
         } else {
            f = this.damage;
         }

         boolean flag = target.hurt(this.damageSource, f);
         this.mob.doHurtTarget(target);
         if (flag) {
            C840548 attacker = (C840548)this.mob;
            attacker.setDeltaMovement(attacker.getDeltaMovement().x * 0.6, attacker.getDeltaMovement().y, attacker.getDeltaMovement().z);
            C840548 attacker2 = (C840548)this.mob;
            attacker2.setDeltaMovement(attacker2.getDeltaMovement().x, attacker2.getDeltaMovement().y, attacker2.getDeltaMovement().z * 0.6);
         }
      }

   }

   public C848995 setDamageSource(DamageSource damageSource) {
      this.damageSource = damageSource;
      return this;
   }
}


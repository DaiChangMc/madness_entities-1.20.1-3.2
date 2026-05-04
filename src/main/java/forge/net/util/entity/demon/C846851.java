package net.madness.entity.demon;

import com.google.common.base.Predicate;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.madness.entity.C843285;
import net.madness.entity.C846931;
import net.madness.entity.ai.object.C848610;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842411;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.ForgeEventFactory;

public class C846851 extends C846931 implements RangedAttackMob {
   private int EntityTypeInt = 0;
   public int deathTick;
   private boolean isAngry = false;
   private final float[] xRotationHeads = new float[2];
   private final float[] yRotationHeads = new float[2];
   private final float[] xRotOHeads = new float[2];
   private final float[] yRotOHeads = new float[2];
   private float explosionPower = 3.0F;
   private static final EntityDataAccessor Type;
   private static final EntityDataAccessor Armor;
   private static final Predicate NOT_UNDEAD;
   private boolean isArmored = true;

   public C846851(EntityType that, Level worldIn) {
      super(that, worldIn);
      this.setSize(0.6F, 1.8F);
      this.fireImmune();
      this.xpReward = 50;
      this.lookControl.setLookAt(this, 150.0F, 150.0F);
   }

   public int getEntityTypeInt() {
      return (Integer)this.entityData.get(Type);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      Random rand = new Random();
      this.entityData.define(Type, rand.nextInt(4));
      this.entityData.define(Armor, true);
   }

   public C848610 enemytype() {
      return C848610.CRAZYBOSS;
   }

   public Component getName() {
      switch (this.getEntityTypeInt()) {
         case 1 -> {
            return Component.translatable("entity.madness.explosive_mix_launcher");
         }
         case 2 -> {
            return Component.translatable("entity.madness.withered_mix_launcher");
         }
         case 3 -> {
            return Component.translatable("entity.madness.hyper_mix_launcher");
         }
         default -> {
            return Component.translatable("entity.madness.mix_launcher");
         }
      }
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(0, new RangedAttackGoal(this, (double)1.0F, 30, 20.0F));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 0, false, false, NOT_UNDEAD));
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.WARDEN_AGITATED;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.WARDEN_DEATH;
   }

   public void addAdditionalSaveData(CompoundTag p_70037_1_) {
      super.addAdditionalSaveData(p_70037_1_);
      p_70037_1_.putBoolean("armor", this.isArmor());
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.setArmor(compound.getBoolean("armor"));
   }

   public void aiStep() {
      if (this.level().isClientSide) {
         if (this.isArmor()) {
            for(int i = 0; i < 2; ++i) {
               this.level().addParticle(ParticleTypes.FLAME, this.getX() - this.getViewVector(1.0F).x * 0.7 + this.rand.nextGaussian() * 0.3, this.getY() + 1.2 + this.rand.nextDouble() * (double)0.5F, this.getZ() - this.getViewVector(1.0F).z * 0.7 + this.rand.nextGaussian() * 0.3, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }

         if (this.isDeadOrDying()) {
            for(int i = 0; i < 5; ++i) {
               double r = (double)5.0F * Math.cos(Math.toRadians((double)(this.tickCount * 1)));
               double dx = ((double)5.0F - r) * Math.cos(Math.toRadians((double)(this.tickCount * 15))) + this.rand.nextGaussian() * 0.1;
               double dz = ((double)5.0F - r) * Math.sin(Math.toRadians((double)(this.tickCount * 15))) + this.rand.nextGaussian() * 0.1;
               this.level().addParticle(ParticleTypes.FLAME, this.getX() - dx, this.getY() + 0.2, this.getZ() - dz, (double)0.0F, (double)0.0F, (double)0.0F);
               this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + dx, this.getY() + 0.2, this.getZ() + dz, (double)0.0F, (double)0.0F, (double)0.0F);
            }
         }
      }

      super.aiStep();
      if (!this.level().isClientSide && this.tickCount % 200 == 0) {
         switch (this.rand.nextInt(2)) {
            case 0 -> this.setArmor(true);
            case 1 -> this.setArmor(false);
         }
      }

   }

   protected void customServerAiStep() {
      if (this.EntityTypeInt == 0) {
         this.EntityTypeInt = this.rand.nextInt(4) + 1;
      }

      if (this.getHealth() < this.getMaxHealth() / 2.0F) {
         this.isAngry = true;
      }

      if (this.getHealth() == this.getMaxHealth()) {
         this.isAngry = false;
      }

      super.customServerAiStep();
      if (this.tickCount % 20 == 0) {
         this.heal(1.0F);
      }

   }

   public void setInWeb() {
   }

   public void performRangedAttack(LivingEntity target, float distanceFactor) {
      if (target != null && this.getHealth() > 0.0F) {
         double d3 = target.getX() - this.getX();
         double d4 = target.getY() - this.getY() - (double)1.0F;
         double d5 = target.getZ() - this.getZ();
         if (!this.isAngry) {
            switch (this.rand.nextInt(7)) {
               case 1:
                  LargeFireball entitywitherskull1 = this.getFireball(d3, d4, d5, 1);
                  entitywitherskull1.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_SHOOT, this.getSoundSource(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
                  this.level().addFreshEntity(entitywitherskull1);
               case 2:
               case 4:
               default:
                  break;
               case 3:
                  SmallFireball entitywitherskull2 = new SmallFireball(this.level(), this, d3, d4, d5) {
                     public void onHitEntity(EntityHitResult r) {
                        C843285.setAngryProjectile(r, this);
                        super.onHitEntity(r);
                     }
                  };
                  entitywitherskull2.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, this.getSoundSource(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
                  this.level().addFreshEntity(entitywitherskull2);
                  break;
               case 5:
                  WitherSkull entitywitherskull3 = new WitherSkull(this.level(), this, d3, d4, d5) {
                     public void onHitEntity(EntityHitResult r) {
                        C843285.setAngryProjectile(r, this);
                        super.onHitEntity(r);
                     }
                  };
                  entitywitherskull3.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
                  this.level().addFreshEntity(entitywitherskull3);
                  break;
               case 6:
                  DragonFireball entitywitherskull4 = new DragonFireball(this.level(), this, d3, d4, d5) {
                     public void onHitEntity(EntityHitResult r) {
                        C843285.setAngryProjectile(r, this);
                        super.onHitEntity(r);
                     }
                  };
                  entitywitherskull4.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                  this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_SHOOT, this.getSoundSource(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
                  this.level().addFreshEntity(entitywitherskull4);
            }
         } else {
            switch (this.rand.nextInt(4)) {
               case 0:
                  for(int i = 0; i <= 50; ++i) {
                     LargeFireball entitywitherskull1 = new LargeFireball(this.level(), this, d3 + this.getRandom().nextGaussian() * (double)6.0F, d4, d5 + this.getRandom().nextGaussian() * (double)6.0F, 3) {
                        public boolean hurt(DamageSource p_70097_1_, float p_70097_2_) {
                           return false;
                        }

                        public void onHitEntity(EntityHitResult r) {
                           C843285.setAngryProjectile(r, this);
                           super.onHitEntity(r);
                        }

                        protected boolean canHitEntity(Entity p_36842_) {
                           return super.canHitEntity(p_36842_) && !p_36842_.noPhysics && !(p_36842_ instanceof Fireball);
                        }
                     };
                     entitywitherskull1.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                     this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GHAST_SHOOT, this.getSoundSource(), 1.0F, 0.3F + this.rand.nextFloat() * 0.4F);
                     this.level().addFreshEntity(entitywitherskull1);
                  }
                  break;
               case 1:
                  for(int i = 0; i <= 50; ++i) {
                     SmallFireball entitywitherskull2 = new SmallFireball(this.level(), this, d3 + this.getRandom().nextGaussian() * (double)6.0F, d4, d5 + this.getRandom().nextGaussian() * (double)6.0F) {
                        public void onHitEntity(EntityHitResult r) {
                           C843285.setAngryProjectile(r, this);
                           super.onHitEntity(r);
                        }
                     };
                     entitywitherskull2.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                     this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, this.getSoundSource(), 1.0F, 0.5F + this.rand.nextFloat() * 0.4F);
                     this.level().addFreshEntity(entitywitherskull2);
                  }
                  break;
               case 2:
                  for(int i = 0; i <= 50; ++i) {
                     WitherSkull entitywitherskull3 = new WitherSkull(this.level(), this, d3 + this.getRandom().nextGaussian() * (double)6.0F, d4, d5 + this.getRandom().nextGaussian() * (double)6.0F) {
                        public void onHitEntity(EntityHitResult r) {
                           C843285.setAngryProjectile(r, this);
                           super.onHitEntity(r);
                        }
                     };
                     entitywitherskull3.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                     this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SHOOT, this.getSoundSource(), 1.0F, 0.4F + this.rand.nextFloat() * 0.4F);
                     this.level().addFreshEntity(entitywitherskull3);
                  }
                  break;
               case 3:
                  for(int i = 0; i <= 50; ++i) {
                     SmallFireball entitywitherskull4 = new SmallFireball(this.level(), this, d3 + this.getRandom().nextGaussian() * (double)6.0F, d4, d5 + this.getRandom().nextGaussian() * (double)6.0F) {
                        protected void onHitEntity(EntityHitResult p_213868_1_) {
                           C843285.setAngryProjectile(p_213868_1_, this);
                           super.onHitEntity(p_213868_1_);
                           if (!this.level().isClientSide) {
                              LightningBolt li = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level());
                              li.setPos(this.getX(), this.getY(), this.getZ());
                              this.level().addFreshEntity(li);
                              Entity entity = p_213868_1_.getEntity();
                              if (!entity.fireImmune()) {
                                 Entity entity1 = this.getOwner();
                                 int i = entity.getRemainingFireTicks();
                                 entity.setSecondsOnFire(5);
                                 boolean flag = true;
                                 flag = entity.hurt(this.level().damageSources().fireball(this, entity1), 5.0F);
                                 if (!flag) {
                                    entity.setRemainingFireTicks(i);
                                 } else if (entity1 instanceof LivingEntity) {
                                    this.doEnchantDamageEffects((LivingEntity)entity1, entity);
                                 }
                              }
                           }

                        }

                        protected void onHitBlock(BlockHitResult p_230299_1_) {
                           super.onHitBlock(p_230299_1_);
                           if (!this.level().isClientSide) {
                              LightningBolt li = new LightningBolt(EntityType.LIGHTNING_BOLT, this.level());
                              li.setPos(this.getX(), this.getY(), this.getZ());
                              this.level().addFreshEntity(li);
                           }

                        }
                     };
                     entitywitherskull4.setPos(this.getX(), this.getY() + (double)1.5F, this.getZ());
                     this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.SKELETON_SHOOT, this.getSoundSource(), 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
                     this.level().addFreshEntity(entitywitherskull4);
                  }
            }
         }
      }

   }

   private void setArmor(boolean c) {
      this.entityData.set(Armor, c);
   }

   private boolean isArmor() {
      return (Boolean)this.entityData.get(Armor);
   }

   public boolean hurt(DamageSource damagesource, float damagevalue) {
      if (damagesource.getEntity() == this) {
         return false;
      } else {
         if (damagevalue > this.getMaxHealth()) {
            damagevalue = this.getMaxHealth();
         }

         if (this.isArmor()) {
            Entity e = damagesource.getEntity();
            if (e instanceof LivingEntity) {
               double x = e.getX() - this.getX();
               double y = e.getY() - this.getY();
               double z = e.getZ() - this.getZ();
               double abx = 0.2;
               double dx = x * (double)damagevalue * abx;
               dx = dx > (double)2.0F ? (double)2.0F : (dx < (double)-2.0F ? (double)-2.0F : dx);
               double dy = y * (double)damagevalue * abx;
               dy = dy > (double)2.0F ? (double)2.0F : (dy < (double)-2.0F ? (double)-2.0F : dy);
               double dz = x * (double)damagevalue * abx;
               dz = dz > (double)2.0F ? (double)2.0F : (dz < (double)-2.0F ? (double)-2.0F : dz);
               if (y > 0.3) {
                  e.setDeltaMovement(dx, dy, dz);
               } else {
                  e.setDeltaMovement(dx, (double)1.0F, dz);
               }

               return false;
            }
         }

         return super.hurt(damagesource, damagevalue);
      }
   }

   protected void dropXP(int xp) {
      if (!this.level().isClientSide) {
         while(xp > 0) {
            int i = ExperienceOrb.getExperienceValue(xp);
            xp -= i;
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), i));
         }
      }

   }

   protected void spawnAtLocation(int count) {
      if (!this.level().isClientSide) {
         for(; count > 0; --count) {
            switch (this.rand.nextInt(13)) {
               case 0:
                  this.spawnAtLocation(Items.NETHER_STAR, this.rand.nextInt(5));
                  break;
               case 1:
                  this.spawnAtLocation(Items.FIRE_CHARGE, this.rand.nextInt(5));
                  break;
               case 2:
                  this.spawnAtLocation(Items.DRAGON_BREATH, this.rand.nextInt(5));
                  break;
               case 3:
                  this.spawnAtLocation(Items.BLAZE_POWDER, this.rand.nextInt(5));
                  break;
               case 4:
                  this.spawnAtLocation(Items.MAGMA_CREAM, this.rand.nextInt(5));
                  break;
               case 5:
                  this.spawnAtLocation(Items.GOLDEN_APPLE, this.rand.nextInt(5));
                  break;
               case 6:
                  this.spawnAtLocation(Items.ENDER_EYE, this.rand.nextInt(5));
                  break;
               case 7:
                  this.spawnAtLocation(Items.EMERALD, this.rand.nextInt(5));
                  break;
               case 8:
                  this.spawnAtLocation(Items.IRON_INGOT, this.rand.nextInt(5));
                  break;
               case 9:
                  this.spawnAtLocation(Items.DIAMOND, this.rand.nextInt(5));
                  break;
               case 10:
                  this.spawnAtLocation((ItemLike)C843086.betterDiamond.get(), this.rand.nextInt(5));
                  break;
               case 11:
                  this.spawnAtLocation((ItemLike)C843086.upperDiamond.get(), this.rand.nextInt(4));
                  break;
               case 12:
                  this.spawnAtLocation((ItemLike)C843086.resistance.get(), this.rand.nextInt(4));
            }
         }
      }

   }

   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)128.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)40.0F).add(Attributes.ARMOR, (double)4.0F);
   }

   public MobType getMobType() {
      return MobType.UNDEAD;
   }

   protected boolean canBeRidden(Entity entityIn) {
      return false;
   }

   public boolean isNonBoss() {
      return false;
   }

   protected void endPhase() {
      if (this.getEntityTypeInt() == 1) {
         ++this.deathTick;
         this.setNoGravity(true);
         this.setDeltaMovement(this.getDeltaMovement().x, 0.1, this.getDeltaMovement().z);
         if (this.deathTick == 1) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_OVERPOWERED_DEATH.get(), this.getSoundSource(), 0.4F, 1.0F);
         }

         if (this.deathTick > 180) {
            this.dropXP(500);
            this.spawnAtLocation(5);
            float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 4.0F;
            float f3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + (double)2.0F + (double)f2, this.getZ() + (double)f3, (double)0.0F, (double)0.0F, (double)0.0F);
         }

         if (this.deathTick > 200) {
            if (!this.level().isClientSide) {
               List list3333 = this.level().getEntities(this, this.getBoundingBox().inflate((double)100.0F, (double)100.0F, (double)100.0F));
               if (list3333 != null && !list3333.isEmpty()) {
                  for(int i1 = 0; i1 < list3333.size(); ++i1) {
                     Entity entity = (Entity)list3333.get(i1);
                     if (entity instanceof LivingEntity) {
                        LivingEntity entity2 = (LivingEntity)entity;
                        boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level(), this);
                        entity2.level().explode((Entity)null, entity2.getX(), entity2.getY(), entity2.getZ(), this.explosionPower, flag, ExplosionInteraction.TNT);
                     }
                  }
               }
            }

            this.setOut(RemovalReason.DISCARDED);
         }
      } else if (this.getEntityTypeInt() == 2) {
         ++this.deathTick;
         this.setNoGravity(true);
         this.setDeltaMovement(this.getDeltaMovement().x, 0.1, this.getDeltaMovement().z);
         if (this.deathTick == 1) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_OVERPOWERED_DEATH.get(), this.getSoundSource(), 0.4F, 1.0F);
         }

         if (this.deathTick > 180) {
            this.dropXP(500);
            this.spawnAtLocation(5);
            float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 4.0F;
            float f3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + (double)2.0F + (double)f2, this.getZ() + (double)f3, (double)0.0F, (double)0.0F, (double)0.0F);
         }

         if (this.deathTick > 200) {
            if (!this.level().isClientSide) {
               List list3333 = this.level().getEntities(this, this.getBoundingBox().inflate((double)100.0F, (double)100.0F, (double)100.0F));
               if (list3333 != null && !list3333.isEmpty()) {
                  for(int i1 = 0; i1 < list3333.size(); ++i1) {
                     Entity entity = (Entity)list3333.get(i1);
                     if (entity instanceof LivingEntity) {
                        LivingEntity entity2 = (LivingEntity)entity;
                        entity2.addEffect(new MobEffectInstance(MobEffects.WITHER, 1000, 5));
                     }
                  }
               }
            }

            this.setRemoved(RemovalReason.DISCARDED);
         }
      } else if (this.getEntityTypeInt() == 3) {
         ++this.deathTick;
         this.setNoGravity(true);
         this.setDeltaMovement(this.getDeltaMovement().x, 0.1, this.getDeltaMovement().z);
         if (this.deathTick == 1) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_OVERPOWERED_DEATH.get(), this.getSoundSource(), 0.4F, 1.0F);
         }

         if (this.deathTick > 180) {
            this.dropXP(500);
            this.spawnAtLocation(5);
            float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 4.0F;
            float f3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + (double)2.0F + (double)f2, this.getZ() + (double)f3, (double)0.0F, (double)0.0F, (double)0.0F);
         }

         if (this.deathTick > 200) {
            if (!this.level().isClientSide) {
               List list3333 = this.level().getEntities(this, this.getBoundingBox().inflate((double)100.0F, (double)100.0F, (double)100.0F));
               if (list3333 != null && !list3333.isEmpty()) {
                  for(int i1 = 0; i1 < list3333.size(); ++i1) {
                     Entity entity = (Entity)list3333.get(i1);
                     if (entity instanceof LivingEntity) {
                        LivingEntity entity2 = (LivingEntity)entity;
                        entity2.addEffect(new MobEffectInstance((MobEffect)C843086.UNKNOWNDAMAGE.get(), 100, 1));
                     }
                  }
               }
            }

            this.setRemoved(RemovalReason.DISCARDED);
         }
      } else {
         ++this.deathTick;
         this.setNoGravity(true);
         this.setDeltaMovement(this.getDeltaMovement().x, 0.1, this.getDeltaMovement().z);
         if (this.deathTick == 1) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)C843086.SE_OVERPOWERED_DEATH.get(), this.getSoundSource(), 0.4F, 1.0F);
         }

         if (this.deathTick > 180) {
            this.dropXP(500);
            this.spawnAtLocation(5);
            float f = (this.rand.nextFloat() - 0.5F) * 8.0F;
            float f2 = (this.rand.nextFloat() - 0.5F) * 4.0F;
            float f3 = (this.rand.nextFloat() - 0.5F) * 8.0F;
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + (double)f, this.getY() + (double)2.0F + (double)f2, this.getZ() + (double)f3, (double)0.0F, (double)0.0F, (double)0.0F);
         }

         if (this.deathTick > 200) {
            this.setRemoved(RemovalReason.DISCARDED);
         }
      }

   }

   static {
      Type = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.INT);
      Armor = SynchedEntityData.defineId(C846851.class, EntityDataSerializers.BOOLEAN);
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable Entity p_apply_1_) {
            boolean f = p_apply_1_ instanceof Player && (!((Player)p_apply_1_).isCreative() && !((Player)p_apply_1_).isSpectator() || C842411.m_692351_());
            return f || p_apply_1_ instanceof LivingEntity && ((LivingEntity)p_apply_1_).getMobType() != MobType.UNDEAD && ((LivingEntity)p_apply_1_).attackable();
         }
      };
   }
}


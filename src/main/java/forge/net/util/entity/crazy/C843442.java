package net.madness.entity.crazy;

import com.google.common.base.Predicate;
import com.mojang.authlib.GameProfile;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.madness.entity.C843285;
import net.madness.entity.ai.object.C848610;
import net.madness.event.event_entity.C842411;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public class C843442 extends C843285 implements RangedAttackMob {
   private static final EntityDataAccessor SWINGING_ARMS;
   private static final EntityDataAccessor FIRST_HEAD_TARGET;
   private static final EntityDataAccessor SECOND_HEAD_TARGET;
   private static final EntityDataAccessor THIRD_HEAD_TARGET;
   private static final EntityDataAccessor[] HEAD_TARGETS;
   private final float[] xRotationHeads = new float[2];
   private final float[] yRotationHeads = new float[2];
   private final float[] xRotOHeads = new float[2];
   private final float[] yRotOHeads = new float[2];
   private final int[] nextHeadUpdate = new int[2];
   private final int[] idleHeadUpdates = new int[2];
   private final RangedAttackGoal aiArrowAttack = new RangedAttackGoal(this, (double)1.0F, 20, 30.0F);
   private final MeleeAttackGoal aiAttackOnCollide = new MeleeAttackGoal(this, 0.2, false) {
      public void stop() {
         super.stop();
         C843442.this.setSwingingArms(false);
      }

      public void start() {
         super.start();
         C843442.this.setSwingingArms(true);
      }
   };
   private int ai_id = 0;
   private int livingTime;
   private GameProfile fakeProfile;
   private static final Predicate NOT_UNDEAD;
   private static final TargetingConditions TARGETING_CONDITIONS;

   public C843442(EntityType that, Level worldIn) {
      super(that, worldIn);
      this.setSize(0.6F, 1.8F);
      this.xpReward = 150;
      this.setCombatTask();
      this.FirstPhase();
   }

   public C848610 enemytype() {
      return C848610.CRAZY_HUMAN;
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, (double)1.0F, 1));
      this.goalSelector.addGoal(5, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, 0, false, false, NOT_UNDEAD));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(FIRST_HEAD_TARGET, 0);
      this.entityData.define(SECOND_HEAD_TARGET, 0);
      this.entityData.define(THIRD_HEAD_TARGET, 0);
      this.entityData.define(SWINGING_ARMS, false);
   }

   protected SoundEvent getAmbientSound() {
      return SoundEvents.PLAYER_BREATH;
   }

   protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
      return SoundEvents.PLAYER_HURT;
   }

   public SoundEvent getDeathSound() {
      return SoundEvents.PLAYER_DEATH;
   }

   private float getMovementSpeed() {
      return (float)this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue();
   }

   private void FirstPhase() {
      ItemStack itemstack = Items.BOW.getDefaultInstance();
      this.setItemInHand(InteractionHand.MAIN_HAND, itemstack);
   }

   private float getHorizontalDistanceSqr(Vec3 v) {
      return (float)Math.sqrt(v.x * v.x + v.z * v.z);
   }

   public void sendFakePlayerToTab(ServerPlayer receiver, MinecraftServer server) {
      ServerLevel level = receiver.serverLevel();
      ServerPlayer fakePlayer = new ServerPlayer(server, level, this.fakeProfile);
      fakePlayer.allowsListing();
      fakePlayer.setGameMode(GameType.SURVIVAL);
      ClientboundPlayerInfoUpdatePacket packet = new ClientboundPlayerInfoUpdatePacket(EnumSet.of(Action.ADD_PLAYER, Action.UPDATE_GAME_MODE, Action.UPDATE_DISPLAY_NAME, Action.UPDATE_LATENCY, Action.UPDATE_LISTED), List.of(new ServerPlayer(receiver.server, receiver.serverLevel(), this.fakeProfile)));
      receiver.connection.send(packet);
   }

   public void remove(Entity.RemovalReason r) {
      if (!C842411.m_692351_()) {
         ServerLevel server = (ServerLevel)this.level();

         for(ServerPlayer player : server.players()) {
            ClientboundPlayerInfoRemovePacket removePacket = new ClientboundPlayerInfoRemovePacket(List.of(this.uuid));
            player.connection.send(removePacket);
            player.sendSystemMessage(Component.translatable("multiplayer.player.left", new Object[]{this.getName().getString()}).withStyle(ChatFormatting.YELLOW));
         }

         super.remove(r);
      }

   }

   public void aiStep() {
      if (!this.level().isClientSide) {
      }

      if (this.livingTime > 1000) {
         this.setOut(RemovalReason.DISCARDED);
      }

      if (!this.isNoAi()) {
         this.setCombatTask();
         if (this.getAttackTarget() != null) {
            if (this.getAttackTarget() instanceof Player) {
               ItemStack itemstack = this.getAttackTarget().getMainHandItem();
               if (!this.level().isClientSide) {
               }

               if (itemstack != null) {
                  this.setItemInHand(InteractionHand.MAIN_HAND, itemstack);
               }
            }

            if (!(this.getAttackTarget() instanceof Player)) {
               ItemStack itemstack = this.getAttackTarget().getMainHandItem();
               if (!this.level().isClientSide) {
               }

               if (itemstack != null && itemstack != Items.AIR.getDefaultInstance()) {
                  this.setItemInHand(InteractionHand.MAIN_HAND, itemstack);
               }
            }
         }

         if (this.getAttackTarget() != null) {
            double Armor = this.getAttackTarget().getAttribute(Attributes.ARMOR).getBaseValue();
            this.getAttribute(Attributes.ARMOR).setBaseValue(Armor);
            if (this.getAttackTarget() instanceof Monster) {
               double Attack = this.getAttackTarget().getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue();
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Attack);
            }

            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getAttackTarget().getAttribute(Attributes.MAX_HEALTH).getValue());
            this.setCustomName(this.getAttackTarget().getName());
            if (!this.hasLineOfSight(this.getAttackTarget()) && this.rand.nextInt(50) == 0) {
               PrimedTnt tnt = new PrimedTnt(EntityType.TNT, this.level());
               tnt.setPos(this.getX(), this.getY(), this.getZ());
               Vec3 vec3 = this.getViewVector(1.0F);
               double dx = vec3.x * this.rand.nextDouble() * (double)2.0F;
               double dy = (double)this.getEyeHeight() + vec3.y;
               double dz = vec3.z * this.rand.nextDouble() * (double)2.0F;
               int y = Mth.floor(this.getY() + dy);
               int x = Mth.floor(this.getX() + dx);
               int z = Mth.floor(this.getZ() + dz);
               double dx1 = (double)x - this.getX();
               double dy1 = (double)y - this.getY();
               double dz1 = (double)z - this.getZ();
               tnt.setDeltaMovement(dx1, dy1 * 0.07, dz1);
               this.level().addFreshEntity(tnt);
            }
         }

         if (this.ai_id == 0) {
            if (this.getMovementSpeed() < 3.2F) {
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.8);
            }

            if (this.tickCount % 300 == 0) {
               this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.8);
            }
         } else {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3);
         }

         if (this.getAttackTarget() != null && this.rand.nextInt(50) > 10) {
            this.getNavigation().moveTo(this.getAttackTarget(), (double)0.5F);
         }

         if (this.getAttackTarget() != null && this.distanceToSqr(this.getAttackTarget()) < (double)100.0F && Math.abs(this.getY() - this.getAttackTarget().getY()) <= (double)20.0F) {
            double d0 = this.getAttackTarget().getX() - this.getX();
            double d2 = this.getAttackTarget().getZ() - this.getZ();
            double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
            int d4 = (int)d3 / 2 + 1;
            if (this.distanceToSqr(this.getAttackTarget()) > (double)10.0F && this.tickCount % (d4 * 200 / 4) == 0) {
               this.throwPotion();
            }
         } else if (this.getAttackTarget() != null) {
            double d0 = this.getAttackTarget().getX() - this.getX();
            double d2 = this.getAttackTarget().getZ() - this.getZ();
            double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
            int d4 = (int)d3 / 2 + 1;
            if (d4 > 0 && this.tickCount % Math.max(1, 600 / d4) == 0) {
               this.throwEnderPearl();
            }

            if (this.tickCount % 1000 == 0) {
               this.throwPotion();
            }
         }

         double DamagedHealth = (double)(this.getMaxHealth() - this.getHealth());
         if (DamagedHealth > (double)0.0F && (double)this.tickCount % ((double)this.getMaxHealth() * (double)10.0F / DamagedHealth) == (double)0.0F) {
            this.throwPotionToMe();
         }

         if (!this.level().isClientSide) {
            boolean ItemDrop = true;
            if (!this.getTags().contains("CastleMob") && this.getAttackTarget() != null) {
               if (this.getAttackTarget().getY() < this.getY() && this.getY() > (double)-64.0F && this.tickCount % 10 == 0) {
                  BlockPos blockpos = new BlockPos((int)this.getX(), (int)this.getY() - 1, (int)this.getZ());
                  BlockPos blockpos2 = new BlockPos((int)this.getX(), (int)this.getY() - 2, (int)this.getZ());
                  this.level().setBlockAndUpdate(blockpos, Blocks.AIR.defaultBlockState());
                  this.level().setBlockAndUpdate(blockpos2, Blocks.AIR.defaultBlockState());
               } else if (this.getAttackTarget().getY() > this.getY() + (double)1.0F && this.getY() <= (double)this.level().getMaxBuildHeight()) {
                  this.setDeltaMovement(this.getDeltaMovement().x, (double)0.5F, this.getDeltaMovement().z);
                  BlockPos blockpos = new BlockPos((int)this.getX(), (int)this.getY() - 1, (int)this.getZ());
                  this.level().setBlockAndUpdate(blockpos, Blocks.COBBLESTONE.defaultBlockState());
               } else if (this.getDeltaMovement().x <= (double)0.0F && this.getDeltaMovement().z <= (double)0.0F) {
                  int i1 = Mth.floor(this.getY());
                  int l1 = Mth.floor(this.getX());
                  int i2 = Mth.floor(this.getZ());
                  boolean flag = true;

                  for(int k2 = -1; k2 <= 1; ++k2) {
                     for(int l2 = -1; l2 <= 1; ++l2) {
                        for(int j = 0; j <= 3; ++j) {
                           int i3 = l1 + k2;
                           int k = i1 + j;
                           int l = i2 + l2;
                           BlockPos blockpos = new BlockPos(i3, k, l);
                           BlockState iblockstate = this.level().getBlockState(blockpos);
                           Block block = iblockstate.getBlock();
                           if (!this.level().isEmptyBlock(blockpos) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                              flag = this.level().destroyBlock(blockpos, ItemDrop) || flag;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (this.ai_id == 1) {
            Vec3 vector3d = this.getDeltaMovement().multiply((double)1.0F, 0.6, (double)1.0F);
            if (!this.level().isClientSide && this.getWatchedTargetId(0) > 0) {
               Entity entity = this.level().getEntity(this.getWatchedTargetId(0));
               if (entity != null) {
                  double d0 = vector3d.y;
                  if (this.getY() < entity.getY() || this.getY() < entity.getY() + (double)5.0F) {
                     d0 = Math.max((double)0.0F, d0);
                     d0 += 0.3 - d0 * (double)0.6F;
                  }

                  vector3d = new Vec3(vector3d.x, d0, vector3d.z);
                  Vec3 vector3d1 = new Vec3(entity.getX() - this.getX(), (double)0.0F, entity.getZ() - this.getZ());
                  if ((double)this.getHorizontalDistanceSqr(vector3d1) > (double)9.0F) {
                     Vec3 vector3d2 = vector3d1.normalize();
                     vector3d = vector3d.add(vector3d2.x * 0.3 - vector3d.x * 0.6, (double)0.0F, vector3d2.z * 0.3 - vector3d.z * 0.6);
                  }
               }
            }

            this.setDeltaMovement(vector3d);
            if ((double)this.getHorizontalDistanceSqr(vector3d) > 0.05) {
               this.setYRot((float)Mth.atan2(vector3d.z, vector3d.x) * (180F / (float)Math.PI) - 90.0F);
            }
         }
      }

      super.aiStep();

      for(int i = 0; i < 2; ++i) {
         this.yRotOHeads[i] = this.yRotationHeads[i];
         this.xRotOHeads[i] = this.xRotationHeads[i];
      }

      for(int j = 0; j < 2; ++j) {
         int k = this.getWatchedTargetId(j + 1);
         Entity entity1 = null;
         if (k > 0) {
            entity1 = this.level().getEntity(k);
         }

         if (entity1 != null) {
            double d9 = this.getHeadX(j + 1);
            double d1 = this.getHeadY(j + 1);
            double d3 = this.getHeadZ(j + 1);
            double d4 = entity1.getX() - d9;
            double d5 = entity1.getEyeY() - d1;
            double d6 = entity1.getZ() - d3;
            double d7 = (double)Mth.sqrt((float)(d4 * d4 + d6 * d6));
            float f = (float)(Mth.atan2(d6, d4) * (double)(180F / (float)Math.PI)) - 90.0F;
            float f1 = (float)(-(Mth.atan2(d5, d7) * (double)(180F / (float)Math.PI)));
            this.xRotationHeads[j] = this.rotlerp(this.xRotationHeads[j], f1, 40.0F);
            this.yRotationHeads[j] = this.rotlerp(this.yRotationHeads[j], f, 10.0F);
         } else {
            this.yRotationHeads[j] = this.rotlerp(this.yRotationHeads[j], this.yBodyRot, 10.0F);
         }
      }

   }

   protected void customServerAiStep() {
      if (this.tickCount == 1) {
         this.fakeProfile = new GameProfile(this.uuid, this.getName().getString());
         ServerLevel server = (ServerLevel)this.level();

         for(ServerPlayer player : server.players()) {
            this.sendFakePlayerToTab(player, server.getServer());
            player.sendSystemMessage(Component.translatable("multiplayer.player.joined", new Object[]{this.getName().getString()}).withStyle(ChatFormatting.YELLOW));
         }
      }

      super.customServerAiStep();
      if (this.getAttackTarget() == null && this.getRandom().nextInt(10) == 0 && this.level().getServer() != null && this.level().getServer().getPlayerList() != null) {
         List list = this.level().getServer().getPlayerList().getPlayers();
         if (list != null && !list.isEmpty()) {
            int ran = this.rand.nextInt(list.size());
            Entity entity = (Entity)list.get(ran);
            if (entity instanceof Player && !((Player)entity).getAbilities().instabuild) {
               this.setAttackTarget((Player)entity);
               this.setLastHurtByMob((Player)entity);
            }
         }
      }

      for(int i = 1; i < 3; ++i) {
         if (this.tickCount >= this.nextHeadUpdate[i - 1]) {
            this.nextHeadUpdate[i - 1] = this.tickCount + 10 + this.rand.nextInt(10);
            if (this.level().getDifficulty() == Difficulty.NORMAL || this.level().getDifficulty() == Difficulty.HARD) {
               int j3 = i - 1;
               int k3 = this.idleHeadUpdates[i - 1];
               this.idleHeadUpdates[j3] = this.idleHeadUpdates[i - 1] + 1;
               if (k3 > 15) {
                  float f = 10.0F;
                  float f1 = 5.0F;
                  double d0 = Mth.nextDouble(this.random, this.getX() - (double)10.0F, this.getX() + (double)10.0F);
                  double d1 = Mth.nextDouble(this.random, this.getY() - (double)5.0F, this.getY() + (double)5.0F);
                  double d2 = Mth.nextDouble(this.random, this.getZ() - (double)10.0F, this.getZ() + (double)10.0F);
                  this.idleHeadUpdates[i - 1] = 0;
               }
            }

            int k1 = this.getWatchedTargetId(i);
            if (k1 > 0) {
               Entity entity = this.level().getEntity(k1);
               if (entity != null && entity.isAlive() && !(this.distanceToSqr(entity) > (double)900.0F) && this.hasLineOfSight(entity)) {
                  if (entity instanceof Player && ((Player)entity).getAbilities().invulnerable) {
                     this.updateWatchedTargetId(i, 0);
                  } else {
                     this.performRangedAttack((LivingEntity)entity, (float)(i + 1));
                     this.nextHeadUpdate[i - 1] = this.tickCount + 40 + this.rand.nextInt(20);
                     this.idleHeadUpdates[i - 1] = 0;
                  }
               } else {
                  this.updateWatchedTargetId(i, 0);
               }
            } else {
               List<LivingEntity> list = this.level().getNearbyEntities(LivingEntity.class, TARGETING_CONDITIONS, this, this.getBoundingBox().inflate((double)20.0F, (double)8.0F, (double)20.0F));

               for(int j2 = 0; j2 < 10 && !list.isEmpty(); ++j2) {
                  LivingEntity livingentity = (LivingEntity)list.get(this.rand.nextInt(list.size()));
                  if (livingentity != this && livingentity.isAlive() && this.hasLineOfSight(livingentity)) {
                     if (livingentity instanceof Player) {
                        if (!((Player)livingentity).getAbilities().invulnerable) {
                           this.updateWatchedTargetId(i, livingentity.getId());
                        }
                     } else {
                        this.updateWatchedTargetId(i, livingentity.getId());
                     }
                     break;
                  }

                  list.remove(livingentity);
               }
            }
         }
      }

      if (this.getTarget() != null) {
         this.updateWatchedTargetId(0, this.getTarget().getId());
      } else {
         this.updateWatchedTargetId(0, 0);
      }

      if (this.tickCount % 20 == 0) {
         this.heal(1.0F);
      }

   }

   private void throwPotion() {
      if (!this.level().isClientSide && this.getAttackTarget() != null) {
         Potion potiontype = Potions.HARMING;
         if (this.getAttackTarget().getMobType().equals(MobType.UNDEAD)) {
            potiontype = Potions.HEALING;
         }

         if (!this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && this.tickCount % 100 == 0) {
            potiontype = Potions.STRONG_HARMING;
         }

         if (this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && this.tickCount % 100 == 0) {
            potiontype = Potions.STRONG_HEALING;
         }

         if (!(this.getAttackTarget() instanceof Spider) && !(this.getAttackTarget() instanceof CaveSpider) && !this.getAttackTarget().getMobType().equals(MobType.UNDEAD) && !this.getAttackTarget().hasEffect(MobEffects.POISON) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_POISON;
         }

         if (!this.getAttackTarget().hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_SLOWNESS;
         }

         if (!this.getAttackTarget().hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && this.getRandom().nextInt(50) == 0) {
            potiontype = Potions.LONG_WEAKNESS;
         }

         ThrownPotion entityarrow = new ThrownPotion(this.level(), this);
         entityarrow.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potiontype));
         entityarrow.setXRot(entityarrow.getXRot() - 20.0F);
         double d0 = this.getAttackTarget().getX() - this.getX();
         double d1 = this.getAttackTarget().getY() - entityarrow.getY();
         double d2 = this.getAttackTarget().getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         entityarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.WITCH_THROW, 1.0F, 10.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(entityarrow);
      }

   }

   private void throwPotionToMe() {
      if (!this.level().isClientSide) {
         Potion potiontype = Potions.HEALING;
         ThrownPotion entityarrow = new ThrownPotion(this.level(), this);
         entityarrow.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potiontype));
         entityarrow.setXRot(entityarrow.getXRot() - 90.0F);
         double d0 = this.getX() - this.getX();
         double d1 = this.getY() + (double)0.4F - entityarrow.getY();
         double d2 = this.getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         entityarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.WITCH_THROW, 1.0F, 10.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(entityarrow);
      }

   }

   private void throwEnderPearl() {
      if (!this.level().isClientSide) {
         ThrownEnderpearl entityarrow = new ThrownEnderpearl(this.level(), this) {
         };
         double d0 = this.getAttackTarget().getX() - this.getX();
         double d1 = this.getAttackTarget().getY() - entityarrow.getY();
         double d2 = this.getAttackTarget().getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         entityarrow.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.SHULKER_TELEPORT, 1.0F, 10.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(entityarrow);
      }

   }

   private float rotlerp(float p_82204_1_, float p_82204_2_, float p_82204_3_) {
      float f = Mth.wrapDegrees(p_82204_2_ - p_82204_1_);
      if (f > p_82204_3_) {
         f = p_82204_3_;
      }

      if (f < -p_82204_3_) {
         f = -p_82204_3_;
      }

      return p_82204_1_ + f;
   }

   private double getHeadX(int p_82214_1_) {
      if (p_82214_1_ <= 0) {
         return this.getX();
      } else {
         float f = (this.yRotO + (float)(180 * (p_82214_1_ - 1))) * ((float)Math.PI / 180F);
         float f1 = Mth.cos(f);
         return this.getX() + (double)f1 * 1.3;
      }
   }

   private double getHeadY(int p_82208_1_) {
      return p_82208_1_ <= 0 ? this.getY() + (double)3.0F : this.getY() + 2.2;
   }

   private double getHeadZ(int p_82213_1_) {
      if (p_82213_1_ <= 0) {
         return this.getZ();
      } else {
         float f = (this.yBodyRot + (float)(180 * (p_82213_1_ - 1))) * ((float)Math.PI / 180F);
         float f1 = Mth.sin(f);
         return this.getZ() + (double)f1 * 1.3;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public float getHeadYRotation(int p_82207_1_) {
      return this.yRotationHeads[p_82207_1_];
   }

   @OnlyIn(Dist.CLIENT)
   public float getHeadXRotation(int p_82210_1_) {
      return this.xRotationHeads[p_82210_1_];
   }

   public int getWatchedTargetId(int head) {
      return (Integer)this.entityData.get(HEAD_TARGETS[head]);
   }

   public void updateWatchedTargetId(int targetOffset, int newId) {
      this.entityData.set(HEAD_TARGETS[targetOffset], newId);
   }

   public void setCombatTask() {
      if (!this.level().isClientSide) {
         this.goalSelector.removeGoal(this.aiAttackOnCollide);
         this.goalSelector.removeGoal(this.aiArrowAttack);
         ItemStack itemstack = this.getMainHandItem();
         if (!this.level().isClientSide) {
         }

         if (itemstack.getItem() instanceof BowItem) {
            int i = 20;
            if (this.level().getDifficulty() != Difficulty.HARD) {
               i = 40;
            }

            if (!this.level().isClientSide) {
            }

            this.goalSelector.addGoal(1, this.aiArrowAttack);
            this.ai_id = 1;
         } else {
            if (!this.level().isClientSide) {
            }

            this.goalSelector.addGoal(1, this.aiAttackOnCollide);
            this.ai_id = 0;
         }
      }

   }

   public void performRangedAttack(LivingEntity p_82196_1_, float p_82196_2_) {
      if (this.ai_id == 1) {
         Arrow abstractarrowentity = this.getArrow();
         double d0 = p_82196_1_.getX() - this.getX();
         double d1 = p_82196_1_.getY(0.3333333333333333) - abstractarrowentity.getY();
         double d2 = p_82196_1_.getZ() - this.getZ();
         double d3 = (double)Mth.sqrt((float)(d0 * d0 + d2 * d2));
         abstractarrowentity.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
         this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
         this.level().addFreshEntity(abstractarrowentity);
      }

   }

   public boolean hurt(DamageSource damagesource, float damagevalue) {
      Entity e = damagesource.getEntity();
      if (!damagesource.is(DamageTypes.FALL) && !damagesource.is(DamageTypes.EXPLOSION)) {
         if (e instanceof LivingEntity && !(e instanceof C843442)) {
            this.setAttackTarget((LivingEntity)e);
            this.setRevengeTarget((LivingEntity)e);
         }

         boolean f = super.hurt(damagesource, damagevalue);
         if (f && this.getHealth() <= 0.0F && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.sendSystemMessage(damagesource.getLocalizedDeathMessage(this));
         }

         return f;
      } else {
         return super.hurt(damagesource, 0.1F);
      }
   }

   public void setInWeb() {
   }

   protected void dropCustomDeathLoot(DamageSource p_213333_1_, int p_213333_2_, boolean p_213333_3_) {
      super.dropCustomDeathLoot(p_213333_1_, p_213333_2_, p_213333_3_);
      if (!this.level().isClientSide && this.livingTime < 20 && this.getAttackTarget() instanceof Player) {
         for(int count = 35; count >= 0; --count) {
            ItemStack item = ((Player)this.getAttackTarget()).getInventory().getItem(count);
            if (item != null) {
               this.spawnAtLocation(item.getItem(), this.rand.nextInt(2));
            }
         }
      }

   }

   public static boolean checkAnyLightMonsterSpawnRules2(EntityType p_219020_, LevelAccessor p_219021_, MobSpawnType p_219022_, BlockPos p_219023_, RandomSource p_219024_) {
      if (p_219022_ == MobSpawnType.CHUNK_GENERATION) {
         return p_219021_.getBlockState(p_219023_.below()).isSolid();
      } else {
         if (p_219021_ instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)p_219021_;
            if ((serverLevel.dimension() == Level.NETHER || serverLevel.dimension() == Level.END) && serverLevel.getRandom().nextInt(20) != 0) {
               return false;
            }
         }

         return p_219021_.getDifficulty() != Difficulty.PEACEFUL && checkMobSpawnRules(p_219020_, p_219021_, p_219022_, p_219023_, p_219024_);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, (double)640.0F).add(Attributes.MOVEMENT_SPEED, (double)0.6F).add(Attributes.FOLLOW_RANGE, (double)80.0F).add(Attributes.ARMOR, (double)4.0F);
   }

   protected boolean canBeRidden(Entity entityIn) {
      return false;
   }

   public boolean isNonBoss() {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   public boolean isSwingingArms() {
      return (Boolean)this.entityData.get(SWINGING_ARMS);
   }

   public void setSwingingArms(boolean swingingArms) {
      this.entityData.set(SWINGING_ARMS, swingingArms);
   }

   static {
      SWINGING_ARMS = SynchedEntityData.defineId(C843442.class, EntityDataSerializers.BOOLEAN);
      FIRST_HEAD_TARGET = SynchedEntityData.defineId(C843442.class, EntityDataSerializers.INT);
      SECOND_HEAD_TARGET = SynchedEntityData.defineId(C843442.class, EntityDataSerializers.INT);
      THIRD_HEAD_TARGET = SynchedEntityData.defineId(C843442.class, EntityDataSerializers.INT);
      HEAD_TARGETS = new EntityDataAccessor[]{FIRST_HEAD_TARGET, SECOND_HEAD_TARGET, THIRD_HEAD_TARGET};
      NOT_UNDEAD = new Predicate() {
         public boolean apply(@Nullable LivingEntity p_apply_1_) {
            return p_apply_1_ instanceof LivingEntity && p_apply_1_.attackable();
         }
      };
      TARGETING_CONDITIONS = TargetingConditions.forCombat().range((double)20.0F).selector(NOT_UNDEAD);
   }
}


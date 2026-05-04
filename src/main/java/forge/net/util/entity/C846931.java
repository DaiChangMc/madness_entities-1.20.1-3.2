package net.madness.entity;

import com.mojang.brigadier.CommandDispatcher;
import java.io.PrintStream;
import java.lang.StackWalker.Option;
import java.util.List;
import java.util.Set;
import net.madness.entity.ai.object.C848610;
import net.madness.entity.labo.C849495;
import net.madness.entity.others.C841102;
import net.madness.entity.others.C845092;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.crazyentity.C844025;
import net.minecraft.crazyentity.C847421.C841676;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import net.minecraft.world.BossEvent.BossBarColor;
import net.minecraft.world.BossEvent.BossBarOverlay;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.loading.targets.CommonDevLaunchHandler;
import net.minecraftforge.fml.loading.targets.CommonLaunchHandler;
import net.minecraftforge.fml.loading.targets.ForgeClientUserdevLaunchHandler;

public class C846931 extends C843285 {
   private final ServerBossEvent bossInfo;
   private static final StackWalker walker;
   public boolean isKilled;

   public C846931(EntityType that, Level worldIn) {
      super(that, worldIn);
      this.bossInfo = (ServerBossEvent)(new ServerBossEvent(this.getDisplayName(), BossBarColor.PURPLE, BossBarOverlay.PROGRESS)).setDarkenScreen(true);
      this.isKilled = false;
   }

   public void kill() {
      this.isKilled = true;
      super.kill();
   }

   public boolean hurt(Entity e, DamageSource d, float a) {
      return e instanceof LivingEntity ? C841676.forceHurt(d, (LivingEntity)e, a, a) : e.hurt(d, a);
   }

   public boolean hurt(DamageSource d, float damageAmount) {
      if (d.getEntity() instanceof C841102) {
         this.isKilled = true;
      }

      boolean s = d.getEntity() != null ? C841676.isMCreator(d.getEntity()) : false;
      if (this instanceof C841102 || s) {
         int min = 6;
         int sec = 30;
         if (s) {
            min = 10;
            sec = 30;
         }

         float TimeRate = (float)this.tickCount / (20.0F * (float)sec + 1200.0F * (float)min);
         float BaseDamageReduction = 0.1F;
         float HealthRate = this.getHelPo() / this.getMaxHelPo();
         float nightDamageReducation = (1.0F - BaseDamageReduction) * 10.0F - (1.0F - BaseDamageReduction) * 10.0F / (2.0F - TimeRate - HealthRate);
         damageAmount = Math.max(0.0F, damageAmount * (100.0F - nightDamageReducation * 100.0F) * 0.01F);
      }

      return super.hurt(d, damageAmount);
   }

   public void knockback(double dx, double dy, double dz) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.knockback(dx, dy, dz);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void setPos(double dx, double dy, double dz) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.setPos(dx, dy, dz);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void setPos(Vec3 vec3) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.setPos(vec3);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   private static boolean isAllowed(Class clazz) {
      String name = clazz.getName();
      if (name.startsWith("net.madness")) {
         return true;
      } else if (!name.startsWith("jdk") && !name.startsWith("it.unimi")) {
         if (name.startsWith("java")) {
            return true;
         } else {
            boolean g = clazz == LivingEntity.class || clazz == Entity.class || clazz == Monster.class || clazz == Mob.class || clazz == Level.class || clazz == EntityTickList.class || clazz == ServerLevel.class || clazz == MinecraftServer.class || clazz == ForgeHooks.class || clazz == ItemStack.class || clazz == ServerboundUseItemOnPacket.class || clazz == PacketUtils.class || clazz == ServerPlayerGameMode.class || clazz == ServerGamePacketListenerImpl.class || clazz == TickTask.class || clazz == BlockableEventLoop.class || clazz == ReentrantBlockableEventLoop.class || clazz == Thread.class || clazz == EntityType.class || clazz == Util.class || clazz == SummonCommand.class || clazz == ClientLevel.class || clazz == CommandDispatcher.class || clazz == Minecraft.class || clazz == net.minecraft.client.main.Main.class || clazz == Commands.class || clazz.getName().startsWith("cpw.mods.modlauncher") || clazz.getName().startsWith("net.minecraft.world.level") || clazz.getName().startsWith("net.minecraft.server") || clazz.getName().startsWith("net.minecraft.network") || clazz.getName().startsWith("net.minecraftforge.network") || clazz.getName().equals("net.minecraft.world.entity.EntityType.1") || clazz == PathfinderMob.class || clazz == ClientboundAddEntityPacket.class || clazz == ServerEntity.class || clazz == ClientPacketListener.class || clazz == Block.class || clazz == ChunkMap.class || clazz == ServerChunkCache.class || clazz.getName().equals("net.minecraft.server.level.ChunkMap.TrackedEntity") || clazz.getName().equals("net.minecraft.server.level.ServerLevel.C845593") || clazz.getName().equals("net.minecraft.server.level.ServerLevel.C845593") || clazz.getName().startsWith("net.minecraft.crazyentity.") || clazz.getName().startsWith("net.minecraftforge.fml.") || clazz == PersistentEntitySectionManager.class || clazz == ClientboundBundlePacket.class || clazz == EntityStorage.class || clazz == ClientboundRemoveEntitiesPacket.class || clazz == ClientboundSetEntityMotionPacket.class || clazz == CommonDevLaunchHandler.class || clazz == MultiPlayerGameMode.class || clazz == CommonLaunchHandler.class || clazz == ForgeClientUserdevLaunchHandler.class || clazz == TeleportCommand.class || clazz == Player.class || clazz == IntegratedServer.class;
            if (!g) {
            }

            return g;
         }
      } else {
         return true;
      }
   }

   public boolean allowPrint() {
      StackTraceElement[] st = Thread.currentThread().getStackTrace();

      for(int i = 0; i < Math.min(20, st.length); ++i) {
         PrintStream var10000 = System.out;
         String var10001 = st[i].getClassName();
         var10000.println(var10001 + " " + isAllowed(st[i].getClass()));
      }

      return true;
   }

   public void setPosRaw(double dx, double dy, double dz) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.setPosRaw(dx, dy, dz);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void moveTo(double dx, double dy, double dz) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.moveTo(dx, dy, dz);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void moveTo(BlockPos pos, float f, float f1) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.moveTo(pos, f, f1);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void moveTo(double p_20108_, double p_20109_, double p_20110_, float p_20111_, float p_20112_) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.moveTo(p_20108_, p_20109_, p_20110_, p_20111_, p_20112_);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void moveTo(Vec3 p_20220_) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.moveTo(p_20220_);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void setRemoved(Entity.RemovalReason r) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            if (this instanceof C841102) {
               C844025.map.put(C844025.MANY_VIEW, false);
            }

            if (this instanceof C849495) {
               C844025.map.put(C844025.BLACK_WHITE, false);
            }

            super.setRemoved(r);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void remove(Entity.RemovalReason r) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.setRemoved(r);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public void setDeltaMovement(Vec3 de) {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            super.setDeltaMovement(de);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public Vec3 getDeltaMovement() {
      try {
         boolean shouldStop = (Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> !isAllowed(clazz)));
         if (!shouldStop) {
            return super.getDeltaMovement();
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      return new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   }

   public boolean isVisibleBar() {
      return !(this instanceof C845092) || ((C845092)this).getBossType() == 0;
   }

   public void startSeenByPlayer(ServerPlayer p_184178_1_) {
      super.startSeenByPlayer(p_184178_1_);
      if (!this.m_601939_() && this.isVisibleBar()) {
         this.bossInfo.addPlayer(p_184178_1_);
      } else {
         this.bossInfo.removePlayer(p_184178_1_);
      }

   }

   public void stopSeenByPlayer(ServerPlayer p_184203_1_) {
      super.stopSeenByPlayer(p_184203_1_);
      this.bossInfo.removePlayer(p_184203_1_);
   }

   public boolean m_601939_() {
      return false;
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (this.hasCustomName()) {
         this.bossInfo.setName(this.getDisplayName());
      }

   }

   public float getHealth() {
      return !this.isNeccessoryBoss() ? super.getHealth() : this.hep;
   }

   public void setCustomName(Component name) {
      super.setCustomName(name);
      this.bossInfo.setName(this.getDisplayName());
   }

   public void aiStep() {
      super.aiStep();
      if (!this.m_601939_()) {
         if (this.isNeccessoryBoss()) {
            this.bossInfo.setProgress(this.getHelPo() / this.getMaxHelPo());
         } else {
            this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
         }
      }

   }

   public C848610 enemytype() {
      return C848610.CRAZY_NORMAL;
   }

   protected List loadedEntityList() {
      return this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate((double)100.0F, (double)100.0F, (double)100.0F));
   }

   static {
      walker = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE));
   }
}


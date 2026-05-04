package net.minecraft.crazyentity;

import net.minecraft.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

public class C845593 implements LevelCallback {
   ServerLevel sl;

   public C845593(ServerLevel sl) {
      this.sl = sl;
   }

   public void onCreated(Entity p_143355_) {
   }

   public void onDestroyed(Entity p_143359_) {
      this.sl.getScoreboard().entityRemoved(p_143359_);
   }

   public void onTickingStart(Entity p_143363_) {
      this.sl.entityTickList.add(p_143363_);
   }

   public void onTickingEnd(Entity p_143367_) {
      this.sl.entityTickList.remove(p_143367_);
   }

   public void onTrackingStart(Entity p_143371_) {
      this.sl.getChunkSource().addEntity(p_143371_);
      if (p_143371_ instanceof ServerPlayer serverplayer) {
         this.sl.players.add(serverplayer);
         this.sl.updateSleepingPlayerList();
      }

      if (p_143371_ instanceof Mob mob) {
         if (this.sl.isUpdatingNavigations) {
            String s = "onTrackingStart called during navigation iteration";
            Util.logAndPauseIfInIde("onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration"));
         }

         this.sl.navigatingMobs.add(mob);
      }

      if (p_143371_.isMultipartEntity()) {
         for(PartEntity enderdragonpart : p_143371_.getParts()) {
            this.sl.dragonParts.put(enderdragonpart.getId(), enderdragonpart);
         }
      }

      p_143371_.updateDynamicGameEventListener(DynamicGameEventListener::m_223617_);
   }

   public void onTrackingEnd(Entity p_143375_) {
      this.sl.getChunkSource().removeEntity(p_143375_);
      if (p_143375_ instanceof ServerPlayer serverplayer) {
         this.sl.players.remove(serverplayer);
         this.sl.updateSleepingPlayerList();
      }

      if (p_143375_ instanceof Mob mob) {
         if (this.sl.isUpdatingNavigations) {
            String s = "onTrackingStart called during navigation iteration";
            Util.logAndPauseIfInIde("onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration"));
         }

         this.sl.navigatingMobs.remove(mob);
      }

      if (p_143375_.isMultipartEntity()) {
         for(PartEntity enderdragonpart : p_143375_.getParts()) {
            this.sl.dragonParts.remove(enderdragonpart.getId());
         }
      }

      p_143375_.updateDynamicGameEventListener(DynamicGameEventListener::m_223634_);
      p_143375_.onRemovedFromWorld();
      MinecraftForge.EVENT_BUS.post(new EntityLeaveLevelEvent(p_143375_, this.sl));
   }

   public void onSectionChange(Entity p_215086_) {
      p_215086_.updateDynamicGameEventListener(DynamicGameEventListener::m_223641_);
   }
}


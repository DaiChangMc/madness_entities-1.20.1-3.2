package net.madness.entity.others;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.madness.event.C843086;
import net.minecraft.core.BlockPos;
import net.minecraft.crazyentity.C840002;
import net.minecraft.crazyentity.C844901;
import net.minecraft.crazyentity.C846145;
import net.minecraft.crazyentity.C847017;
import net.minecraft.crazyentity.C847533;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

@EventBusSubscriber(
   modid = "madness",
   bus = Bus.FORGE
)
public class C845794 {
   public static Set events = new HashSet();

   @SubscribeEvent(
      priority = EventPriority.NORMAL
   )
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      C847533.register(event.getDispatcher());
   }

   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      MinecraftServer server = event.getServer();

      for(ServerLevel level : server.getAllLevels()) {
         level.setBlockAndUpdate(new BlockPos(0, -64, 0), ((Block)C843086.LABO2.get()).defaultBlockState());
      }

      try {
         ChunkMap target = server.overworld().chunkSource.chunkMap;
         Int2ObjectMap<ChunkMap.TrackedEntity> oldMap = (Int2ObjectMap)ObfuscationReflectionHelper.getPrivateValue(ChunkMap.class, target, "f_140150_");
         Int2ObjectMap<ChunkMap.TrackedEntity> newMap = new C840002();
         ObjectIterator var5 = oldMap.int2ObjectEntrySet().iterator();

         while(var5.hasNext()) {
            Int2ObjectMap.Entry<ChunkMap.TrackedEntity> e = (Int2ObjectMap.Entry)var5.next();
            newMap.put(e.getIntKey(), (ChunkMap.TrackedEntity)e.getValue());
         }

         ObfuscationReflectionHelper.setPrivateValue(ChunkMap.class, target, newMap, "f_140150_");
      } catch (Exception e) {
         e.printStackTrace();
      }

      C844901.loadBoss(1);
      C844901.loadBoss(2);
      C844901.loadBoss(3);
      C844901.loadBoss(4);
      C844901.loadBoss(5);
      C844901.loadBoss(6);
      C846145.Pos = new BlockPos(150, 255, 150);
      C846145.eListPos.clear();
      C846145.f_694338_.clear();
      if (C847017.isNotPublishOne) {
         try {
            Set<String> registeredClasses = new HashSet();
            int busID = 0;
            List allLists = null;
            EventBus eventBus = (EventBus)MinecraftForge.EVENT_BUS;
            busID = (Integer)ObfuscationReflectionHelper.getPrivateValue(EventBus.class, eventBus, "busID");
            allLists = (List)ObfuscationReflectionHelper.getPrivateValue(ListenerList.class, new ListenerList(), "allLists");
            if (allLists != null) {
               for(ListenerList list : allLists) {
                  for(IEventListener listener : list.getListeners(busID)) {
                     String desc = listener.toString();
                     if (desc.startsWith("ASM: ")) {
                        String classPart = desc.substring("ASM: ".length()).split(" ")[0];
                        if (classPart.contains("@")) {
                           classPart = classPart.substring(0, classPart.indexOf(64));
                        }

                        if (!registeredClasses.contains(classPart)) {
                           registeredClasses.add(classPart);
                           events.add(classPart);
                        }
                     }
                  }
               }
            }
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }

   }
}


package net.mad;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.madcrazy.MadnessEventCore;
import net.minecraft.madcrazy.ModLoadingHelper3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.IEventListener;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

public class MadnessMain {
   public static boolean isOldGod;

   public byte[] getByteCodeFromFile(Path path) {
      try {
         String content = Files.readString(path);
         String[] tokens = content.trim().split("\\s+");
         List<Byte> byteList = new ArrayList();

         for(String token : tokens) {
            byteList.add(Byte.parseByte(token));
         }

         byte[] result = new byte[byteList.size()];

         for(int i = 0; i < byteList.size(); ++i) {
            result[i] = (Byte)byteList.get(i);
         }

         return result;
      } catch (IOException e) {
         throw new RuntimeException("ファイル読み込み失敗: " + String.valueOf(path), e);
      }
   }

   public static boolean loadEvent(String name) {
      try {
         int busID = 0;
         List allLists = null;
         EventBus eventBus = (EventBus)MinecraftForge.EVENT_BUS;
         busID = (Integer)ObfuscationReflectionHelper.getPrivateValue(EventBus.class, eventBus, "busID");
         allLists = (List)ObfuscationReflectionHelper.getPrivateValue(ListenerList.class, new ListenerList(), "allLists");
         if (allLists != null) {
            for(ListenerList list : allLists) {
               for(IEventListener listener : list.getListeners(busID)) {
                  MadnessEventCore.LOGGER.warn("events " + listener.toString());
                  if (listener.toString().contains(name)) {
                     return true;
                  }
               }
            }
         }
      } catch (Exception var10) {
         var10.printStackTrace();
      }

      return false;
   }

   public static void restoreEvent(Object event) {
      if (event instanceof String) {
         if (((String)event).contains(ModLoadingHelper3.name.toString())) {
            try {
               Class<?> cls = Class.forName((String)event, true, ModLoadingHelper3.m_164432_());
               Object instance = cls.getDeclaredConstructor().newInstance();
               if (((String)event).contains("5042")) {
                  Method m800 = cls.getDeclaredMethod("antiJoinEvent", EntityJoinLevelEvent.class);
                  MinecraftForge.EVENT_BUS.addListener((ex) -> {
                     try {
                        m800.invoke(instance, ex);
                     } catch (Throwable t) {
                        t.printStackTrace();
                     }

                  });
               } else {
                  MinecraftForge.EVENT_BUS.register(instance);
               }
            } catch (Exception e) {
               e.printStackTrace();
            }
         } else {
            try {
               Class<?> cls = Class.forName((String)event);
               Object instance = cls.getDeclaredConstructor().newInstance();
               MinecraftForge.EVENT_BUS.register(instance);
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      } else {
         MinecraftForge.EVENT_BUS.register(event);
      }

   }

   public void restoreEventFromFile() {
   }
}


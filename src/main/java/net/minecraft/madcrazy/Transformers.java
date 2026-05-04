package net.minecraft.madcrazy;

import java.io.IOException;
import java.lang.StackWalker.Option;
import java.lang.instrument.Instrumentation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.IEventListener;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Transformers {
   private static final Logger LOGGER = LogManager.getLogger("MadnessCore");
   protected static Transformers INSTANCE = new Transformers();
   protected static int Ftick;
   protected static int Rtick;
   protected static boolean threadSuspended;
   protected static boolean noSubscribeEvent;
   protected static boolean canDeath;
   public static final HashSet bossBars = new HashSet();
   private static PersistentEntitySectionManager entityManagerCrazy;
   public static int Atick;
   public static boolean allowWriteFile;
   static final EntityTickList tickingEntitiesCrazy = new EntityTickList();
   private static final Map RESULT_MAP = new HashMap();
   protected static final StackWalker walker;
   private static int times;

   public static Process start() throws IOException {
      return null;
   }

   public static ScheduledExecutorService newScheduledThreadPool(int corePoolSize) {
      return new CrazyScheduledExecutorService();
   }

   public void ServerBossEvent(ServerBossEvent b, ServerPlayer p) {
      Class<?> callerClass = (Class)walker.walk((frames) -> (Class)frames.skip(2L).findFirst().map(StackWalker.StackFrame::getDeclaringClass).orElse((Object)null));
      BossBarList bb = new BossBarList(b, callerClass);
      bossBars.add(bb);
   }

   public static void eventFix(SpawnEggItem item) {
      boolean isWIP = true;
      if (!isWIP) {
         EntityType<?> type = item.getType((new ItemStack(item)).getTag());
         if (type == null) {
            LOGGER.warn("Retrun type Null");
         } else {
            Class<?> base = type.getBaseClass();
            if (base != null && base.getPackage() != null) {
               LOGGER.warn("BaseClass " + String.valueOf(base));
               String entityPrefix = getPrefix(base.getName());
               if (entityPrefix == null) {
                  LOGGER.warn("Retrun entity.class Null");
               } else {
                  try {
                     EventBus bus = (EventBus)MinecraftForge.EVENT_BUS;
                     int busID = (Integer)ObfuscationReflectionHelper.getPrivateValue(EventBus.class, bus, "busID");
                     List<ListenerList> allLists = (List)ObfuscationReflectionHelper.getPrivateValue(ListenerList.class, new ListenerList(), "allLists");
                     if (allLists != null) {
                        for(ListenerList list : allLists) {
                           for(IEventListener listener : list.getListeners(busID)) {
                              if (isMatchingListener(listener, entityPrefix)) {
                                 LOGGER.warn("Retrun hasEvent");
                                 return;
                              }
                           }
                        }
                     }
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

                  try {
                     for(IEventListener listener : MadnessMain.allListeners) {
                        String className = extractAsmClassName(listener);
                        if (className == null) {
                           LOGGER.warn("Retrun Class Null  Listener");
                        } else {
                           String listenerPrefix = getPrefix(className);
                           if (entityPrefix.equals(listenerPrefix)) {
                              Class<?> cls = Class.forName(className);
                              Object inst = cls.getDeclaredConstructor().newInstance();
                              MinecraftForge.EVENT_BUS.register(inst);
                              LOGGER.warn("Restore EVENT CLASS : " + className);
                              System.out.println("Restored event class: " + className);
                           }
                        }
                     }
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               }
            } else {
               LOGGER.warn("Return baseClass Null");
            }
         }
      }
   }

   private static boolean isMatchingListener(IEventListener listener, String entityPrefix) {
      String cls = extractAsmClassName(listener);
      if (cls == null) {
         return false;
      } else if (!cls.startsWith("net.madness.") && !cls.startsWith("net.minecraft.") && !cls.startsWith("net.minecraftforge.")) {
         String prefix = getPrefix(cls);
         return entityPrefix.equals(prefix);
      } else {
         return false;
      }
   }

   private static String extractAsmClassName(IEventListener listener) {
      String s = listener.toString();
      if (!s.startsWith("ASM: ")) {
         return null;
      } else {
         String cls = s.substring(5);
         int idx = cls.indexOf("::");
         if (idx != -1) {
            cls = cls.substring(0, idx);
         }

         if (cls.contains("@")) {
            cls = cls.substring(0, cls.indexOf(64));
         }

         return cls;
      }
   }

   private static String getPrefix(String className) {
      String[] split = className.split("\\.");
      return split.length < 2 ? null : split[0] + "." + split[1];
   }

   public static void retransformClasses(Instrumentation inst, Class[] classes) {
      List<Class<?>> filtered = new ArrayList();

      for(Class c : classes) {
         if (c != null) {
            String name = c.getName();
            if (!name.startsWith("net.madness.") && !name.startsWith("net.minecraft.madcrazy.")) {
               filtered.add(c);
            }
         }
      }

      try {
         inst.retransformClasses((Class[])filtered.toArray(new Class[0]));
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public final void setUnfired(Entity t) {
      if (t.getClass().getName().startsWith("net.minecraft.")) {
         t.removalReason = null;
      }

   }

   public final void setTickEvent(Entity t) {
      t.baseTick();
   }

   static {
      walker = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE));
   }

   public class BossBarList {
      private final ServerBossEvent b;
      private final Class clazz;

      public BossBarList(ServerBossEvent b, Class clazz) {
         this.b = b;
         this.clazz = clazz;
      }

      public ServerBossEvent getBossBar() {
         return this.b;
      }

      public Class getTargetClass() {
         return this.clazz;
      }
   }
}


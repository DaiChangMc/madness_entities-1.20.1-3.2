package net.minecraft.madcrazy;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.ListenerList;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.IEventListener;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.server.ServerLifecycleHooks;

public class ModLoadingHelper {
   private static boolean hasEvent;
   private static int tick;
   private static long lastDay;
   private static Random random = new Random();
   static Set name = new HashSet();
   public static Set events = new HashSet();
   public static IEventBus OriginalEventBus;

   @SubscribeEvent
   public void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.END) {
         if (++tick >= 20) {
            tick = 0;
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            ServerLevel level = server.overworld();
            long time = level.getDayTime() % 24000L;
            long day = level.getDayTime() / 24000L;
            if (time >= 13000L && time < 13030L) {
               lastDay = day;
               if (level.random.nextFloat() <= 0.1F) {
                  boolean c = false;

                  try {
                     String name = ModLoadingHelper3.name.toString();
                     Class<?> clazz = Class.forName("net.minecraft." + name + ".C843109", true, ModLoadingHelper3.m_164432_());
                     Method method = clazz.getDeclaredMethod("loadBoss", Integer.TYPE);
                     method.setAccessible(true);
                     c = (Boolean)method.invoke((Object)null, 3);
                  } catch (Exception var12) {
                  }

                  if (c) {
                     Player player = (Player)level.players().get(0);
                     BlockPos pos = player.blockPosition().offset(level.random.nextInt(140) - 70, 0, level.random.nextInt(140) - 70);
                     CommandSourceStack source = server.createCommandSourceStack();
                     if (random.nextBoolean()) {
                        Commands var10000 = server.getCommands();
                        int var10002 = pos.getX();
                        var10000.performPrefixedCommand(source, "evoke " + var10002 + " 500 " + pos.getZ() + " 4");
                     } else {
                        Commands var16 = server.getCommands();
                        int var17 = pos.getX();
                        var16.performPrefixedCommand(source, "evoke " + var17 + " 500 " + pos.getZ() + " 5");
                     }
                  }
               }
            }

         }
      }
   }

   @SubscribeEvent
   public void onServerStarted(ServerStartedEvent event) {
      if (hasEvent) {
         MinecraftForge.EVENT_BUS = OriginalEventBus;
      } else {
         OriginalEventBus = MinecraftForge.EVENT_BUS;
         hasEvent = true;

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
                        try {
                           String classPart = desc.substring("ASM: ".length()).split(" ")[0];
                           if (classPart.contains("@")) {
                              classPart = classPart.substring(0, classPart.indexOf(64));
                           }

                           if (!registeredClasses.contains(classPart)) {
                              registeredClasses.add(classPart);
                              System.out.println("Restoring event class: " + classPart);
                              events.add(classPart);
                           }
                        } catch (Exception e) {
                           e.printStackTrace();
                        }
                     }

                     if (listener.toString().startsWith("ASM: net.minecraft.madcrazy") || !listener.toString().startsWith("ASM: net.minecraftforge")) {
                        MadnessMain.allListeners.add(listener);
                        System.out.println("add listener : " + listener.toString());
                     }
                  }
               }
            }
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }

   }

   public static void setPrivateFinalValue(Class classToAccess, Object instance, Object value, String fieldName) throws NoSuchFieldException, IllegalAccessException {
      Field field = ObfuscationReflectionHelper.findField(classToAccess, fieldName);
      Field modifiersField = Field.class.getDeclaredField("modifiers");
      modifiersField.setAccessible(true);
      modifiersField.setInt(field, field.getModifiers() & -17);
      field.set(instance, value);
   }

   public static void fixMaxHealth() {
      try {
         Field[] classFields = RangedAttribute.class.getDeclaredFields();

         for(Field field : classFields) {
            if (field.getType().equals(Double.TYPE)) {
               field.setAccessible(true);
               if ((Double)field.get(Attributes.MAX_HEALTH) > (double)1000.0F) {
                  field.setDouble(Attributes.MAX_HEALTH, (double)Integer.MAX_VALUE);
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public static void fixMaxArmor() {
      try {
         Field[] classFields = RangedAttribute.class.getDeclaredFields();

         for(Field field : classFields) {
            if (field.getType().equals(Double.TYPE)) {
               field.setAccessible(true);
               if ((Double)field.get(Attributes.ARMOR) == (double)30.0F) {
                  field.setDouble(Attributes.ARMOR, (double)Integer.MAX_VALUE);
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public static void fixMaxDamage() {
      try {
         Field[] classFields = RangedAttribute.class.getDeclaredFields();

         for(Field field : classFields) {
            if (field.getType().equals(Double.TYPE)) {
               field.setAccessible(true);
               if ((Double)field.get(Attributes.ARMOR) == (double)2048.0F) {
                  field.setDouble(Attributes.ATTACK_DAMAGE, (double)Integer.MAX_VALUE);
               }
            }
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

   }

   public static Object getReflection(String name, Object name2) {
      try {
         Field field = name2.getClass().getDeclaredField(name);
         field.setAccessible(true);
         return field.get(name2);
      } catch (Exception var3) {
         return null;
      }
   }
}


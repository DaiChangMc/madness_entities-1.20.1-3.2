package net.minecraft.madcrazy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.madcrazy.mixin.C842535;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("madness_events")
public class MadnessMain {
   public static final String MODID = "madness_events";
   private static boolean isRegistered;
   public static List allListeners = new ArrayList();

   public MadnessMain() {
      this(FMLJavaModLoadingContext.get());
      System.out.println("INIT");
   }

   private static void registerDeferred(Class regCls, String fieldName, IEventBus modEventBus) throws Exception {
      Field f = regCls.getDeclaredField(fieldName);
      f.setAccessible(true);
      Object deferredRegister = f.get((Object)null);
      Method registerMethod = deferredRegister.getClass().getMethod("register", IEventBus.class);
      registerMethod.invoke(deferredRegister, modEventBus);
   }

   public MadnessMain(FMLJavaModLoadingContext context) {
      System.out.println("INIT2");
      if (!isRegistered) {
         isRegistered = true;
         if (C842535.isAliveMixin && !ModLoadingHelper3.isOverrode0 && !ModLoadingHelper3.isOverrode1 && !ModLoadingHelper3.isOverrode2) {
            try {
               String name = ModLoadingHelper3.name.toString();
               Class<?> clazz3 = Class.forName("net.minecraft." + name + ".C841851", true, ModLoadingHelper3.m_164432_());
               Field field3 = clazz3.getDeclaredField("name");
               field3.setAccessible(true);
               field3.set((Object)null, name);
            } catch (Exception e) {
               e.printStackTrace();
            }

            try {
               String name = ModLoadingHelper3.name.toString();
               Class<?> regClsa198 = Class.forName("net.madness.entity.crazy.C842116", true, ModLoadingHelper3.m_164432_());
               Class<?> regClsa1 = Class.forName("net.minecraft." + name + ".C845041", true, ModLoadingHelper3.m_164432_());
               Object inst801 = regClsa1.getDeclaredConstructor().newInstance();
               Class<?> cls900 = Class.forName("net.madness.event.C840708", true, ModLoadingHelper3.m_164432_());
               Object inst900 = cls900.getDeclaredConstructor().newInstance();
               IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
               Method m899 = cls900.getDeclaredMethod("registerParticles", RegisterParticleProvidersEvent.class);
               modBus.addListener((ex) -> {
                  try {
                     m899.invoke(inst900, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m900 = cls900.getDeclaredMethod("registerLayers", EntityRenderersEvent.RegisterLayerDefinitions.class);
               modBus.addListener((ex) -> {
                  try {
                     m900.invoke(inst900, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m901 = cls900.getDeclaredMethod("onRegisterRenderers", EntityRenderersEvent.RegisterRenderers.class);
               modBus.addListener((ex) -> {
                  try {
                     m901.invoke(inst900, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m902 = cls900.getDeclaredMethod("addEntityAttributes", EntityAttributeCreationEvent.class);
               modBus.addListener((ex) -> {
                  try {
                     m902.invoke(inst900, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Class<?> cls82 = Class.forName("net.madness.gui.C845555", true, ModLoadingHelper3.m_164432_());
               Object inst82 = cls82.getDeclaredConstructor().newInstance();
               Method m82 = cls82.getDeclaredMethod("onRenderGui", RenderGuiEvent.Post.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m82.invoke(inst82, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Class<?> cls = Class.forName("net.madness.event.event_entity.C842411", true, ModLoadingHelper3.m_164432_());
               Object inst = cls.getDeclaredConstructor().newInstance();
               Method m66 = cls.getDeclaredMethod("onEffectApplicable", MobEffectEvent.Applicable.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m66.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method msa = cls.getDeclaredMethod("onScreenRender", ScreenEvent.Render.Post.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     msa.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method mss = cls.getDeclaredMethod("onGuiRender", RenderGuiOverlayEvent.Post.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     mss.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m = cls.getDeclaredMethod("onRenderTooltipColor", RenderTooltipEvent.Color.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m1 = cls.getDeclaredMethod("onTooltip5", ItemTooltipEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m1.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m2 = cls.getDeclaredMethod("mobDropEvent", LivingDropsEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m2.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m3 = cls.getDeclaredMethod("m_691842_", TickEvent.ServerTickEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m3.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m4 = cls.getDeclaredMethod("cancelInput", MovementInputUpdateEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m4.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m5 = cls.getDeclaredMethod("CommandEvent", CommandEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m5.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m6 = cls.getDeclaredMethod("onLivingUpdate", LivingEvent.LivingTickEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m6.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m7 = cls.getDeclaredMethod("onTick", TickEvent.PlayerTickEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m7.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m8 = cls.getDeclaredMethod("Attack", LivingAttackEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m8.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m9 = cls.getDeclaredMethod("Hurt", LivingHurtEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m9.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m10 = cls.getDeclaredMethod("Damage", LivingDamageEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m10.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m11 = cls.getDeclaredMethod("onLivingDeath1", LivingDeathEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m11.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m12 = cls.getDeclaredMethod("respawn", PlayerEvent.PlayerRespawnEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m12.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m13 = cls.getDeclaredMethod("onOpen", ScreenEvent.Opening.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m13.invoke(inst, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Class<?> regClsa = Class.forName("net.minecraft." + name + ".C845042", true, ModLoadingHelper3.m_164432_());
               Object inst800 = regClsa.getDeclaredConstructor().newInstance();
               Method m800 = regClsa.getDeclaredMethod("antiJoinEvent", EntityJoinLevelEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m800.invoke(inst800, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Class<?> regClsaa = Class.forName("net.madness.entity.others.C845794", true, ModLoadingHelper3.m_164432_());
               Object inst800a = regClsaa.getDeclaredConstructor().newInstance();
               Method m800a = regClsaa.getDeclaredMethod("onRegisterCommands", RegisterCommandsEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m800a.invoke(inst800a, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Method m800aa = regClsaa.getDeclaredMethod("onServerStarted", ServerStartedEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m800aa.invoke(inst800a, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
               Class<?> regClsaa2 = Class.forName("net.madness.event.event_entity.C842411", true, ModLoadingHelper3.m_164432_());
               Object inst800a2 = regClsaa2.getDeclaredConstructor().newInstance();
               Method m800a2 = regClsaa2.getDeclaredMethod("healEvent", LivingHealEvent.class);
               MinecraftForge.EVENT_BUS.addListener((ex) -> {
                  try {
                     m800a2.invoke(inst800a2, ex);
                  } catch (Throwable t) {
                     t.printStackTrace();
                  }

               });
            } catch (Exception e) {
               e.printStackTrace();
            }
         } else {
            try {
               Class<?> regCls = Class.forName("net.madness.event.C843086", true, ModLoadingHelper3.m_164432_());
               registerDeferred(regCls, "POTIONS", context.getModEventBus());
               registerDeferred(regCls, "SOUNDS", context.getModEventBus());
               Method nbt = regCls.getDeclaredMethod("registerPlayerNBT");
               nbt.invoke((Object)null);
            } catch (Exception e) {
               e.printStackTrace();
            }
         }

         MinecraftForge.EVENT_BUS.register(new ModLoadingHelper());
         context.getModEventBus().addListener(this::commonSetup2);
         MinecraftForge.EVENT_BUS.register(this);
      }
   }

   public static void reflectSpawnPlacementRegister(EntityType entityType, SpawnPlacements.Type placementType, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate predicate) {
      SpawnPlacements.register(entityType, placementType, heightmap, predicate);
   }

   public static SpawnPlacements.SpawnPredicate reflectPredicate(String className, String methodName) {
      try {
         Class<?> clazz = Class.forName(className, true, ModLoadingHelper3.m_164432_());
         Method target = null;

         for(Method m : clazz.getDeclaredMethods()) {
            if (m.getName().equals(methodName) && m.getParameterCount() == 5 && m.getReturnType() == Boolean.TYPE) {
               Class<?>[] p = m.getParameterTypes();
               if (p[0] == EntityType.class && (p[1] == LevelAccessor.class || p[1] == ServerLevelAccessor.class) && p[2] == MobSpawnType.class && p[3] == BlockPos.class && p[4] == RandomSource.class) {
                  target = m;
                  break;
               }
            }
         }

         if (target == null) {
            throw new NoSuchMethodException("Spawn predicate not found: " + className + "#" + methodName);
         } else {
            target.setAccessible(true);
            return (type, level, reason, pos, random) -> {
               try {
                  return (Boolean)target.invoke((Object)null, type, level, reason, pos, random);
               } catch (Exception e) {
                  throw new RuntimeException("Predicate invoke failed", e);
               }
            };
         }
      } catch (Exception e) {
         throw new RuntimeException("Predicate reflection failed: " + className + "#" + methodName, e);
      }
   }

   public static EntityType reflectEntityType(String className, String fieldName) {
      try {
         Class<?> clazz = Class.forName(className, true, ModLoadingHelper3.m_164432_());
         Field field = clazz.getDeclaredField(fieldName);
         field.setAccessible(true);
         Object registryObject = field.get((Object)null);
         Method getMethod = registryObject.getClass().getMethod("get");
         return (EntityType)getMethod.invoke(registryObject);
      } catch (Exception e) {
         throw new RuntimeException("EntityType reflection failed: " + className + "." + fieldName, e);
      }
   }

   @SubscribeEvent
   public void commonSetup2(FMLLoadCompleteEvent event) {
      System.out.println("COMPLETE");
   }

   // .FF: synthetic method
   private static void lambda.new.44(Method m800, Object inst800, EntityJoinLevelEvent e) {
      try {
         m800.invoke(inst800, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.43(Method m13, Object inst, ScreenEvent.Opening e) {
      try {
         m13.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.42(Method m12, Object inst, PlayerEvent.PlayerRespawnEvent e) {
      try {
         m12.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.41(Method m11, Object inst, LivingDeathEvent e) {
      try {
         m11.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.40(Method m10, Object inst, LivingDamageEvent e) {
      try {
         m10.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.39(Method m9, Object inst, LivingHurtEvent e) {
      try {
         m9.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.38(Method m8, Object inst, LivingAttackEvent e) {
      try {
         m8.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.37(Method m7, Object inst, TickEvent.PlayerTickEvent e) {
      try {
         m7.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.36(Method m6, Object inst, LivingEvent.LivingTickEvent e) {
      try {
         m6.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.35(Method m5, Object inst, CommandEvent e) {
      try {
         m5.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.34(Method m4, Object inst, MovementInputUpdateEvent e) {
      try {
         m4.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.33(Method m3, Object inst, TickEvent.ServerTickEvent e) {
      try {
         m3.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.32(Method m2, Object inst, LivingDropsEvent e) {
      try {
         m2.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.31(Method m1, Object inst, ItemTooltipEvent e) {
      try {
         m1.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.30(Method m, Object inst, RenderTooltipEvent.Color e) {
      try {
         m.invoke(inst, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.29(Method m82, Object inst82, RenderGuiEvent.Post e) {
      try {
         m82.invoke(inst82, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.28(Method m902, Object inst900, EntityAttributeCreationEvent e) {
      try {
         m902.invoke(inst900, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.27(Method m901, Object inst900, EntityRenderersEvent.RegisterRenderers e) {
      try {
         m901.invoke(inst900, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   // .FF: synthetic method
   private static void lambda.new.26(Method m900, Object inst900, EntityRenderersEvent.RegisterLayerDefinitions e) {
      try {
         m900.invoke(inst900, e);
      } catch (Throwable t) {
         t.printStackTrace();
      }

   }

   static {
      ModLoadingHelper3.loadAll(MadnessMain.class.getClassLoader());
   }

   @EventBusSubscriber(
      modid = "madness_events",
      bus = Bus.MOD,
      value = {Dist.CLIENT}
   )
   public static class C841932 {
      @SubscribeEvent
      public static void onModelBake(ModelEvent.ModifyBakingResult event) {
         try {
            Class<?> forgeRegistriesCls = Class.forName("net.minecraftforge.registries.ForgeRegistries");
            Object itemsRegistry = forgeRegistriesCls.getField("ITEMS").get((Object)null);
            String name = ModLoadingHelper3.name.toString();
            Method getKeyMethod = itemsRegistry.getClass().getMethod("getKey", Object.class);
            Method getModelsMethod = event.getClass().getMethod("getModels");
            Map<ResourceLocation, BakedModel> models = (Map)getModelsMethod.invoke(event);
            Constructor<ModelResourceLocation> mrlCtor = ModelResourceLocation.class.getConstructor(ResourceLocation.class, String.class);
            Class<?> bakedCls = Class.forName("net.minecraft." + name + ".C845971", false, ModLoadingHelper3.m_164432_());
            Constructor<?> bakedCtor = bakedCls.getDeclaredConstructor();
            Class<?> itemsCls = Class.forName("net.madness.event.C843086", false, ModLoadingHelper3.m_164432_());
            String[] fieldNames = new String[]{"ItemSpawnEggPopbob", "ItemSpawnEggHerobrine", "ItemSpawnEggNull", "ItemSpawnEggNotch", "ItemSpawnEggTheSun", "ItemSpawnEggTheMoon", "ItemSpawnEggAvator"};

            for(int i = 0; i < 7; ++i) {
               Object registryObject = itemsCls.getField(fieldNames[i]).get((Object)null);
               Method getMethod = registryObject.getClass().getMethod("get");
               Object item = getMethod.invoke(registryObject);
               ResourceLocation itemId = (ResourceLocation)getKeyMethod.invoke(itemsRegistry, item);
               ModelResourceLocation mrl = (ModelResourceLocation)mrlCtor.newInstance(itemId, "inventory");
               BakedModel bakedModel = (BakedModel)bakedCtor.newInstance();
               models.put(mrl, bakedModel);
            }
         } catch (Throwable t) {
            t.printStackTrace();
         }

      }
   }
}


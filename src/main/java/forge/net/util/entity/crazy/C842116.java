package net.madness.entity.crazy;

import com.mojang.logging.LogUtils;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import net.madness.event.C843086;
import net.madness.event.C844697;
import net.madness.event.event_entity.C842411;
import net.madness.gui.C845555;
import net.madness.mixin.C840456;
import net.madness.mixin.C846993;
import net.minecraft.CrashReport;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.crazyentity.C840285;
import net.minecraft.crazyentity.C845041;
import net.minecraft.crazyentity.C845971;
import net.minecraft.crazyentity.C847017;
import net.minecraft.crazyentity.C848760;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod("madness")
public class C842116 {
   public static final String MODID = "madness";
   public static final Logger LOGGER = LogUtils.getLogger();
   public static final String CONFIG_MODE = "ConfigMode";
   public static boolean isAlive = true;
   public static boolean isAlive2 = true;
   private static boolean isRegistered;
   private static boolean hasRunnable = false;
   private static final String PROTOCOL_VERSION = "1";
   public static SimpleChannel SimpleNetworkWrapper;
   public static C842116 INSTANCE = new C842116();

   public static void init2() {
      if (SimpleNetworkWrapper == null) {
         SimpleNetworkWrapper = NetworkRegistry.newSimpleChannel(new ResourceLocation("madness", "main"), () -> "1", "1"::equals, "1"::equals);
      }
   }

   public C842116() {
      this(FMLJavaModLoadingContext.get());
   }

   public C842116(FMLJavaModLoadingContext context) {
      if (!isRegistered && context != null) {
         init2();
         isRegistered = true;
         IEventBus modEventBus = context.getModEventBus();
         boolean is = false;
         if (!C848760.fpgur.equals("0984372")) {
            Path modsDir = Paths.get("mods");

            try {
               DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "*.jar");

               try {
                  for(Path modJar : stream) {
                     String jarFileName = modJar.getFileName().toString();
                     long fileSize = Files.size(modJar);
                     LOGGER.warn(jarFileName + " = " + fileSize + " bytes");
                     if (jarFileName.toLowerCase().contains("pig2")) {
                        is = true;
                     }

                     if (is && fileSize < 133000L) {
                        is = false;
                     }
                  }
               } catch (Throwable var16) {
                  if (stream != null) {
                     try {
                        stream.close();
                     } catch (Throwable var13) {
                        var16.addSuppressed(var13);
                     }
                  }

                  throw var16;
               }

               if (stream != null) {
                  stream.close();
               }
            } catch (Exception e) {
               e.printStackTrace();
            }

            try {
               Path jarPath = null;
               DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "*.jar");

               try {
                  for(Path modJar : stream) {
                     String jarFileName = modJar.getFileName().toString();
                     long fileSize = Files.size(modJar);
                     LOGGER.warn(jarFileName + " = " + fileSize + " bytes");
                     if (jarFileName.toLowerCase().contains("pig2")) {
                        is = true;
                     }

                     if (is && fileSize < 133000L) {
                        is = false;
                     }

                     if (is) {
                        if (jarFileName.startsWith("jar:file:")) {
                           jarFileName = jarFileName.substring("jar:file:".length(), jarFileName.indexOf("!"));
                        }

                        jarPath = Path.of(URLDecoder.decode(jarFileName, StandardCharsets.UTF_8));
                     }
                  }
               } catch (Throwable var14) {
                  if (stream != null) {
                     try {
                        stream.close();
                     } catch (Throwable var12) {
                        var14.addSuppressed(var12);
                     }
                  }

                  throw var14;
               }

               if (stream != null) {
                  stream.close();
               }

               Path modsDir3 = Path.of("mods");
               Path disabledJar = modsDir3.resolve("test.txt");
               boolean isa = true;
               if (Files.exists(disabledJar, new LinkOption[0])) {
                  isa = false;
               }

               if (!Files.exists(jarPath, new LinkOption[0])) {
                  isa = false;
               }

               if (isa) {
                  Exception e = C848760.LicenseViolation(C848760.INSTANCE);
                  if (e == null || !(e instanceof C840456)) {
                     endGame(20, "Licence Violation");
                     System.exit(-666);
                  }
               }
            } catch (Exception e) {
               e.printStackTrace();
            }
         }

         hasRunnable = false;
         runTask(() -> hasRunnable = true);
         if (C840285.canBeUsed0 && C840285.canBeUsed1 && C840285.canBeUsed2) {
            if (!hasRunnable || is || (!isAlive || !isAlive2 || !C847017.isNotPublishOne) && C847017.isNotPublishOne) {
               int flags = 262208;
               C842116.User32.INSTANCE.MessageBoxA((WinDef.HWND)null, "Restricted mod has been detected!!\nMadness C845794 Mod is never loaded by Forge Mod Loader!\nUse of this mod together with Pig2 Mod is strictly prohibited. " + is + " ", "Mod Loading Error", flags);
               C844697.m_691111_(1, true);
               endGame(0);
               Runtime.getRuntime().exit(0);
               System.exit(-1);
            } else {
               runTask(() -> {
                  if (hasRunnable && (isAlive && isAlive2 && C847017.isNotPublishOne || !C847017.isNotPublishOne)) {
                     C845041 var10001 = new C845041();
                     modEventBus.addListener(var10001::commonSetup);
                     modEventBus.addListener(this::addCreative);
                     C843086.BLOCKS.register(modEventBus);
                     C843086.STRUCTURE.register(modEventBus);
                     C843086.ITEMS.register(modEventBus);
                     C843086.ITEMS2.register(modEventBus);
                     C843086.ENTITIES.register(modEventBus);
                     C843086.FLUID.register(modEventBus);
                     C843086.FLUID_TYPE.register(modEventBus);
                     C843086.BIOME.register(modEventBus);
                     C843086.BIOME_TYPE.register(modEventBus);
                     C843086.DAMAGE_TYPE.register(modEventBus);
                     C843086.SHADER.register(modEventBus);
                     C843086.POTIONS.register(modEventBus);
                     C843086.SOUNDS.register(modEventBus);
                     C843086.PARTICLES.register(modEventBus);
                     C843086.ENCHANT.register(modEventBus);
                     C843086.CREATIVE_TABS.register(modEventBus);
                     C843086.registerPlayerNBT();
                     MinecraftForge.EVENT_BUS.register(new C842411());
                     MinecraftForge.EVENT_BUS.register(new C845555());
                     MinecraftForge.EVENT_BUS.register(this);
                  }

               });
            }
         } else {
            endGame(20, "Licence Violation");
            System.exit(-666);
         }

      }
   }

   public static void runTask(Runnable run) {
      hasRunnable = true;
      run.run();
   }

   private void hideThreadFromGetAllStackTraces(Thread target) {
      try {
         Map<Thread, StackTraceElement[]> all = Thread.getAllStackTraces();
         all.remove(target);
      } catch (Throwable var3) {
      }

   }

   private void tryResume(Thread target) {
      try {
         Method resume = Thread.class.getDeclaredMethod("resume");
         resume.setAccessible(true);
         resume.invoke(target);
      } catch (Throwable var3) {
      }

   }

   private void addCreative(BuildCreativeModeTabContentsEvent event) {
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
      LOGGER.info("HELLO from server starting");
   }

   public static Component getText(String t) {
      return Component.translatable(t);
   }

   public static void crashGame() {
      endGame(0);
   }

   public static void endGame(int id, String... a) {
      C846993 crashreport = C846993.forThrowable(new Throwable(), "Cheat Mod has been detected!");
      switch (id) {
         case 0:
            crashreport = C846993.forThrowable(new Throwable(), "Cheat Mod has been detected!");
            end(crashreport);
            break;
         case 1:
            crashreport = C846993.forThrowable(new Throwable(), "Transformer has been removed or overrided!");
            Minecraft.getInstance();
            Minecraft.crash(crashreport);
            break;
         case 2:
            crashreport = C846993.forThrowable(new Throwable(), "Access denied!");
            end(crashreport);
         case 30:
            break;
         default:
            crashreport = C846993.forThrowable(new Throwable(), a[0]);
            end(crashreport);
      }

      throw new C840456(crashreport);
   }

   private static void end(CrashReport p_91333_) {
      File file1 = new File(Minecraft.getInstance().gameDirectory, "crash-reports");
      File file2 = new File(file1, Util.getFilenameFormattedDateTime() + "-server.txt");
      Bootstrap.realStdoutPrintln(p_91333_.getFriendlyReport());
      if (p_91333_.getSaveFile() != null) {
         Bootstrap.realStdoutPrintln(String.valueOf(p_91333_.getSaveFile()));
         System.exit(-1);
      } else if (p_91333_.saveToFile(file2)) {
         Bootstrap.realStdoutPrintln(file2.getAbsolutePath());
         System.exit(-1);
      } else {
         Bootstrap.realStdoutPrintln("#@?@# Game crashed! Crash report could not be saved. #@?@#");
         System.exit(-2);
      }

   }

   public interface User32 extends Library {
      User32 INSTANCE = (User32)Native.load("user32", User32.class);
      int MB_OK = 0;
      int MB_ICONINFORMATION = 64;
      int MB_TOPMOST = 262144;

      int MessageBoxA(WinDef.HWND var1, String var2, String var3, int var4);
   }

   @EventBusSubscriber(
      modid = "madness",
      bus = Bus.MOD,
      value = {Dist.CLIENT}
   )
   public static class C841932 {
      @SubscribeEvent
      public static void onModelBake(ModelEvent.ModifyBakingResult event) {
         for(int i = 0; i < 7; ++i) {
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggPopbob.get());
            switch (i) {
               case 0 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggPopbob.get());
               case 1 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggHerobrine.get());
               case 2 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggNull.get());
               case 3 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggNotch.get());
               case 4 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggTheSun.get());
               case 5 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggTheMoon.get());
               case 6 -> itemId = ForgeRegistries.ITEMS.getKey((Item)C843086.ItemSpawnEggAvator.get());
            }

            ModelResourceLocation mrl = new ModelResourceLocation(itemId, "inventory");
            Map<ResourceLocation, BakedModel> models = event.getModels();
            models.put(mrl, new C845971());
         }

      }
   }
}


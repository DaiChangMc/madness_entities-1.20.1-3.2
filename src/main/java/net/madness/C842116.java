package net.madness;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod("madness")
public class C842116 {
   public static final String MODID = "madness";
   public static final Logger LOGGER = LogUtils.getLogger();
   private static boolean isRegistered;

   public C842116() {
      this(FMLJavaModLoadingContext.get());
      System.out.println("INIT");
   }

   public C842116(FMLJavaModLoadingContext context) {
      System.out.println("INIT2");
      if (!isRegistered) {
         isRegistered = true;
         MinecraftForge.EVENT_BUS.register(this);
      }
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
      LOGGER.info("HELLO from server starting");
   }

   @EventBusSubscriber(
      modid = "madness",
      bus = Bus.MOD,
      value = {Dist.CLIENT}
   )
   public static class C841932 {
      @SubscribeEvent
      public void clientSetup(FMLClientSetupEvent event) {
         event.enqueueWork(() -> {
         });
      }
   }
}


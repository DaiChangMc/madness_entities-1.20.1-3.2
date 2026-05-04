package net.minecraft.crazyentity;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("madness_events")
public class C840000 {
   public static final String MODID = "madness_events";
   public static final Logger LOGGER = LogManager.getLogger("MadnessCore");
   static C840000 INSTANCE = new C840000();
   private static boolean isRegistered;

   public C840000() {
      this(FMLJavaModLoadingContext.get());
   }

   public C840000(FMLJavaModLoadingContext context) {
      if (!isRegistered && context != null) {
         new C847017();
         MinecraftForge.EVENT_BUS.register(this);
      }
   }

   public static class C841932 {
      public void clientSetup(FMLClientSetupEvent event) {
         event.enqueueWork(() -> {
         });
      }
   }
}


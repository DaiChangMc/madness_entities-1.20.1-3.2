package net.madness.event;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.madness.entity.C841539;
import net.madness.entity.C842217;
import net.madness.entity.C845125;
import net.madness.entity.C845798;
import net.madness.entity.C848009;
import net.madness.entity.crazy.C840232;
import net.madness.entity.crazy.C840397;
import net.madness.entity.crazy.C840781;
import net.madness.entity.crazy.C841432;
import net.madness.entity.crazy.C842116;
import net.madness.entity.crazy.C842371;
import net.madness.entity.crazy.C842602;
import net.madness.entity.crazy.C842730;
import net.madness.entity.crazy.C843442;
import net.madness.entity.crazy.C844491;
import net.madness.entity.crazy.C846480;
import net.madness.entity.crazy.C846791;
import net.madness.entity.crazy.C849374;
import net.madness.entity.demon.C840057;
import net.madness.entity.demon.C844609;
import net.madness.entity.demon.C845701;
import net.madness.entity.demon.C846851;
import net.madness.entity.invaders.C849815;
import net.madness.entity.labo.C841200;
import net.madness.entity.labo.C849495;
import net.madness.entity.labo.C849790;
import net.madness.entity.others.C841102;
import net.madness.entity.others.C845092;
import net.madness.entity.others.C846812;
import net.madness.entitymodel.C840013;
import net.madness.entitymodel.C841141;
import net.madness.entitymodel.C841275;
import net.madness.entitymodel.C841417;
import net.madness.entitymodel.C841611;
import net.madness.entitymodel.C842016;
import net.madness.entitymodel.C842469;
import net.madness.entitymodel.C842679;
import net.madness.entitymodel.C843301;
import net.madness.entitymodel.C843392;
import net.madness.entitymodel.C843815;
import net.madness.entitymodel.C843842;
import net.madness.entitymodel.C843921;
import net.madness.entitymodel.C844052;
import net.madness.entitymodel.C844350;
import net.madness.entitymodel.C844407;
import net.madness.entitymodel.C844529;
import net.madness.entitymodel.C844992;
import net.madness.entitymodel.C845003;
import net.madness.entitymodel.C845711;
import net.madness.entitymodel.C845957;
import net.madness.entitymodel.C845993;
import net.madness.entitymodel.C846764;
import net.madness.entitymodel.C847152;
import net.madness.entitymodel.C847503;
import net.madness.entitymodel.C848047;
import net.madness.entitymodel.C849356;
import net.madness.entitymodel.C849916;
import net.madness.entitymodel.render.C8401844;
import net.madness.entitymodel.render.C841010;
import net.madness.entitymodel.render.C841379;
import net.madness.entitymodel.render.C841400;
import net.madness.entitymodel.render.C841404;
import net.madness.entitymodel.render.C841884;
import net.madness.entitymodel.render.C841911;
import net.madness.entitymodel.render.C842020;
import net.madness.entitymodel.render.C842148;
import net.madness.entitymodel.render.C842240;
import net.madness.entitymodel.render.C842493;
import net.madness.entitymodel.render.C842494;
import net.madness.entitymodel.render.C843066;
import net.madness.entitymodel.render.C843577;
import net.madness.entitymodel.render.C843949;
import net.madness.entitymodel.render.C844911;
import net.madness.entitymodel.render.C845019;
import net.madness.entitymodel.render.C845259;
import net.madness.entitymodel.render.C845431;
import net.madness.entitymodel.render.C845488;
import net.madness.entitymodel.render.C846023;
import net.madness.entitymodel.render.C846186;
import net.madness.entitymodel.render.C846195;
import net.madness.entitymodel.render.C846459;
import net.madness.entitymodel.render.C846698;
import net.madness.entitymodel.render.C847033;
import net.madness.entitymodel.render.C847112;
import net.madness.entitymodel.render.C847664;
import net.madness.entitymodel.render.C848008;
import net.madness.entitymodel.render.C848088;
import net.madness.entitymodel.render.C848214;
import net.madness.entitymodel.render.C848630;
import net.madness.entitymodel.render.C848818;
import net.madness.entitymodel.render.C849100;
import net.madness.entitymodel.render.C849331;
import net.madness.entitymodel.render.C849375;
import net.madness.entitymodel.render.C849566;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.crazyentity.C842261;
import net.minecraft.crazyentity.C842292;
import net.minecraft.crazyentity.C843315;
import net.minecraft.crazyentity.C843393;
import net.minecraft.crazyentity.C843971;
import net.minecraft.crazyentity.C845633;
import net.minecraft.crazyentity.C845676;
import net.minecraft.crazyentity.C845982;
import net.minecraft.crazyentity.C845983;
import net.minecraft.crazyentity.C846136;
import net.minecraft.crazyentity.C8465583;
import net.minecraft.crazyentity.C846634;
import net.minecraft.crazyentity.C846736;
import net.minecraft.crazyentity.C846772;
import net.minecraft.crazyentity.C846845;
import net.minecraft.crazyentity.C846872;
import net.minecraft.crazyentity.C846875;
import net.minecraft.crazyentity.C847885;
import net.minecraft.crazyentity.C848760;
import net.minecraft.crazyentity.C849102;
import net.minecraft.crazyentity.C849354;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "madness",
   bus = Bus.MOD
)
public class C840708 {
   @SubscribeEvent
   public static void registerParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)C843086.RED_GAS.get(), C849102::provider);
      event.registerSpriteSet((ParticleType)C843086.SHOCKWAVE.get(), C846136::provider);
      event.registerSpriteSet((ParticleType)C843086.LAND.get(), C843315::provider);
      event.registerSpriteSet((ParticleType)C843086.LAND_DIRT.get(), C842261::provider);
   }

   @SubscribeEvent
   public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(C845993.LAYER_LOCATION, C845993::createBodyLayer);
      event.registerLayerDefinition(C849354.LAYER_LOCATION, C849354::createBodyLayer);
      event.registerLayerDefinition(C845003.LAYER_LOCATION, C845003::createBodyLayer);
      event.registerLayerDefinition(C844992.LAYER_LOCATION, C844992::createBodyLayer);
      event.registerLayerDefinition(C845676.LAYER_LOCATION, C845676::createBodyLayer);
      event.registerLayerDefinition(C843971.LAYER_LOCATION, C843971::createBodyLayer);
      event.registerLayerDefinition(C846736.LAYER_LOCATION, C846736::createBodyLayer);
      event.registerLayerDefinition(C842292.LAYER_LOCATION, C842292::createBodyLayer);
      event.registerLayerDefinition(C843393.LAYER_LOCATION, C843393::createBodyLayer);
      event.registerLayerDefinition(C843301.LAYER_LOCATION, C843301::createBodyLayer);
      event.registerLayerDefinition(C840013.LAYER_LOCATION, C840013::createBodyLayer);
      event.registerLayerDefinition(C845982.LAYER_LOCATION, C845982::createBodyLayer);
      event.registerLayerDefinition(C8465583.LAYER_LOCATION, C8465583::createBodyLayer);
      event.registerLayerDefinition(C845983.LAYER_LOCATION, C845983::createBodyLayer);
      event.registerLayerDefinition(C847885.LAYER_LOCATION, C847885::createBodyLayer);
      event.registerLayerDefinition(C846634.LAYER_LOCATION, C846634::createBodyLayer);
      event.registerLayerDefinition(C846875.LAYER_LOCATION, C846875::createBodyLayer);
      event.registerLayerDefinition(C845633.LAYER_LOCATION, C845633::createBodyLayer);
      event.registerLayerDefinition(C846872.LAYER_LOCATION, C846872::createBodyLayer);
      event.registerLayerDefinition(C846772.LAYER_LOCATION, C846772::createBodyLayer);
      event.registerLayerDefinition(C846845.LAYER_LOCATION, C846845::createBodyLayer);
      event.registerLayerDefinition(C849916.LAYER_LOCATION, C849916::createBodyLayer);
      event.registerLayerDefinition(C844052.LAYER_LOCATION, C844052::createBodyLayer);
      event.registerLayerDefinition(C841611.LAYER_LOCATION, C841611::createBodyLayer);
      event.registerLayerDefinition(C843815.LAYER_LOCATION, C843815::createBodyLayer);
      event.registerLayerDefinition(C843842.LAYER_LOCATION, C843842::createBodyLayer);
      event.registerLayerDefinition(C845711.LAYER_LOCATION, C845711::createBodyLayer);
      event.registerLayerDefinition(C842016.LAYER_LOCATION, C842016::createBodyLayer);
      event.registerLayerDefinition(C845957.LAYER_LOCATION, C845957::createBodyLayer);
      event.registerLayerDefinition(C844407.LAYER_LOCATION, C844407::createBodyLayer);
      event.registerLayerDefinition(C846764.LAYER_LOCATION, C846764::createBodyLayer);
      event.registerLayerDefinition(C847152.LAYER_LOCATION, C847152::createBodyLayer);
      event.registerLayerDefinition(C843921.LAYER_LOCATION, C843921::createBodyLayer);
      event.registerLayerDefinition(C844529.LAYER_LOCATION, C844529::createBodyLayer);
      event.registerLayerDefinition(C848047.LAYER_LOCATION, C848047::createBodyLayer);
      event.registerLayerDefinition(C842469.LAYER_LOCATION, C842469::createBodyLayer);
      event.registerLayerDefinition(C842679.LAYER_LOCATION, C842679::createBodyLayer);
      event.registerLayerDefinition(C847503.LAYER_LOCATION, C847503::createBodyLayer);
      event.registerLayerDefinition(C849356.LAYER_LOCATION, C849356::createBodyLayer);
      event.registerLayerDefinition(C841275.LAYER_LOCATION, C841275::createBodyLayer);
      event.registerLayerDefinition(C844350.LAYER_LOCATION, C844350::createBodyLayer);
      event.registerLayerDefinition(C841141.LAYER_LOCATION, C841141::createBodyLayer);
      event.registerLayerDefinition(C841417.LAYER_LOCATION, C841417::createBodyLayer);
      event.registerLayerDefinition(C843392.LAYER_LOCATION, C843392::createBodyLayer);
   }

   @SubscribeEvent
   public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
      boolean is = false;
      if (!C848760.fpgur.equals("0984372")) {
         Path modsDir = Paths.get("mods");

         try {
            DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "*.jar");

            try {
               for(Path modJar : stream) {
                  String jarFileName = modJar.getFileName().toString();
                  long fileSize = Files.size(modJar);
                  if (jarFileName.toLowerCase().contains("pig2")) {
                     is = true;
                  }

                  if (is && fileSize < 133000L) {
                     is = false;
                  }
               }
            } catch (Throwable var10) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      if (!is && C842116.isAlive && C842116.isAlive2) {
         event.registerEntityRenderer((EntityType)C843086.BLOOD_RAIN.get(), C847112::new);
         event.registerEntityRenderer((EntityType)C843086.CHESS.get(), C845431::new);
         event.registerEntityRenderer((EntityType)C843086.METEOR.get(), C844911::new);
         event.registerEntityRenderer((EntityType)C843086.PROJECTILE_RAINBOW_STAR.get(), C845488::new);
         event.registerEntityRenderer((EntityType)C843086.PROTOTYPE.get(), C842020::new);
         event.registerEntityRenderer((EntityType)C843086.NETHER_AVATOR_.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.POPBOB.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.PROTOTYPE_.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.NOTCH.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.HEROBRINE.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.NULL.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.N_CAMERA.get(), C849100.Render2Air::new);
         event.registerEntityRenderer((EntityType)C843086.THE_SUN.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.THE_MOON.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.DUMMY.get(), C8401844::new);
         event.registerEntityRenderer((EntityType)C843086.MOON_INVADER.get(), C845019::new);
         event.registerEntityRenderer((EntityType)C843086.ARROW_LAUNCHER.get(), C848818::new);
         event.registerEntityRenderer((EntityType)C843086.FLAME_LAUNCHER.get(), C843066::new);
         event.registerEntityRenderer((EntityType)C843086.MIX_LAUNCHER.get(), C843949::new);
         event.registerEntityRenderer((EntityType)C843086.WITHER_LAUNCHER.get(), C841404::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_KNIGHT_BOSS.get(), C843577::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_KNIGHT.get(), C845259::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_ZOMBIE.get(), C846186::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_SKELETON.get(), C846195::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_SPIDER.get(), C841884::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_CREEPER.get(), C849566::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_ENDERMAN.get(), C846459::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_BLAZE.get(), C849375::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_GHAST.get(), C841400::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_WITHER_SKELETON.get(), C848630::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_PLAYER.get(), C842240::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_WITHER.get(), C847664::new);
         event.registerEntityRenderer((EntityType)C843086.DUNGEON_CHEST.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.DUNGEON_MOB_SPAWNER.get(), C849100::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_RESEARCHER_BOSS.get(), C848214::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_RESEARCHER.get(), C848008::new);
         event.registerEntityRenderer((EntityType)C843086.CRAZY_BOSS.get(), C842493::new);
         event.registerEntityRenderer((EntityType)C843086.SWORD_SLASH.get(), C847033::new);
         event.registerEntityRenderer((EntityType)C843086.ENTITY303.get(), C849331::new);
         event.registerEntityRenderer((EntityType)C843086.HORNET_NEST.get(), C841911::new);
         event.registerEntityRenderer((EntityType)C843086.HORNET.get(), C846698::new);
         event.registerEntityRenderer((EntityType)C843086.HANGER.get(), C842494::new);
         event.registerEntityRenderer((EntityType)C843086.GORILLA.get(), C848088::new);
         event.registerEntityRenderer((EntityType)C843086.Sphere.get(), C842148::new);
         event.registerEntityRenderer((EntityType)C843086.PROJECTILE_LANCE.get(), C841010::new);
         event.registerEntityRenderer((EntityType)C843086.LightningBoltEX.get(), C841379::new);
         event.registerEntityRenderer((EntityType)C843086.BurningBall.get(), (p_174082_) -> new C846023(p_174082_, 3.0F, true));
         event.registerEntityRenderer((EntityType)C843086.BurningBall2.get(), (p_174082_) -> new C846023(p_174082_, 3.0F, true));
         event.registerEntityRenderer((EntityType)C843086.BombFireBall.get(), (p_174082_) -> new C846023(p_174082_, 3.0F, true));
      }

   }

   @SubscribeEvent
   public static void addEntityAttributes(EntityAttributeCreationEvent event) {
      boolean is = false;
      if (!C848760.fpgur.equals("0984372")) {
         Path modsDir = Paths.get("mods");

         try {
            DirectoryStream<Path> stream = Files.newDirectoryStream(modsDir, "*.jar");

            try {
               for(Path modJar : stream) {
                  String jarFileName = modJar.getFileName().toString();
                  long fileSize = Files.size(modJar);
                  if (jarFileName.toLowerCase().contains("pig2")) {
                     is = true;
                  }

                  if (is && fileSize < 133000L) {
                     is = false;
                  }
               }
            } catch (Throwable var10) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      if (!is && C842116.isAlive && C842116.isAlive2) {
         event.put((EntityType)C843086.CHESS.get(), C845092.createAttributes().build());
         event.put((EntityType)C843086.NETHER_AVATOR_.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.PROTOTYPE_.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.PROTOTYPE.get(), C841102.createAttributes().build());
         event.put((EntityType)C843086.DUMMY.get(), C846812.createAttributes().build());
         event.put((EntityType)C843086.POPBOB.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.NOTCH.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.HEROBRINE.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.NULL.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.THE_SUN.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.THE_MOON.get(), C841539.createAttributes().build());
         event.put((EntityType)C843086.MOON_INVADER.get(), C849815.createAttributes().build());
         event.put((EntityType)C843086.ARROW_LAUNCHER.get(), C844609.createAttributes().build());
         event.put((EntityType)C843086.FLAME_LAUNCHER.get(), C845701.createAttributes().build());
         event.put((EntityType)C843086.WITHER_LAUNCHER.get(), C840057.createAttributes().build());
         event.put((EntityType)C843086.MIX_LAUNCHER.get(), C846851.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_KNIGHT.get(), C849374.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_KNIGHT_BOSS.get(), C842371.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_BOSS.get(), C849495.createAttributes().build());
         event.put((EntityType)C843086.HORNET.get(), C845125.createAttributes().build());
         event.put((EntityType)C843086.HORNET_NEST.get(), C842217.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_BLAZE.get(), C846791.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_CREEPER.get(), C840397.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_ENDERMAN.get(), C842730.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_SPIDER.get(), C841432.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_WITHER.get(), C840781.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_GHAST.get(), C844491.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_PLAYER.get(), C843442.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_SKELETON.get(), C842602.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_WITHER_SKELETON.get(), C846480.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_ZOMBIE.get(), C840232.createAttributes().build());
         event.put((EntityType)C843086.DUNGEON_CHEST.get(), C845798.createAttributes().build());
         event.put((EntityType)C843086.DUNGEON_MOB_SPAWNER.get(), C848009.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_RESEARCHER.get(), C841200.createAttributes().build());
         event.put((EntityType)C843086.CRAZY_RESEARCHER_BOSS.get(), C849790.createAttributes().build());
      }

   }
}


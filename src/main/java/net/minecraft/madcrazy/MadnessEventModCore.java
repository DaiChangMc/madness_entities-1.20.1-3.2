package net.minecraft.madcrazy;

import cpw.mods.modlauncher.LaunchPluginHandler;
import cpw.mods.modlauncher.Launcher;
import cpw.mods.modlauncher.ModuleLayerHandler;
import cpw.mods.modlauncher.TransformStore;
import cpw.mods.modlauncher.TransformingClassLoader;
import cpw.mods.modlauncher.api.IEnvironment;
import cpw.mods.modlauncher.api.IModuleLayerManager;
import cpw.mods.modlauncher.api.ITransformationService;
import cpw.mods.modlauncher.api.ITransformer;
import cpw.mods.modlauncher.api.ITransformerVotingContext;
import cpw.mods.modlauncher.api.TransformerVoteResult;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.module.Configuration;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import sun.misc.Unsafe;

public class MadnessEventModCore implements ITransformationService {
   private static final Logger LOGGER = LogManager.getLogger("MadnessCore");
   private static ITransformer f_69587123_ = new CoreTransformer();
   public static final ILaunchPluginService f_69587122_ = new MadnessEventCore();
   private static TransformingClassLoader f_69696978_;
   private static Set f_69696979_;

   public String name() {
      return "madness_core";
   }

   public void initialize(IEnvironment environment) {
   }

   public List beginScanning(IEnvironment environment) {
      return List.of();
   }

   public List completeScan(IModuleLayerManager environment) {
      return List.of();
   }

   public void onLoad(IEnvironment env, Set otherServices) {
   }

   public @NotNull List transformers() {
      try {
         return List.of(f_69587123_);
      } catch (Throwable var2) {
         return new ArrayList();
      }
   }

   protected static void setup() {
      try {
         Field var1254 = Launcher.class.getDeclaredField("launchPlugins");
         var1254.setAccessible(true);
         LaunchPluginHandler var1255 = (LaunchPluginHandler)var1254.get(Launcher.INSTANCE);
         if (var1255.getClass() != SetupManagerCrazy.class) {
            if (var1255.getClass() == LaunchPluginHandler.class) {
               var1254.set(Launcher.INSTANCE, MadnessEventModCore.SetupManagerCrazy.m_69871922_());
            } else {
               var1254.set(Launcher.INSTANCE, MadnessEventModCore.SetupManagerCrazy.m_69871922_());
            }
         } else {
            MadnessEventModCore.SetupCrazy.m_69696989_();
         }
      } catch (Throwable var8) {
      }

      try {
         Field var1254 = Launcher.class.getDeclaredField("classLoader");
         var1254.setAccessible(true);
         TransformingClassLoader var1256 = (TransformingClassLoader)var1254.get(Launcher.INSTANCE);
         if (m_69696968_(var1256)) {
            var1254.set(Launcher.INSTANCE, f_69696978_);
         } else {
            f_69696978_ = var1256;
         }
      } catch (Throwable var7) {
      }

      try {
         Field var1254 = Launcher.class.getDeclaredField("transformationServicesHandler");
         var1254.setAccessible(true);
         Object var1257 = var1254.get(Launcher.INSTANCE);
         Field var1258 = var1257.getClass().getDeclaredField("transformStore");
         var1258.setAccessible(true);
         TransformStore var1259 = (TransformStore)var1258.get(var1257);
         Field var1260 = TransformStore.class.getDeclaredField("classNeedsTransforming");
         var1260.setAccessible(true);
         Set<String> var1261 = (Set)var1260.get(var1259);
         if (m_69696968_(var1261)) {
            if (f_69696979_ == null) {
               f_69696979_ = new HashSet();
            }

            var1260.set(var1259, f_69696979_);
         } else {
            f_69696979_ = var1261;
         }
      } catch (Throwable var6) {
      }

   }

   private static boolean m_69696969_(String className) {
      return className.startsWith("net/minecraft") || className.startsWith("net/minecraftforge") || className.startsWith("net/optifine") || className.startsWith("virtuoel/pehkui/util") || className.startsWith("java/") || className.startsWith("com/mojang/") || className.startsWith("org/lwjgl/") || className.startsWith("jdk/") || className.startsWith("cpw/mods/") || className.startsWith("com/google/");
   }

   private static boolean m_69696968_(Object c) {
      if (c == null) {
         return false;
      } else {
         String className = c.getClass().getName();
         return className.startsWith("net/minecraft") || className.startsWith("net/minecraftforge") || className.startsWith("net/optifine") || className.startsWith("virtuoel/pehkui/util") || className.startsWith("java/") || className.startsWith("com/mojang/") || className.startsWith("org/lwjgl/") || className.startsWith("jdk/") || className.startsWith("cpw/mods/") || className.startsWith("com/google/");
      }
   }

   public static Unsafe m_69696967_() throws Exception {
      Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
      unsafeField.setAccessible(true);
      return (Unsafe)unsafeField.get((Object)null);
   }

   public static boolean readFlagValue() {
      File flag = new File("config/forge-server.toml");
      if (flag.exists()) {
         String val = null;

         try {
            val = Files.readString(flag.toPath()).trim();
         } catch (IOException e) {
            e.printStackTrace();
         }

         if ("defaultBiomeType = true".equals(val)) {
            return true;
         }
      }

      return false;
   }

   private static void canLoadMod() {
      if (!readFlagValue()) {
         System.setProperty("madness.core", "loaded");

         try {
            Class var65 = Class.forName("net.minecraftforge.fml.loading.ModDirTransformerDiscoverer");
            VarHandle var75 = MethodHandles.privateLookupIn(var65, MethodHandles.lookup()).findStaticVarHandle(var65, "found", List.class);
            List<?> var123 = var75.get();
            var123.removeIf((var684) -> {
               Path[] var60 = null;

               try {
                  var60 = (Path[])var684.getClass().getMethod("paths").invoke(var684);
               } catch (Exception var3) {
                  throw new RuntimeException(var3);
               }

               return var60[0].toString().contains("madness") || var60[0].toString().contains("madness_events");
            });
         } catch (Exception var11) {
         }

         try {
            Class var65 = Class.forName("cpw.mods.modlauncher.Launcher");
            Class<?> var901 = Class.forName("cpw.mods.modlauncher.ModuleLayerHandler");
            VarHandle var068 = MethodHandles.privateLookupIn(var65, MethodHandles.lookup()).findStaticVarHandle(var65, "INSTANCE", var65);
            Object var909 = var068.get();
            VarHandle var902 = MethodHandles.privateLookupIn(var65, MethodHandles.lookup()).findVarHandle(var65, "moduleLayerHandler", var901);
            Object var801 = var902.get(var909);
            VarHandle var891 = MethodHandles.privateLookupIn(var901, MethodHandles.lookup()).findVarHandle(var901, "completedLayers", EnumMap.class);
            EnumMap<?, ?> var795 = var891.get(var801);
            Class<?> var1974 = Class.forName("cpw.mods.modlauncher.ModuleLayerHandler.LayerInfo");
            VarHandle var1598 = MethodHandles.privateLookupIn(var1974, MethodHandles.lookup()).findVarHandle(var1974, "layer", ModuleLayer.class);
            var795.values().forEach((var4108) -> {
               ModuleLayer var893 = var1598.get(var4108);
               Configuration var5901 = var893.configuration();
               String var4081 = MadnessEventModCore.class.getModule().getName();

               try {
                  Field var7671 = Unsafe.class.getDeclaredField("theUnsafe");
                  var7671.setAccessible(true);
                  Unsafe var5982 = (Unsafe)var7671.get((Object)null);
                  Field var3808 = Configuration.class.getDeclaredField("nameToModule");
                  long var1758 = var5982.objectFieldOffset(var3808);
                  Field var99071 = Configuration.class.getDeclaredField("modules");
                  long var98121 = var5982.objectFieldOffset(var99071);
                  Map<String, Object> var58019 = (Map)var5982.getObject(var5901, var1758);
                  Set<Object> var00096 = (Set)var5982.getObject(var5901, var98121);
                  Map<String, Object> var68201 = new HashMap(var58019);
                  Set<Object> var00049 = new HashSet(var00096);
                  if (var58019 != null && var58019.containsKey(var4081)) {
                     var00049.remove(var68201.remove(var4081));
                  }

                  var5982.putObject(var5901, var1758, var68201);
                  var5982.putObject(var5901, var98121, var00049);
               } catch (Exception var17) {
                  throw new RuntimeException(var17);
               }
            });
         } catch (Exception var10) {
         }

      }
   }

   static {
      setup();
      canLoadMod();
      f_69696978_ = null;
      f_69696979_ = null;
   }

   public static class CoreTransformer implements ITransformer {
      public @NotNull Set targets() {
         Set<ITransformer.Target> targets = new HashSet();
         return targets;
      }

      public @NotNull TransformerVoteResult castVote(ITransformerVotingContext context) {
         return TransformerVoteResult.YES;
      }

      public @NotNull ClassNode transform(ClassNode classNode, ITransformerVotingContext context) {
         if (classNode.name.equals("net/minecraft/world/entity/Entity")) {
            for(MethodNode method : classNode.methods) {
               if (method.name.equals("m_146912_") && method.desc.equals("()V")) {
                  method.instructions.clear();
                  InsnList insnList = new InsnList();
                  LabelNode start = new LabelNode();
                  insnList.add(start);
                  insnList.add(new TypeInsnNode(187, "net/minecraft/madcrazy/Transformers"));
                  insnList.add(new InsnNode(89));
                  insnList.add(new MethodInsnNode(183, "net/minecraft/madcrazy/Transformers", "<init>", "()V", false));
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new MethodInsnNode(182, "net/minecraft/madcrazy/Transformers", "setUnfired", "(Lnet/minecraft/world/entity/Entity;)V", false));
                  insnList.add(new InsnNode(177));
                  method.instructions.insert(insnList);
               }

               if (method.name.equals("m_142467_")) {
                  method.instructions.clear();
                  InsnList insnList = new InsnList();
                  LabelNode start = new LabelNode();
                  insnList.add(start);
                  insnList.add(new TypeInsnNode(187, "net/minecraft/madcrazy/Transformers"));
                  insnList.add(new InsnNode(89));
                  insnList.add(new MethodInsnNode(183, "net/minecraft/madcrazy/Transformers", "<init>", "()V", false));
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new VarInsnNode(25, 1));
                  insnList.add(new MethodInsnNode(182, "net/minecraft/madcrazy/Transformers", "setFired", "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity.RemovalReason;)V", false));
                  insnList.add(new InsnNode(177));
                  method.instructions.insert(insnList);
               }
            }
         }

         if (classNode.name.equals("net/minecraft/client/renderer/LevelRenderer")) {
            for(MethodNode method : classNode.methods) {
               if (method.name.equals("m_109599_") && method.desc.equals("(Lcom/mojang/blaze3d/vertex/PoseStack;FJZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;)V")) {
                  InsnList toInject = new InsnList();
                  LabelNode start = new LabelNode();
                  toInject.add(start);
                  toInject.add(new VarInsnNode(25, 6));
                  toInject.add(new VarInsnNode(25, 1));
                  toInject.add(new VarInsnNode(23, 2));
                  toInject.add(new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "runRender", "(Lnet/minecraft/client/Camera;Lcom/mojang/blaze3d/vertex/PoseStack;F)V", false));
                  method.instructions.insert(toInject);
               }
            }
         }

         if (classNode.name.equals("net/minecraft/server/level/ServerLevel")) {
            for(MethodNode method : classNode.methods) {
               if (method.name.equals("close") && method.desc.equals("()V")) {
                  InsnList insnList = new InsnList();
                  LabelNode start = new LabelNode();
                  insnList.add(start);
                  insnList.add(new TypeInsnNode(187, "net/minecraft/madcrazy/Transformers"));
                  insnList.add(new InsnNode(89));
                  insnList.add(new MethodInsnNode(183, "net/minecraft/madcrazy/Transformers", "<init>", "()V", false));
                  insnList.add(new MethodInsnNode(182, "net/minecraft/madcrazy/Transformers", "saveServer", "()V", false));
                  method.instructions.insert(insnList);
               }
            }
         }

         if (classNode.name.equals("net/minecraft/server/MinecraftServer")) {
            for(MethodNode method : classNode.methods) {
               if (method.name.equals("m_130011_") && method.desc.equals("()V")) {
                  InsnList insnList = new InsnList();
                  LabelNode start = new LabelNode();
                  insnList.add(start);
                  insnList.add(new TypeInsnNode(187, "net/minecraft/madcrazy/Transformers"));
                  insnList.add(new InsnNode(89));
                  insnList.add(new MethodInsnNode(183, "net/minecraft/madcrazy/Transformers", "<init>", "()V", false));
                  insnList.add(new MethodInsnNode(182, "net/minecraft/madcrazy/Transformers", "loadServer", "()V", false));
                  method.instructions.insert(insnList);
               }

               if (method.name.equals("m_5705_") && method.desc.equals("(Ljava/util/function/BooleanSupplier;)V")) {
                  InsnList insnList = new InsnList();
                  LabelNode start = new LabelNode();
                  insnList.add(start);
                  insnList.add(new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "runServer", "()V", false));
                  method.instructions.insert(insnList);
               }
            }
         }

         return classNode;
      }
   }

   public static class SetupManagerCrazy extends LaunchPluginHandler {
      public SetupManagerCrazy(ModuleLayerHandler layerHandler) {
         super(layerHandler);
      }

      public static SetupManagerCrazy m_69871922_() {
         SetupManagerCrazy newInstance = null;

         try {
            Unsafe unsafe = MadnessEventModCore.m_69696967_();
            newInstance = (SetupManagerCrazy)unsafe.allocateInstance(SetupManagerCrazy.class);
            newInstance.m_69871921_();
         } catch (Exception var2) {
         }

         return newInstance;
      }

      private void m_69871921_() {
         try {
            MadnessEventModCore.SetupCrazy.m_68598112_(this);
         } catch (Exception var2) {
         }

      }
   }

   public static class SetupCrazy extends HashMap {
      public static void m_69696989_() {
         try {
            Field launchPluginsField = Launcher.class.getDeclaredField("launchPlugins");
            launchPluginsField.setAccessible(true);
            LaunchPluginHandler launchPlugins = (LaunchPluginHandler)launchPluginsField.get(Launcher.INSTANCE);
            m_68598112_(launchPlugins);
         } catch (Throwable var2) {
         }

      }

      public static void m_68598112_(LaunchPluginHandler launchPlugins) {
         try {
            Field pluginsField = LaunchPluginHandler.class.getDeclaredField("plugins");
            pluginsField.setAccessible(true);
            Map<String, ILaunchPluginService> plugins = (Map)pluginsField.get(launchPlugins);
            if (plugins == null) {
               Field launchPluginsField = Launcher.class.getDeclaredField("launchPlugins");
               launchPluginsField.setAccessible(true);
               LaunchPluginHandler launchPlugins0 = (LaunchPluginHandler)launchPluginsField.get(Launcher.INSTANCE);
               plugins = (Map)pluginsField.get(launchPlugins0);
            }

            if (plugins.getClass() != SetupCrazy.class) {
               Map<String, ILaunchPluginService> pluginsNew = new SetupCrazy();
               if (!plugins.isEmpty()) {
                  for(Map.Entry entry : plugins.entrySet()) {
                     if (!MadnessEventModCore.m_69696969_(((ILaunchPluginService)entry.getValue()).getClass().getName())) {
                        pluginsNew.put((String)entry.getKey(), (ILaunchPluginService)entry.getValue());
                     }
                  }
               }

               if (!pluginsNew.containsValue(MadnessEventModCore.f_69587122_)) {
                  pluginsNew.put(MadnessEventModCore.f_69587122_.name(), MadnessEventModCore.f_69587122_);
               }

               pluginsField.set(launchPlugins, pluginsNew);
            } else if (!plugins.containsValue(MadnessEventModCore.f_69587122_)) {
               plugins.put(MadnessEventModCore.f_69587122_.name(), MadnessEventModCore.f_69587122_);
            }
         } catch (Exception var6) {
         }

      }

      public ILaunchPluginService put(String key, ILaunchPluginService value) {
         return MadnessEventModCore.m_69696969_(value.getClass().getName()) ? value : (ILaunchPluginService)super.put(key, value);
      }

      public int size() {
         return super.size();
      }
   }
}


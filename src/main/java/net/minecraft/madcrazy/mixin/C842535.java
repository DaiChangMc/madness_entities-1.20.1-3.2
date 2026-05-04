package net.minecraft.madcrazy.mixin;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import net.mad.MadnessMain;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class C842535 implements IMixinConfigPlugin {
   private static final Logger LOGGER = LogManager.getLogger("BadCoreMixin");
   public static boolean isAliveMixin;
   public static boolean isAliveMixin01;
   public static boolean isAliveMixin02;
   public static boolean isAliveMixin2;
   private static boolean isOverrode0 = true;
   private static boolean isOverrode1 = true;
   private static boolean isOverrode2 = true;
   private static boolean isOverrode3 = true;
   private static boolean isOverrode4 = true;
   private static boolean isOverrode5 = true;
   private static boolean isOverrode6 = true;
   private static boolean isOverrode7 = true;
   private static boolean isOverrode8 = true;
   private static boolean isOverrode9 = true;

   public void onLoad(String mixinPackage) {
      removeMixin((List)null, "", "", 0);
      check("");
   }

   public String getRefMapperConfig() {
      return null;
   }

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return true;
   }

   public void acceptTargets(Set myTargets, Set otherTargets) {
      checkMixin();
      isAliveMixin01 = true;
   }

   public List getMixins() {
      isAliveMixin2 = true;
      checkMixin();
      isAliveMixin02 = true;
      if (isOverrode6 || isOverrode7 || isOverrode8) {
         System.exit(-1);
      }

      if (isAliveMixin01 && isAliveMixin02) {
         System.out.println("S6 COM");
         isAliveMixin = true;
      }

      return null;
   }

   public static Object getReflection(String name, Object name2) {
      isOverrode0 = false;

      try {
         Field field = name2.getClass().getDeclaredField(name);
         field.setAccessible(true);
         return field.get(name2);
      } catch (Exception var3) {
         return null;
      }
   }

   public static Path findJarFromMixinPackage(String mixinPackage) {
      isOverrode1 = false;
      if (mixinPackage != null && !mixinPackage.isEmpty()) {
         String resourcePath = mixinPackage.replace('.', '/');
         ClassLoader cl = Thread.currentThread().getContextClassLoader();

         try {
            Enumeration<URL> urls = cl.getResources(resourcePath);

            while(urls.hasMoreElements()) {
               URL url = (URL)urls.nextElement();
               String u = url.toString();
               if (u.startsWith("union:")) {
                  String s = u.substring("union:".length());
                  int bang = s.indexOf("!");
                  if (bang >= 0) {
                     String jarPart = s.substring(0, bang);
                     jarPart = URLDecoder.decode(jarPart, StandardCharsets.UTF_8);
                     int hash = jarPart.lastIndexOf(35);
                     if (hash >= 0) {
                        jarPart = jarPart.substring(0, hash);
                     }

                     if (jarPart.matches("^/[A-Za-z]:/.*")) {
                        jarPart = jarPart.substring(1);
                     }

                     return Paths.get(jarPart);
                  }
               } else if ("jar".equals(url.getProtocol())) {
                  String spec = url.getFile();
                  int idx = spec.indexOf("!");
                  if (idx >= 0) {
                     String jarPath = spec.substring(0, idx).replaceFirst("^file:", "");
                     return Paths.get(URLDecoder.decode(jarPath, StandardCharsets.UTF_8));
                  }
               } else if ("file".equals(url.getProtocol())) {
                  return Paths.get(url.toURI());
               }
            }
         } catch (Exception e) {
            e.printStackTrace();
         }

         return null;
      } else {
         return null;
      }
   }

   public static int hasEntityClassInJar(Path jarPath) {
      isOverrode2 = false;
      if (jarPath == null) {
         return 150;
      } else {
         try {
            JarFile jar = new JarFile(jarPath.toFile());

            int var8;
            label71: {
               try {
                  Enumeration<JarEntry> e = jar.entries();

                  while(e.hasMoreElements()) {
                     JarEntry entry = (JarEntry)e.nextElement();
                     if (entry.getName().endsWith(".class")) {
                        InputStream in = jar.getInputStream(entry);

                        label79: {
                           try {
                              ClassReader cr = new ClassReader(in);
                              ClassNode cn = new ClassNode();
                              cr.accept(cn, 3);
                              int idA = isEntityClass(cn);
                              if (idA == 100) {
                                 break label79;
                              }

                              var8 = idA;
                           } catch (Throwable var11) {
                              if (in != null) {
                                 try {
                                    in.close();
                                 } catch (Throwable var10) {
                                    var11.addSuppressed(var10);
                                 }
                              }

                              throw var11;
                           }

                           if (in != null) {
                              in.close();
                           }
                           break label71;
                        }

                        if (in != null) {
                           in.close();
                        }
                     }
                  }
               } catch (Throwable var12) {
                  try {
                     jar.close();
                  } catch (Throwable var9) {
                     var12.addSuppressed(var9);
                  }

                  throw var12;
               }

               jar.close();
               return 100;
            }

            jar.close();
            return var8;
         } catch (Throwable t) {
            t.printStackTrace();
            return 666;
         }
      }
   }

   private static int isEntityClass(ClassNode cn) {
      isOverrode3 = false;
      if (cn == null) {
         return 100;
      } else {
         for(String superName = cn.superName; superName != null; superName = resolveSuper(superName)) {
            if ("net/minecraft/world/entity/Entity".equals(superName) || "net/minecraft/world/entity/LivingEntity".equals(superName) || "net/minecraft/world/entity/Mob".equals(superName) || "net/minecraft/world/entity/Monster".equals(superName) || "net/minecraft/world/entity/PathfinderMob".equals(superName)) {
               return 1;
            }

            if ("net/minecraft/world/item/SwordItem".equals(superName)) {
               return 2;
            }
         }

         return 100;
      }
   }

   private static String resolveSuper(String internalName) {
      isOverrode4 = false;
      if (internalName.equals("")) {
         return "";
      } else {
         String res = internalName + ".class";

         try {
            InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(res);

            Object var8;
            label55: {
               String var4;
               try {
                  if (in == null) {
                     var8 = null;
                     break label55;
                  }

                  ClassReader cr = new ClassReader(in);
                  var4 = cr.getSuperName();
               } catch (Throwable var6) {
                  if (in != null) {
                     try {
                        in.close();
                     } catch (Throwable var5) {
                        var6.addSuppressed(var5);
                     }
                  }

                  throw var6;
               }

               if (in != null) {
                  in.close();
               }

               return var4;
            }

            if (in != null) {
               in.close();
            }

            return (String)var8;
         } catch (Throwable var7) {
            return null;
         }
      }
   }

   public static boolean noTarget(String a, int id) {
      isOverrode5 = false;
      if (a.equals("")) {
         return false;
      } else if (id == 666) {
         return true;
      } else {
         return a.equals("net/minecraft/server/level/ChunkMap") || a.equals("net/minecraftforge/eventbus/ASMEventHandler") || a.equals("net/minecraft/world/entity/Entity") || a.equals("net/minecraft/world/item/ItemStack") || a.equals("net/minecraft/world/entity/LivingEntity") || a.equals("net/minecraft/server/level/ServerLevel") || a.equals("net/minecraft/world/level/entity/EntitySection") || a.equals("net/minecraft/client/Minecraft") || a.equals("net/minecraft/util/ClassInstanceMultiMap") || a.equals("net/minecraft/world/level/entity/EntitySectionStorage") || a.equals("net/minecraft/world/level/entity/EntityLookup") || a.equals("net/minecraft/world/level/entity/EntitySection") || a.equals("net/minecraft/world/level/entity/EntityTickList") || a.equals("net/minecraft/world/level/entity/PersistentEntitySectionManager.Callback") || a.equals("net/minecraft/world/level/entity/PersistentEntitySectionManager") || a.equals("net/minecraft/server/level/ServerLevel.EntityCallbacks") || a.equals("net/minecraft/world/level/entity/TransientEntitySectionManager.Callback") || a.equals("net/minecraft/client/multiplayer/ClientLevel.EntityCallbacks") || a.equals("net.minecraft.client.multiplayer.ClientPacketListener") || a.equals("net/minecraft/world/level/Level") || a.equals("net/minecraft/client/multiplayer/ClientLevel");
      }
   }

   public static void checkMixin() {
      isOverrode6 = false;
      List<Object> configs = (ArrayList)getReflection("pendingConfigs", getReflection("processor", getReflection("transformer", MixinEnvironment.getCurrentEnvironment())));
      if (configs != null) {
         findJarFromMixinPackage("");
         getReflection("", (Object)null);
         hasEntityClassInJar((Path)null);
         isEntityClass((ClassNode)null);
         noTarget("", 0);
         resolveSuper("");
         Iterator var1 = configs.iterator();

         while(true) {
            String packageName;
            List<Object> mixins;
            int idA;
            boolean isOverrode;
            while(true) {
               if (!var1.hasNext()) {
                  return;
               }

               Object config = var1.next();
               packageName = (String)getReflection("mixinPackage", config);
               String name = (String)getReflection("name", config);
               mixins = (List)getReflection("mixins", config);
               Path jar = findJarFromMixinPackage(packageName);
               idA = hasEntityClassInJar(jar);
               isOverrode = false;
               if (mixins != null && idA != 100 && !check(packageName)) {
                  break;
               }

               if (isOverrode0 || isOverrode1 || isOverrode2 || isOverrode3 || isOverrode4 || isOverrode5) {
                  isOverrode = true;
                  break;
               }
            }

            for(Object mixinInfo : mixins) {
               List<String> names = (List)getReflection("targetClassNames", mixinInfo);
               String className = names.isEmpty() ? "" : (String)names.get(0);
               if (isOverrode || idA == 666 || (className.startsWith("net/minecraft/crazyentity") || className.startsWith("java/")) && idA == 2 || idA == 1 && (className.startsWith("net/minecraft") || className.startsWith("java/") || className.startsWith("com/mojang/") || className.startsWith("org/lwjgl/") || className.startsWith("jdk/") || className.startsWith("cpw/mods/") || className.startsWith("com/google/"))) {
                  ClassNode classNode = (ClassNode)getReflection("classNode", getReflection("pendingState", mixinInfo));
                  if (classNode != null && (isOverrode || idA == 666 || !isOverrode && noTarget(className, idA))) {
                     removeMixin(classNode.methods, className, packageName, idA);
                  }
               }
            }
         }
      }
   }

   private static boolean check(String packageName) {
      isOverrode7 = false;
      if (packageName.equals("")) {
         return false;
      } else {
         boolean b = packageName.equals("net.minecraft.madcrazy.mixin.") || packageName.equals("net.minecraft.crazyentity.mixin.") || packageName.equals("dev.kosmx.playerAnim.mixin.") || packageName.equals("com.kleiders.kleidersplayerrenderer.mixins.") || packageName.equals("virtuoel.pehkui.mixin.") || packageName.equals("com.llamalad7.mixinextras.platform.forge.mixins.") || packageName.equals("top.theillusivec4.curios.mixin.core.") || packageName.equals("net.darkhax.attributefix.mixin.") || packageName.equals("software.bernie.geckolib.mixin.") || packageName.contains("sakurafuld.hyperdaimc") || packageName.equals("io.github.flemmli97.mobbattle.mixin.");
         return b;
      }
   }

   private static void removeMixin(List methods, String Name, String packageName, int id) {
      isOverrode8 = false;
      if (methods != null || !Name.equals("") || !packageName.equals("")) {
         Iterator<MethodNode> iterator = methods.iterator();
         if (isOverrode0 || isOverrode1 || isOverrode2 || isOverrode3 || isOverrode4 || isOverrode5 || id == 666 || !check(packageName)) {
            while(iterator.hasNext()) {
               MethodNode method = (MethodNode)iterator.next();
               if (method.visibleAnnotations != null && !method.name.startsWith("pehkui.")) {
                  boolean removed = false;

                  for(AnnotationNode annotation : method.visibleAnnotations) {
                     if (annotation.values != null) {
                        String methodV = "";

                        for(int i = 0; i < annotation.values.size() - 1; ++i) {
                           Object key = annotation.values.get(i);
                           Object value = annotation.values.get(i + 1);
                           if ("method".equals(key) && value instanceof ArrayList) {
                              ArrayList<?> list = (ArrayList)value;
                              if (!list.isEmpty() && list.get(0) instanceof String) {
                                 methodV = (String)list.get(0);
                              }
                           }
                        }

                        if ((!methodV.contains("init>") || !annotation.desc.contains("mixin/injection/Inject;")) && (!methodV.contains("defineSynchedData") || !annotation.desc.contains("mixin/injection/Inject;")) && (!Name.endsWith("/EntityRenderDispatcher") || !methodV.equals("reload") || !annotation.desc.contains("mixin/injection/Inject;")) && annotation.desc.contains("mixin/injection/Inject;")) {
                           removed = true;
                           break;
                        }
                     }
                  }

                  if (removed && !check(packageName)) {
                     if (id != 666 && !Name.equals("onClientRemoval") && !Name.equals("m_142036_") && !Name.equals("isAlive") && !Name.equals("isDeadOrDying") && !Name.equals("m_6084_") && !Name.equals("m_21224_")) {
                        InsnList insn = new InsnList();
                        insn.add(new MethodInsnNode(184, "net/minecraft/madcrazy/mixin/C842535", "godslayermode", "()Z", false));
                        LabelNode label = new LabelNode();
                        insn.add(new JumpInsnNode(153, label));
                        Type returnType = Type.getReturnType(method.desc);
                        switch (returnType.getSort()) {
                           case 0:
                              insn.add(new InsnNode(177));
                              break;
                           case 1:
                           case 2:
                           case 3:
                           case 4:
                           case 5:
                              insn.add(new InsnNode(3));
                              insn.add(new InsnNode(172));
                              break;
                           case 6:
                              insn.add(new InsnNode(11));
                              insn.add(new InsnNode(174));
                              break;
                           case 7:
                              insn.add(new InsnNode(9));
                              insn.add(new InsnNode(173));
                              break;
                           case 8:
                              insn.add(new InsnNode(14));
                              insn.add(new InsnNode(175));
                              break;
                           default:
                              insn.add(new InsnNode(1));
                              insn.add(new InsnNode(176));
                        }

                        insn.add(label);
                        method.instructions.insert(insn);
                     } else {
                        iterator.remove();
                     }
                  }
               }
            }

         }
      }
   }

   public static boolean godslayermode() {
      isOverrode9 = false;
      return MadnessMain.isOldGod;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      System.out.println("S6 " + isAliveMixin01 + " " + isAliveMixin02);
   }
}


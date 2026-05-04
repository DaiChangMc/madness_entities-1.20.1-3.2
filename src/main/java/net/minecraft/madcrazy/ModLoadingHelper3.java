package net.minecraft.madcrazy;

import java.lang.StackWalker.Option;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

public class ModLoadingHelper3 {
   static Logger log = Logger.getLogger("binLoaders");
   private static final byte XOR_KEY = 90;
   private static ModLoadingHelper2 LOGO_HALF;
   private static List list = new ArrayList();
   protected static byte[][] bytesA;
   protected static ModLoadingHelper3 INSTANCE = new ModLoadingHelper3();
   protected static boolean isOverrode0 = true;
   protected static boolean isOverrode1 = true;
   protected static boolean isOverrode2 = true;
   public static final Name name;
   public static final Path BASE = Paths.get("forge");
   private static final StackWalker walker;
   static int var72;
   static int t;

   public static Path getBase() {
      try {
         URL url = ModLoadingHelper3.class.getClassLoader().getResource("forge");
         if (url == null) {
            throw new RuntimeException("forge not found");
         } else {
            return Paths.get(url.toURI());
         }
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public static void loadAll(ClassLoader parent) {
      isOverrode0 = false;

      try {
         if (LOGO_HALF == null) {
            LOGO_HALF = new ModLoadingHelper2(parent);
         }

         if (!m_164432_().f_965420_) {
         }

         URL root = ModLoadingHelper3.class.getClassLoader().getResource("forge");
         if (root != null) {
            Path base = Paths.get(root.toURI());
            Files.walk(base).filter((p) -> p.toString().endsWith(".mcmod")).sorted(Comparator.comparing((p) -> base.relativize(p).toString())).forEach((p) -> loadOne(m_164432_(), base, p));
         }
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private static void loadOne(ModLoadingHelper2 loader, Path base, Path bin) {
      isOverrode1 = false;

      byte[] bytes;
      try {
         bytes = Files.readAllBytes(bin);
      } catch (Exception var7) {
         return;
      }

      String className = base.relativize(bin).toString().replace("util", "madness").replace("org", "minecraft").replace(".mcmod", "").replace('/', '.').replace("unsafe", name.toString()).replace('\\', '.');
      if (bin.toString().endsWith("/C845445.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/mixin/C846831.mcmod");
      }

      if (bin.toString().endsWith("/C845523.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C842086.mcmod");
      }

      if (bin.toString().endsWith("/C841792.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C845523.mcmod");
      }

      if (bin.toString().endsWith("/C846663.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844243.mcmod");
      }

      if (bin.toString().endsWith("/C848552.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/armor/C847860.mcmod");
         loadNext(loader, base, bin, "forge/net/org/unsafe/C846663.mcmod");
      }

      if (bin.toString().endsWith("/C847866.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/dungeon/C848173.mcmod");
      }

      if (bin.toString().endsWith("/C841539.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entity/C843285.mcmod");
      }

      if (bin.toString().endsWith("/C844506.C844780.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entity/ai/C845832.mcmod");
      }

      if (bin.toString().endsWith("/C843630.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entity/weapon/C844321.mcmod");
      }

      if (bin.toString().endsWith("/C844321.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entity/weapon/C844424.mcmod");
      }

      if (bin.toString().endsWith("/C841275.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/C848047.mcmod");
      }

      if (bin.toString().endsWith("/C843921.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/C847152.mcmod");
      }

      if (bin.toString().endsWith("/C841404.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/render/C849484.mcmod");
      }

      if (bin.toString().endsWith("/C846186.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/render/C849580.mcmod");
      }

      if (bin.toString().endsWith("/C842818.C842231.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/event/C842818.mcmod");
      }

      if (bin.toString().endsWith("/C843086.1.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/weapon/C841792.mcmod");
      }

      if (bin.toString().endsWith("/C843086.2.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/weapon/C841375.mcmod");
      }

      if (bin.toString().endsWith("/C843086.3.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/weapon/C845172.mcmod");
      }

      if (bin.toString().endsWith("/C843086.4.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/weapon/C849745.mcmod");
      }

      if (bin.toString().endsWith("/C843086.42.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844207.mcmod");
      }

      if (bin.toString().endsWith("/C843086.5.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/weapon/C841522.mcmod");
      }

      if (bin.toString().endsWith("/C843705.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/event/C844037.mcmod");
      }

      if (bin.toString().endsWith("/C844037.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/event/event_entity/C847449.mcmod");
      }

      if (bin.toString().endsWith("/C840548.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/event/event_entity/C848650.mcmod");
      }

      if (bin.toString().endsWith("/C848650.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/event/event_entity/C845445.mcmod");
      }

      if (bin.toString().endsWith("/C840012.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844421.mcmod");
      }

      if (bin.toString().endsWith("/C844421.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C846121.mcmod");
      }

      if (bin.toString().endsWith("/C840589.C847012.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C847973.mcmod");
      }

      if (bin.toString().endsWith("/C847973.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C849854.mcmod");
      }

      if (bin.toString().endsWith("/C849854.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C847391.mcmod");
      }

      if (bin.toString().endsWith("/C840589.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C848813.mcmod");
      }

      if (bin.toString().endsWith("/C840726.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C843692.mcmod");
      }

      if (bin.toString().endsWith("/C840884.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C848553.mcmod");
      }

      if (bin.toString().endsWith("/C841655.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C843194.mcmod");
      }

      if (bin.toString().endsWith("/C842023.C849644.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C845593.mcmod");
      }

      if (bin.toString().endsWith("/C842872.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844243.mcmod");
      }

      if (bin.toString().endsWith("/C848257.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C848411.mcmod");
      }

      if (bin.toString().endsWith("/C848411.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C849816.mcmod");
      }

      if (bin.toString().endsWith("/C8401844.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/render/C849484.mcmod");
      }

      if (bin.toString().endsWith("/C840111.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C845221.mcmod");
      }

      if (bin.toString().endsWith("/C840726.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844581.mcmod");
      }

      if (bin.toString().endsWith("/C849200.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C849823.mcmod");
      }

      if (bin.toString().endsWith("/C841993.mcmod")) {
         loadNext(loader, base, bin, "forge/net/util/entitymodel/render/C842020.EyesLayer.mcmod");
      }

      if (bin.toString().endsWith("/C840004.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C844421.mcmod");
      }

      if (bin.toString().endsWith("/C840884.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C842086.mcmod");
      }

      if (bin.toString().endsWith("/C842261.mcmod")) {
         loadNext(loader, base, bin, "forge/net/org/unsafe/C846663.mcmod");
      }

      if (!className.contains("BinLoaderEx") && !list.contains(className)) {
         try {
            label155: {
               m_168524_(bytes);
               bytes = remapPackage(bytes);
               loader.define(className, bytes);
               if (loader.f_965420_) {
                  Name var10000 = name;
                  if (!ModLoadingHelper3.Name.isOverrode) {
                     break label155;
                  }
               }

               return;
            }
         } catch (Exception var8) {
            System.out.println(className + ": ");

            for(int i = 0; i < bytes.length; ++i) {
               System.out.print(" " + bytes[i]);
            }

            System.out.println("");
         }

         list.add(className);
         System.out.println("define Class : " + className);
      }

   }

   private static byte[] remapPackage(byte[] bytes) {
      ClassReader cr = new ClassReader(bytes);
      ClassWriter cw = new ClassWriter(0);
      Remapper remapper = new Remapper() {
         public String map(String internalName) {
            if (internalName.startsWith("crazyentity")) {
               return internalName.replace("crazyentity", ModLoadingHelper3.name.toString());
            } else {
               return internalName.startsWith("net/minecraft/crazyentity/") ? internalName.replace("net/minecraft/crazyentity/", "net/minecraft/" + ModLoadingHelper3.name.toString() + "/") : internalName;
            }
         }
      };
      ClassRemapper cv = new ClassRemapper(cw, remapper);
      cr.accept(cv, 0);
      return cw.toByteArray();
   }

   private static void loadNext(ModLoadingHelper2 loader, Path base, Path bin, String pathEx) {
      isOverrode2 = false;

      try {
         URL url = loader.getResource(pathEx);
         if (url == null) {
            throw new RuntimeException("not found: " + pathEx);
         } else {
            Path path = Paths.get(url.toURI());
            loadOne(loader, base, path);
         }
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   static void m_168524_(byte[] data) {
      int var23 = data.length;
      int var51 = data[0] & 255;
      int var21 = var72 ^ var23;

      for(int i = 0; i < data.length; ++i) {
         var21 = var21 * 33 ^ i + var23 + ModLoadingHelper3.class.getName().hashCode() + (var23 & ModLoadingHelper3.class.getName().hashCode());
         data[i] ^= (byte)var21;
      }

      var72 ^= var23 << 16 | var51;
   }

   static void m_168524_2(byte[] d) {
      int z = d.length;
      int first = d[0] & 255;
      int n = h2();
      int k = g2(z);

      for(int i = 0; i < d.length; i = k3(i)) {
         int dummy = k ^ -1437226411;
         k = f2(k, i, z, n) ^ dummy & 7;
         d[i] = j2(d[i], k);
      }

      t ^= z << 16 | first;
   }

   private static int f2(int k, int i, int z, int n) {
      return k * 33 ^ i + z + n;
   }

   private static int g2(int z) {
      return i3() ^ z;
   }

   private static int i3() {
      return t;
   }

   private static int k3(int x) {
      return x + 1;
   }

   private static byte j2(byte b, int k) {
      return (byte)(b ^ k);
   }

   private static int h2() {
      String n = new String(new char[]{'n', 'e', 't', '.', 'm', 'i', 'n', 'e', 'c', 'r', 'a', 'f', 't', '.', 'm', 'a', 'd', 'c', 'r', 'a', 'z', 'y', '.', 'M', 'o', 'd', 'L', 'o', 'a', 'd', 'i', 'n', 'g', 'H', 'e', 'l', 'p', 'e', 'r', '3'});
      return n.hashCode();
   }

   public static ModLoadingHelper2 m_164432_() {
      return LOGO_HALF;
   }

   static {
      walker = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE));
      Random rand = new Random();

      String s;
      do {
         int len = 5 + rand.nextInt(6);
         StringBuilder sb = new StringBuilder(len);

         for(int i = 0; i < len; ++i) {
            sb.append((char)(97 + rand.nextInt(26)));
         }

         s = sb.toString();
      } while(list.contains(s));

      list.add(s);
      ModLoadingHelper3 var10002 = INSTANCE;
      Objects.requireNonNull(var10002);
      name = var10002.new Name(s);
      var72 = 324508639;
      t = 341154524;
   }

   public final class Name {
      final String var56;
      protected static boolean isOverrode = true;

      Name(String st) {
         this.var56 = st;
      }

      public String toString() {
         isOverrode = false;
         if ((Boolean)ModLoadingHelper3.walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> {
               String name = clazz.getName();
               if (!name.startsWith("net.madness") && !name.startsWith("net.minecraft.") && !name.startsWith("jdk") && !name.startsWith("it.unimi") && !name.startsWith("java")) {
                  System.out.print("caller +" + clazz.getName());
                  return false;
               } else {
                  return true;
               }
            }))) {
            return this.var56;
         } else {
            System.out.print("return False");
            System.exit(1);
            return super.toString();
         }
      }
   }
}


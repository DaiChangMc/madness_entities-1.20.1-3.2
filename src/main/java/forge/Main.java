import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public class Main {
   private static String name = "ModelCrazyKnight";
   static boolean hasName;
   private static int has;
   private static boolean classObf = true;
   static final Path SOURCE_DIR = Paths.get("src/main/java/net");
   static final Path DEST_DIR = Paths.get("src/main/java/obf/net");

   public static void main(String[] args) throws Exception {
      getString();
   }

   public static String enc(String plainText) {
      try {
         Cipher cipher = Cipher.getInstance("AES");
         SecretKeySpec key = new SecretKeySpec("Pig2dummykeyPig2".getBytes(StandardCharsets.UTF_8), "AES");
         cipher.init(1, key);
         byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
         System.out.println("ENC = " + Base64.getEncoder().encodeToString(encrypted));
         return Base64.getEncoder().encodeToString(encrypted);
      } catch (Exception var4) {
         return "";
      }
   }

   public static String dec(String cipherText) {
      try {
         Cipher cipher = Cipher.getInstance("AES");
         SecretKeySpec key = new SecretKeySpec("Pig2dummykeyPig2".getBytes(StandardCharsets.UTF_8), "AES");
         cipher.init(2, key);
         byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(cipherText));
         String s = new String(decrypted, StandardCharsets.UTF_8);
         System.out.println("DEC = " + s);
         return s;
      } catch (Exception e) {
         e.printStackTrace();
         return "";
      }
   }

   public static void getString() {
      Path root = Paths.get("src/main/");

      try {
         Stream<Path> paths = Files.walk(root);

         try {
            paths.filter((p) -> p.toString().endsWith(".java")).forEach(Main::checkFile);
         } catch (Throwable var5) {
            if (paths != null) {
               try {
                  paths.close();
               } catch (Throwable var4) {
                  var5.addSuppressed(var4);
               }
            }

            throw var5;
         }

         if (paths != null) {
            paths.close();
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      System.out.println("end   count : " + has);
   }

   private static void checkFile(Path file) {
      try {
         List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

         for(int i = 0; i < lines.size(); ++i) {
            String line = (String)lines.get(i);
            if (line.contains("LOGGER")) {
               hasName = true;
               ++has;
               System.out.printf("FOUND in %s (line %d): %s%n\n", file, i + 1, line.trim());
            }
         }
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   public static void changeFile() throws IOException {
      Stream<Path> stream = Files.walk(SOURCE_DIR);

      try {
         stream.filter((path) -> path.toString().endsWith(".java")).forEach(Main::processFile);
      } catch (Throwable var5) {
         if (stream != null) {
            try {
               stream.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }
         }

         throw var5;
      }

      if (stream != null) {
         stream.close();
      }

      String mappingPath = "obf\\obf_map_class.txt";
      boolean isObf = classObf;
      String targetDirectory = "src\\main\\java\\obf\\net";
      Map<String, String> obfMap = loadObfuscationMap(mappingPath, isObf);
      Files.walk(Paths.get(targetDirectory)).filter((path) -> Files.isRegularFile(path, new LinkOption[0]) && path.toString().endsWith(".java")).forEach((path) -> {
         try {
            String code = Files.readString(path);
            String obfuscated = obfuscateCode(code, obfMap);
            Files.writeString(path, obfuscated);
            System.out.println((isObf ? "難読化" : "解読") + "済み: " + String.valueOf(path));
         } catch (IOException e) {
            PrintStream var10000 = System.err;
            String var10001 = String.valueOf(path);
            var10000.println("エラー: " + var10001 + " - " + e.getMessage());
         }

      });
   }

   private static void processFile(Path sourceFile) {
      try {
         String fileName = sourceFile.getFileName().toString().replace(".java", "");
         String mappingPath = "obf\\obf_map_class.txt";
         boolean isObf = classObf;
         Map<String, String> obfMap = loadObfuscationMap(mappingPath, isObf);
         String newClassName = (String)obfMap.getOrDefault(fileName, fileName);
         Path relative = SOURCE_DIR.relativize(sourceFile);
         Path newRelative = relative.resolveSibling(newClassName + ".java");
         Path destFile = DEST_DIR.resolve(newRelative);
         PrintStream var10000 = System.out;
         String var10001 = String.valueOf(relative);
         var10000.println("relative " + var10001 + "   destFile : " + String.valueOf(destFile));
         Files.createDirectories(destFile.getParent());
         String content = Files.readString(sourceFile);
         if (!fileName.equals(newClassName)) {
            content = content.replace("public class " + fileName, "public class " + newClassName);
            content = content.replace("class " + fileName, "class " + newClassName);
         }

         content = content.replaceAll("import net." + fileName, "import net." + newClassName);
         Files.writeString(destFile, content);
         System.out.printf("Converted: %s → %s%n", sourceFile.getFileName(), destFile.getFileName());
      } catch (IOException e) {
         System.err.println("Error processing: " + String.valueOf(sourceFile));
         e.printStackTrace();
      }

   }

   public static void changeMethodsToObf() throws IOException {
      String mappingPath = "obf\\obf_map.txt";
      String targetDirectory = "src\\main\\java\\net";
      boolean isObf = loadObf("obf\\is.txt").equals("true");
      Map<String, String> obfMap = loadObfuscationMap(mappingPath, isObf);
      Files.walk(Paths.get(targetDirectory)).filter((path) -> Files.isRegularFile(path, new LinkOption[0]) && path.toString().endsWith(".java")).forEach((path) -> {
         try {
            String code = Files.readString(path);
            String obfuscated = obfuscateCode(code, obfMap);
            Files.writeString(path, obfuscated);
            System.out.println((isObf ? "難読化" : "解読") + "済み: " + String.valueOf(path));
         } catch (IOException e) {
            PrintStream var10000 = System.err;
            String var10001 = String.valueOf(path);
            var10000.println("エラー: " + var10001 + " - " + e.getMessage());
         }

      });
      String st = "" + !isObf;
      Files.write(Paths.get("obf\\is.txt"), st.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
      System.out.println("全ファイルの" + (isObf ? "難読化" : "解読") + "が完了しました。");
   }

   private static String loadObf(String txtPath) throws IOException {
      String map = "";
      BufferedReader br = new BufferedReader(new FileReader(txtPath));

      String line;
      try {
         while((line = br.readLine()) != null) {
            map = line;
         }
      } catch (Throwable var6) {
         try {
            br.close();
         } catch (Throwable var5) {
            var6.addSuppressed(var5);
         }

         throw var6;
      }

      br.close();
      return map;
   }

   private static Map loadObfuscationMap(String txtPath, boolean isObf) throws IOException {
      Map<String, String> map = new HashMap();
      BufferedReader br = new BufferedReader(new FileReader(txtPath));

      String line;
      try {
         while((line = br.readLine()) != null) {
            String[] parts = line.split("@", 2);
            if (parts.length == 2) {
               if (isObf) {
                  map.put(parts[0].trim(), parts[1].trim());
               } else {
                  map.put(parts[1].trim(), parts[0].trim());
               }
            }
         }
      } catch (Throwable var7) {
         try {
            br.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      br.close();
      return map;
   }

   private static String obfuscateCode(String code, Map obfMap) {
      for(Map.Entry entry : obfMap.entrySet()) {
         String original = (String)entry.getKey();
         String obfuscated = (String)entry.getValue();
         code = code.replaceAll("\\b" + Pattern.quote(original) + "\\b", obfuscated);
      }

      return code;
   }

   private static void checkFile() {
      File file = new File("src\\main\\resources\\assets\\madness\\magic_house.nbt");

      for(int i = 0; i < 11; ++i) {
         switch (i) {
            case 1:
               file = new File("src\\main\\resources\\assets\\madness\\illager_lair.nbt");
            default:
               toNBT(file);
         }
      }

   }

   public static void toNBT(File file) {
      try {
         FileInputStream fis = new FileInputStream(file);

         CompoundTag root;
         try {
            root = NbtIo.readCompressed(fis);
         } catch (Throwable var10) {
            try {
               fis.close();
            } catch (Throwable var8) {
               var10.addSuppressed(var8);
            }

            throw var10;
         }

         fis.close();
         String beforeString = "crazymonsters:dungeon_brick";
         String afterString = "madness:dungeon_brick";
         replaceBlockIDs(root, beforeString, afterString);
         FileOutputStream fos = new FileOutputStream(file);

         try {
            NbtIo.writeCompressed(root, fos);
         } catch (Throwable var9) {
            try {
               fos.close();
            } catch (Throwable var7) {
               var9.addSuppressed(var7);
            }

            throw var9;
         }

         fos.close();
         System.out.println(file.getName() + " の BlockID 置換が完了しました。");
      } catch (IOException e) {
         e.printStackTrace();
      }

   }

   private static void replaceBlockIDs(Tag tag, String oldID, String newID) {
      if (tag instanceof CompoundTag compound) {
         for(String key : compound.getAllKeys()) {
            Tag value = compound.get(key);
            if (value instanceof StringTag stringTag) {
               if (stringTag.getAsString().equals(oldID)) {
                  compound.putString(key, newID);
               }
            } else {
               replaceBlockIDs(value, oldID, newID);
            }
         }
      } else if (tag instanceof ListTag list) {
         for(int i = 0; i < list.size(); ++i) {
            replaceBlockIDs(list.get(i), oldID, newID);
         }
      }

   }

   public static void changeModelTo1_16_5to1_20() throws IOException {
      File dir = new File("model\\base");
      if (dir.exists() && dir.isDirectory()) {
         File[] javaFiles = dir.listFiles((d, name) -> name.endsWith(".java"));
         if (javaFiles != null && javaFiles.length != 0) {
            System.out.println("model/base 内の .java ファイル一覧:");

            for(File f : javaFiles) {
               System.out.println("- " + f.getName());
               String Bname = f.getName();
               name = Bname.contains(".") ? Bname.substring(0, Bname.lastIndexOf(46)) : Bname;
               load();
            }

         } else {
            System.out.println("Javaファイルが見つかりませんでした。");
         }
      } else {
         System.out.println("model/base ディレクトリが存在しません。");
      }
   }

   public static void load() throws IOException {
      File input = new File("model\\base\\" + Main.name + ".java");
      BufferedReader reader = new BufferedReader(new FileReader(input));
      Map<String, PartInfo> parts = new LinkedHashMap();
      new ArrayList();

      String line;
      while((line = reader.readLine()) != null) {
         Matcher mNew = Pattern.compile("this\\.(\\w+) = new ModelRenderer\\([^,]*?,\\s*(-?\\d+),\\s*(-?\\d+)\\)").matcher(line);
         if (mNew.find()) {
            String name = mNew.group(1);
            PartInfo pi = new PartInfo();
            pi.name = name;
            String var10001 = mNew.group(2);
            pi.texOffs = var10001 + ", " + mNew.group(3);
            parts.put(name, pi);
            System.out.println(Main.name + " : " + name);
         }

         Matcher mPos = Pattern.compile("this\\.(\\w+)\\.setPos\\(([^)]+)\\);").matcher(line);
         if (mPos.find()) {
            String name = mPos.group(1);
            if (parts.containsKey(name)) {
               ((PartInfo)parts.get(name)).pos = mPos.group(2);
            }
         }

         Matcher mBox = Pattern.compile("this\\.(\\w+)\\.addBox\\(([^)]+)\\);").matcher(line);
         if (mBox.find()) {
            String name = mBox.group(1);
            if (parts.containsKey(name)) {
               ((PartInfo)parts.get(name)).addBox = mBox.group(2);
            }
         }

         Matcher mRot = Pattern.compile("this\\.setRotateAngle\\((\\w+), ([^,]+), ([^,]+), ([^)]+)\\);").matcher(line);
         if (mRot.find()) {
            String name = mRot.group(1);
            if (parts.containsKey(name)) {
               PartInfo var10000 = (PartInfo)parts.get(name);
               String var39 = mRot.group(2);
               var10000.rotation = var39 + ", " + mRot.group(3) + ", " + mRot.group(4);
            }
         }

         Matcher mChild = Pattern.compile("this\\.(\\w+)\\.addChild\\(this\\.(\\w+)\\);").matcher(line);
         if (mChild.find()) {
            String parent = mChild.group(1);
            String child = mChild.group(2);
            if (parts.containsKey(child)) {
               ((PartInfo)parts.get(child)).parent = parent;
            }
         }
      }

      Pattern texWidthPattern = Pattern.compile("this\\.texWidth\\s*=\\s*(\\d+);");
      Pattern texHeightPattern = Pattern.compile("this\\.texHeight\\s*=\\s*(\\d+);");
      int texWidth = 64;
      int texHeight = 64;
      BufferedReader reader2 = new BufferedReader(new FileReader(input));

      String line2;
      try {
         while((line2 = reader2.readLine()) != null) {
            Matcher w = texWidthPattern.matcher(line2);
            Matcher h = texHeightPattern.matcher(line2);
            if (w.find()) {
               texWidth = Integer.parseInt(w.group(1));
            }

            if (h.find()) {
               texHeight = Integer.parseInt(h.group(1));
            }
         }
      } catch (Throwable var16) {
         try {
            reader2.close();
         } catch (Throwable var15) {
            var16.addSuppressed(var15);
         }

         throw var16;
      }

      reader2.close();
      reader.close();
      File output = new File("model\\output\\" + Main.name + ".txt");
      PrintWriter writer = new PrintWriter(new FileWriter(output));
      writer.println("package net.madness.entitymodel;\n");
      writer.println("import com.mojang.blaze3d.vertex.PoseStack;");
      writer.println("import com.mojang.blaze3d.vertex.VertexConsumer;");
      writer.println("import net.madness.Reference;");
      writer.println("import net.minecraft.client.model.EntityModel;");
      writer.println("import net.minecraft.client.model.geom.ModelLayerLocation;");
      writer.println("import net.minecraft.client.model.geom.ModelPart;");
      writer.println("import net.minecraft.client.model.geom.PartPose;");
      writer.println("import net.minecraft.client.model.geom.builders.CubeListBuilder;");
      writer.println("import net.minecraft.client.model.geom.builders.LayerDefinition;");
      writer.println("import net.minecraft.client.model.geom.builders.MeshDefinition;");
      writer.println("import net.minecraft.client.model.geom.builders.PartDefinition;");
      writer.println("import net.minecraft.resources.ResourceLocation;");
      writer.println("import net.minecraft.world.entity.Entity;");
      writer.println("import net.minecraftforge.api.distmarker.Dist;");
      writer.println("import net.minecraftforge.api.distmarker.OnlyIn;\n");
      writer.println("@OnlyIn(Dist.CLIENT)");
      writer.println("public class ModelGorilla<T extends Entity> extends EntityModel<T> {");
      writer.println("public static final ModelLayerLocation LAYER_LOCATION =");
      writer.println("new ModelLayerLocation(new ResourceLocation(Reference.MODID, \"gorilla\"), \"main\");\n");

      for(PartInfo part : parts.values()) {
         String fieldName = part.name;
         writer.printf("    ModelPart %s;\n", fieldName);
      }

      writer.println("\npublic " + Main.name + "(ModelPart root) {");

      for(PartInfo part : parts.values()) {
         String fieldName = part.name;
         String accessorName = camelToSnake(fieldName);
         if (part.parent.equals("root")) {
            writer.printf("    this.%s = root.getChild(\"%s\");\n", fieldName, accessorName);
         } else {
            writer.printf("    this.%s = this.%s.getChild(\"%s\");\n", fieldName, part.parent, accessorName);
         }
      }

      writer.println("}");
      writer.println("public static LayerDefinition createBodyLayer() {");
      writer.println("    MeshDefinition mesh = new MeshDefinition();");
      writer.println("    PartDefinition root = mesh.getRoot();\n");

      for(PartInfo part : parts.values()) {
         String pose;
         if (part.rotation != null) {
            pose = String.format("PartPose.offsetAndRotation(%s, %s)", part.pos, part.rotation);
         } else {
            pose = String.format("PartPose.offset(%s)", part.pos);
         }

         writer.printf("    PartDefinition %sR = %sR.addOrReplaceChild(\"%s\", CubeListBuilder.create().texOffs(%s).addBox(%s), %s);\n\n", part.name.toLowerCase(), part.parent, part.name.toLowerCase(), part.texOffs, part.addBox, pose);
      }

      writer.printf("    return LayerDefinition.create(mesh, %d, %d);\n", texWidth, texHeight);
      writer.println("}\n");
      writer.println("@Override");
      writer.println("public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {");
      writer.println("\tbody.render(poseStack, buffer, packedLight, packedOverlay);");
      writer.println("}");
      writer.println("@Override");
      writer.println("public void setupAnim(T entityIn, float par1, float par2, float par3, float par4, float par5){");
      writer.println("}");
      writer.println("}");
      writer.close();
      System.out.println("変換完了：" + Main.name + ".txt に出力しました。");
   }

   private static String camelToSnake(String str) {
      return str.replaceAll("([a-z])([A-Z])", ".1_.2").toLowerCase();
   }

   static class PartInfo {
      String name;
      String texOffs;
      String addBox;
      String pos;
      String rotation;
      String parent = "root";
   }
}


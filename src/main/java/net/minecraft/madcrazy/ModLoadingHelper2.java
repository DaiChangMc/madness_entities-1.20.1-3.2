package net.minecraft.madcrazy;

import java.net.URL;
import java.security.CodeSource;
import java.security.PermissionCollection;
import java.security.ProtectionDomain;
import java.security.cert.Certificate;

public class ModLoadingHelper2 extends ClassLoader {
   public boolean f_965420_ = false;
   final ProtectionDomain enderDomain;

   public ModLoadingHelper2(ClassLoader parent) {
      super(parent);

      try {
         URL original = ModLoadingHelper2.class.getProtectionDomain().getCodeSource().getLocation();
         String path = original.toString();
         int index = path.indexOf("/mods");
         if (index != -1) {
            path = path.substring(0, index);
         }

         URL newUrl = new URL(path);
         CodeSource cs = new CodeSource(newUrl, (Certificate[])null);
         this.enderDomain = new ProtectionDomain(cs, (PermissionCollection)null);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public Class define(String name, byte[] bytes) {
      this.f_965420_ = true;
      return this.defineClass(name, bytes, 0, bytes.length, this.enderDomain);
   }
}


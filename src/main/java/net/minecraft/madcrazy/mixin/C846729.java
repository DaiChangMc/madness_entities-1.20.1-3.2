package net.minecraft.madcrazy.mixin;

import java.lang.StackWalker.Option;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({NaturalSpawner.class})
public abstract class C846729 {
   private static final StackWalker walker;

   @Inject(
      method = {"spawnForChunk"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void spawnForChunk(ServerLevel p_47030_, LevelChunk p_47031_, NaturalSpawner.SpawnState p_47032_, boolean p_47033_, boolean p_47034_, boolean p_47035_, CallbackInfo cir) {
      if ((Boolean)walker.walk((frames) -> frames.skip(0L).limit(20L).map(StackWalker.StackFrame::getDeclaringClass).anyMatch((clazz) -> {
            String name = clazz.getName();
            return name.contains("C84") || !name.startsWith("net.minecraft.") && !name.startsWith("jdk") && !name.startsWith("it.unimi") && !name.startsWith("java");
         }))) {
         System.out.println(Thread.currentThread());
         cir.cancel();
      }

   }

   static {
      walker = StackWalker.getInstance(Set.of(Option.RETAIN_CLASS_REFERENCE));
   }
}


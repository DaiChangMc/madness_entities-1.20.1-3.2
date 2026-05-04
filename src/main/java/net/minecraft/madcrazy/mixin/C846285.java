package net.minecraft.madcrazy.mixin;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.NoSuchElementException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap.MapIterator"}
)
public abstract class C846285 {
   @Shadow
   private IntArrayList wrapped;
   @Shadow
   private int pos;
   @Shadow
   private int c;

   @Inject(
      method = {"nextEntry"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void guardWrappedNull(CallbackInfoReturnable cir) {
      if (this.pos < 0 && this.wrapped == null) {
         this.c = 0;
         throw new NoSuchElementException("Forge workaround: wrapped was null (preventing fastutil NPE)");
      }
   }
}


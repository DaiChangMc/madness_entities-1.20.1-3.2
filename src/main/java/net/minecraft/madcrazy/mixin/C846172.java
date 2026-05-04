package net.minecraft.madcrazy.mixin;

import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LegacyRandomSource.class})
public abstract class C846172 {
   @Shadow
   private AtomicLong seed;

   @Inject(
      method = {"next(I)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void madness.overrideNext(int bits, CallbackInfoReturnable cir) {
      long ..1 = this.seed.get();
      long ..2 = ..1 * 25214903917L + 11L & 281474976710655L;
      this.seed.compareAndSet(..1, ..2);
      cir.setReturnValue((int)(..2 >> 48 - bits));
   }
}


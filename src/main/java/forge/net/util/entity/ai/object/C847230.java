package net.madness.entity.ai.object;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public class C847230 {
   private double motionX;
   private double motionY;
   private double motionZ;

   public C847230() {
   }

   public C847230(double d, double e) {
      this.motionX = d;
      this.motionY = (double)0.0F;
      this.motionZ = e;
   }

   public C847230(double d, double de, double e) {
      this.motionX = d;
      this.motionY = de;
      this.motionZ = e;
   }

   public static void handle(C847230 message, Supplier ctx) {
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
      ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> {
         Player player = ((NetworkEvent.Context)ctx.get()).getSender();
         player.setDeltaMovement(message.motionX, player.getDeltaMovement().y, message.motionZ);
      });
   }

   public static C847230 decode(FriendlyByteBuf packet) {
      C847230 message = new C847230();
      message.motionX = packet.readDouble();
      message.motionZ = packet.readDouble();
      return message;
   }

   public static void encode(C847230 message, FriendlyByteBuf packet) {
      packet.writeDouble(message.motionX);
      packet.writeDouble(message.motionZ);
   }
}


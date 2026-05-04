package net.madness.entity.ai.object;

import java.util.function.Supplier;
import net.madness.event.event_entity.C842411;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class C845193 {
   private boolean cancel;
   private int id;

   public C845193() {
   }

   public C845193(boolean cancel, int id) {
      this.cancel = cancel;
      this.id = id;
      C842411.logger.warn("canceled");
   }

   public static void handle(C845193 message, Supplier ctx) {
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
      if (((NetworkEvent.Context)ctx.get()).getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
         ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> C842411.setInput(message.cancel, message.id));
      }
   }

   public static C845193 decode(FriendlyByteBuf packet) {
      C845193 message = new C845193();
      message.cancel = packet.readBoolean();
      message.id = packet.readInt();
      return message;
   }

   public static void encode(C845193 message, FriendlyByteBuf packet) {
      packet.writeBoolean(message.cancel);
      packet.writeInt(message.id);
   }
}


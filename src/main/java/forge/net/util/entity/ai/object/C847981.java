package net.madness.entity.ai.object;

import java.util.function.Supplier;
import net.madness.event.event_entity.C842411;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class C847981 {
   private double x;
   private double y;
   private double z;
   private int entityId;

   public C847981() {
   }

   public C847981(double addX, double addY, double addZ, int entityId) {
      this.x = addX;
      this.y = addY;
      this.z = addZ;
      this.entityId = entityId;
   }

   public static void handle(C847981 message, Supplier ctx) {
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
      if (((NetworkEvent.Context)ctx.get()).getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
         ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> {
            Entity player = Minecraft.getInstance().level.getEntity(message.entityId);
            if (player instanceof Player) {
               C842411.addMotion(player, player.getDeltaMovement().x + message.x, player.getDeltaMovement().y + message.y, player.getDeltaMovement().z + message.z);
            }

         });
      }
   }

   public static C847981 decode(FriendlyByteBuf packet) {
      C847981 message = new C847981();
      message.x = packet.readDouble();
      message.y = packet.readDouble();
      message.z = packet.readDouble();
      message.entityId = packet.readInt();
      return message;
   }

   public static void encode(C847981 message, FriendlyByteBuf packet) {
      packet.writeDouble(message.x);
      packet.writeDouble(message.y);
      packet.writeDouble(message.z);
      packet.writeInt(message.entityId);
   }
}


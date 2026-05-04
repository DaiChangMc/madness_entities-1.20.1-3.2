package net.madness.entity.ai.object;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class C840844 {
   private int entityId;
   private float rotationyaw;
   private float rotationpitch;

   public C840844() {
   }

   public C840844(int entityId, float yaw, float pitch) {
      this.entityId = entityId;
      this.rotationyaw = yaw;
      this.rotationpitch = pitch;
   }

   public static void handle(C840844 message, Supplier ctx) {
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
      if (((NetworkEvent.Context)ctx.get()).getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
         ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null) {
               Entity entity = mc.level.getEntity(message.entityId);
               if (entity instanceof Player) {
                  Player player = (Player)entity;
                  player.setYRot(message.rotationyaw);
                  player.setXRot(message.rotationpitch);
               }

            }
         });
      }
   }

   public static C840844 decode(FriendlyByteBuf packet) {
      C840844 message = new C840844();
      message.entityId = packet.readInt();
      message.rotationyaw = packet.readFloat();
      message.rotationpitch = packet.readFloat();
      return message;
   }

   public static void encode(C840844 message, FriendlyByteBuf packet) {
      packet.writeInt(message.entityId);
      packet.writeFloat(message.rotationyaw);
      packet.writeFloat(message.rotationpitch);
   }
}


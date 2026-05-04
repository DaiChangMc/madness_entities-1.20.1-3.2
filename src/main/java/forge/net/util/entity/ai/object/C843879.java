package net.madness.entity.ai.object;

import java.util.Iterator;
import java.util.function.Supplier;
import net.madness.event.C843086;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class C843879 {
   private int entityId;
   private boolean remove;

   public C843879() {
   }

   public C843879(int entityId, boolean remove) {
      this.entityId = entityId;
      this.remove = remove;
   }

   public static void handle(C843879 message, Supplier ctx) {
      ((NetworkEvent.Context)ctx.get()).setPacketHandled(true);
      if (((NetworkEvent.Context)ctx.get()).getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
         ((NetworkEvent.Context)ctx.get()).enqueueWork(() -> {
            Entity player = Minecraft.getInstance().level.getEntity(message.entityId);
            if (player != null && player instanceof LivingEntity) {
               try {
                  if (player.isShiftKeyDown()) {
                     Iterator<MobEffectInstance> it = ((LivingEntity)player).getActiveEffects().iterator();

                     while(it.hasNext()) {
                        MobEffect ef = ((MobEffectInstance)it.next()).getEffect();
                        ((LivingEntity)player).removeEffectNoUpdate(ef);
                     }
                  } else {
                     Iterator<MobEffectInstance> iterator2 = ((LivingEntity)player).getActiveEffectsMap().values().iterator();

                     while(iterator2.hasNext()) {
                        MobEffectInstance effect = (MobEffectInstance)iterator2.next();
                        boolean flag1 = effect == new MobEffectInstance((MobEffect)C843086.ANTICHEATING.get()) || effect == new MobEffectInstance((MobEffect)C843086.BROKEN.get());
                        if (!flag1 && effect != null) {
                           if (effect.getEffect().getClass().getName().startsWith("net.minecraft.")) {
                              effect.getEffect().removeAttributeModifiers((LivingEntity)player, ((LivingEntity)player).getAttributes(), effect.getAmplifier());
                           }

                           iterator2.remove();
                        }
                     }
                  }
               } catch (Exception ex) {
                  ex.printStackTrace();
               }

               try {
                  if (!(player instanceof Player) && message.remove) {
                     player.setRemoved(RemovalReason.DISCARDED);
                     Minecraft.getInstance().level.removeEntity(message.entityId, RemovalReason.DISCARDED);
                  }
               } catch (Exception ex) {
                  ex.printStackTrace();
               }
            } else if (player != null && message.remove) {
               try {
                  player.setRemoved(RemovalReason.DISCARDED);
                  Minecraft.getInstance().level.removeEntity(message.entityId, RemovalReason.DISCARDED);
               } catch (Exception ex) {
                  ex.printStackTrace();
               }
            }

         });
      }
   }

   public static C843879 decode(FriendlyByteBuf packet) {
      C843879 message = new C843879();
      message.entityId = packet.readInt();
      message.remove = packet.readBoolean();
      return message;
   }

   public static void encode(C843879 message, FriendlyByteBuf packet) {
      packet.writeInt(message.entityId);
      packet.writeBoolean(message.remove);
   }
}


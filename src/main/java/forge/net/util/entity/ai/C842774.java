package net.madness.entity.ai;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.madness.event.C843086;
import net.madness.event.event_entity.C842347;
import net.madness.event.event_entity.C844597;
import net.madness.event.event_entity.C845204;
import net.madness.event.event_entity.C845445;
import net.madness.event.event_entity.C845468;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.common.ForgeHooks;

public class C842774 {
   private static final Map SUPPLIERS;

   public static AttributeSupplier getSupplier(EntityType p_22298_) {
      AttributeSupplier supplier = (AttributeSupplier)ForgeHooks.getAttributesView().get(p_22298_);
      return supplier != null ? supplier : (AttributeSupplier)SUPPLIERS.get(p_22298_);
   }

   public static boolean hasSupplier(EntityType p_22302_) {
      return SUPPLIERS.containsKey(p_22302_) || ForgeHooks.getAttributesView().containsKey(p_22302_);
   }

   public static void validate() {
      Stream var10000 = BuiltInRegistries.ENTITY_TYPE.stream().filter((p_22306_) -> p_22306_.getCategory() != MobCategory.MISC).filter((p_22304_) -> !hasSupplier(p_22304_));
      DefaultedRegistry var10001 = BuiltInRegistries.ENTITY_TYPE;
      Objects.requireNonNull(var10001);
      var10000.map(var10001::m_7981_).forEach((p_22300_) -> {
      });
   }

   static {
      SUPPLIERS = ImmutableMap.builder().put((EntityType)C843086.ENTITY303.get(), C845468.createAttributes().build()).put((EntityType)C843086.Sphere.get(), C845204.createAttributes().build()).put((EntityType)C843086.HANGER.get(), C844597.createAttributes().build()).put((EntityType)C843086.GORILLA.get(), C842347.createAttributes().build()).build();
   }
}


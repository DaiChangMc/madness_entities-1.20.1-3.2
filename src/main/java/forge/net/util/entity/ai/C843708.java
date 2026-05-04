package net.madness.entity.ai;

import javax.annotation.Nullable;
import net.madness.event.event_entity.C848650;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C843708 {
   private static final Logger LOGGER = LogManager.getLogger();

   public static void sendPathFindingPacket(Level p_218803_0_, C848650 p_218803_1_, @Nullable Path p_218803_2_, float p_218803_3_) {
   }

   public static void sendGoalSelector(Level p_218800_0_, C848650 p_218800_1_, GoalSelector p_218800_2_) {
      if (p_218800_0_ instanceof ServerLevel) {
      }

   }
}


package net.madness.entity.ai;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.madness.event.event_entity.C848650;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Target;

public abstract class C842611 {
   protected PathNavigationRegion level;
   protected C848650 mob;
   protected final Int2ObjectMap nodes = new Int2ObjectOpenHashMap();
   protected int entityWidth;
   protected int entityHeight;
   protected int entityDepth;
   protected boolean canPassDoors;
   protected boolean canOpenDoors;
   protected boolean canFloat;
   protected boolean canWalkOverFences;

   public void prepare(PathNavigationRegion p_77347_, C848650 p_77348_) {
      this.level = p_77347_;
      this.mob = p_77348_;
      this.nodes.clear();
      this.entityWidth = Mth.floor(p_77348_.getBbWidth() + 1.0F);
      this.entityHeight = Mth.floor(p_77348_.getBbHeight() + 1.0F);
      this.entityDepth = Mth.floor(p_77348_.getBbWidth() + 1.0F);
   }

   public void done() {
      this.level = null;
      this.mob = null;
   }

   protected Node getNode(BlockPos p_77350_) {
      return this.getNode(p_77350_.getX(), p_77350_.getY(), p_77350_.getZ());
   }

   protected Node getNode(int p_77325_, int p_77326_, int p_77327_) {
      return (Node)this.nodes.computeIfAbsent(Node.createHash(p_77325_, p_77326_, p_77327_), (p_77332_) -> new Node(p_77325_, p_77326_, p_77327_));
   }

   public abstract Node getStart();

   public abstract Target getGoal(double var1, double var3, double var5);

   protected Target getTargetFromNode(Node p_230616_) {
      return new Target(p_230616_);
   }

   public abstract int getNeighbors(Node[] var1, Node var2);

   public abstract BlockPathTypes getBlockPathType(BlockGetter var1, int var2, int var3, int var4, C848650 var5);

   public abstract BlockPathTypes getBlockPathType(BlockGetter var1, int var2, int var3, int var4);

   public void setCanPassDoors(boolean p_77352_) {
      this.canPassDoors = p_77352_;
   }

   public void setCanOpenDoors(boolean p_77356_) {
      this.canOpenDoors = p_77356_;
   }

   public void setCanFloat(boolean p_77359_) {
      this.canFloat = p_77359_;
   }

   public void setCanWalkOverFences(boolean p_255862_) {
      this.canWalkOverFences = p_255862_;
   }

   public boolean canPassDoors() {
      return this.canPassDoors;
   }

   public boolean canOpenDoors() {
      return this.canOpenDoors;
   }

   public boolean canFloat() {
      return this.canFloat;
   }

   public boolean canWalkOverFences() {
      return this.canWalkOverFences;
   }
}


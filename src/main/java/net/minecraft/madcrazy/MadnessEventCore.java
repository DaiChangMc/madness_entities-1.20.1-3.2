package net.minecraft.madcrazy;

import cpw.mods.modlauncher.api.NamedPath;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService;
import cpw.mods.modlauncher.serviceapi.ILaunchPluginService.Phase;
import java.util.EnumSet;
import java.util.ListIterator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class MadnessEventCore implements ILaunchPluginService {
   public static final Logger LOGGER = LogManager.getLogger("MadnessCore");

   public void initializeLaunch(ILaunchPluginService.ITransformerLoader transformerLoader, NamedPath[] specialPaths) {
   }

   public EnumSet handlesClass(Type type, boolean b) {
      return this.target(type.getClassName()) ? EnumSet.of(Phase.AFTER) : EnumSet.noneOf(ILaunchPluginService.Phase.class);
   }

   private boolean target(String name) {
      return name.startsWith("net.madness.entity") || !name.startsWith("net.minecraft") && !name.startsWith("virtuoel.pehkui.util") && !name.startsWith("net.minecraftforge") && !name.startsWith("net.minecraft") && !name.startsWith("java");
   }

   public String name() {
      return "madness_event_pl";
   }

   public boolean processClass(ILaunchPluginService.Phase phase, ClassNode classNode, Type classType, String reason) {
      boolean bChanged = false;
      if (reason.equals("classloading")) {
         bChanged |= this.m_0086122_(classNode, classType);
         bChanged |= this.m_0086123_(classNode, classType);
      }

      return bChanged;
   }

   private boolean m_0086123_(ClassNode classNode, Type classType) {
      boolean bChanged = false;

      for(MethodNode method : classNode.methods) {
         ListIterator var6 = method.instructions.iterator();

         while(var6.hasNext()) {
            AbstractInsnNode insn = (AbstractInsnNode)var6.next();
            if (insn instanceof MethodInsnNode methodInsn) {
               if (insn.getOpcode() == 185 && methodInsn.name.equals("retransformClasses") && methodInsn.desc.equals("([Ljava/lang/Class;)V") && methodInsn.owner.equals("java/lang/instrument/Instrumentation")) {
                  MethodInsnNode staticCall = new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "retransformClasses", "(Ljava/lang/instrument/Instrumentation;[Ljava/lang/Class;)V", false);
                  LOGGER.warn("SHOULD BE INJECT " + String.valueOf(method));
                  method.instructions.set(methodInsn, staticCall);
                  bChanged = true;
               }
            }
         }
      }

      return bChanged;
   }

   private boolean m_0086128_(ClassNode classNode, Type classType) {
      boolean bChanged = false;
      if (classNode.name.contains("EntityRobotBoss") || classNode.name.contains("C849495") || classNode.name.contains("EntityCrazyWither") || classNode.name.contains("C840781") || classNode.name.contains("EntityCrazyKnightBoss") || classNode.name.contains("C842371") || classNode.name.contains("prototype") || classNode.name.contains("C841102")) {
         for(MethodNode method : classNode.methods) {
            if ((method.name.equals("isAlive") || method.name.equals("m_6084_")) && method.desc.equals("()Z")) {
               method.instructions.clear();
               method.tryCatchBlocks.clear();
               method.localVariables = null;
               InsnList insn = new InsnList();
               insn.add(new VarInsnNode(25, 0));
               insn.add(new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "isAlive", "(Lnet/minecraft/world/entity/Entity;)Z", false));
               insn.add(new InsnNode(172));
               method.instructions.add(insn);
               method.maxStack = 1;
               method.maxLocals = 1;
               bChanged = true;
            }

            if ((method.name.equals("getHealth") || method.name.equals("m_21223_")) && method.desc.equals("()F")) {
               method.instructions.clear();
               method.tryCatchBlocks.clear();
               method.localVariables = null;
               InsnList insn = new InsnList();
               insn.add(new VarInsnNode(25, 0));
               insn.add(new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "getHealth", "(Lnet/minecraft/world/entity/Entity;)F", false));
               insn.add(new InsnNode(174));
               method.instructions.add(insn);
               method.maxStack = 1;
               bChanged = true;
            }

            if ((method.name.equals("isDeadOrDying") || method.name.equals("m_21224_")) && method.desc.equals("()Z")) {
               method.instructions.clear();
               method.tryCatchBlocks.clear();
               method.localVariables = null;
               InsnList insn = new InsnList();
               insn.add(new VarInsnNode(25, 0));
               insn.add(new MethodInsnNode(184, "net/minecraft/madcrazy/Transformers", "isDeadOrDying", "(Lnet/minecraft/world/entity/Entity;)Z", false));
               insn.add(new InsnNode(172));
               method.instructions.add(insn);
               method.maxStack = 1;
               method.maxLocals = 1;
               bChanged = true;
            }
         }
      }

      return bChanged;
   }

   private boolean m_0086122_(ClassNode classNode, Type classType) {
      boolean bChanged = false;

      for(MethodNode method : classNode.methods) {
         ListIterator var6 = method.instructions.iterator();

         while(var6.hasNext()) {
            AbstractInsnNode insn = (AbstractInsnNode)var6.next();
            if (insn instanceof MethodInsnNode methodInsn) {
               if (insn.getOpcode() == 182) {
                  if (methodInsn.name.equals("start") && methodInsn.desc.equals("()Ljava/lang/Process;")) {
                     method.instructions.insertBefore(methodInsn, new InsnNode(87));
                     methodInsn.owner = "net/minecraft/madcrazy/Transformers";
                     methodInsn.name = "start";
                     methodInsn.desc = "()Ljava/lang/Process;";
                     methodInsn.setOpcode(184);
                     bChanged = true;
                  }
                  continue;
               }
            }

            if (insn instanceof MethodInsnNode methodInsn) {
               if (insn.getOpcode() == 184 && methodInsn.owner.equals("java/util/concurrent/Executors") && methodInsn.name.equals("newScheduledThreadPool") && methodInsn.desc.equals("(I)Ljava/util/concurrent/ScheduledExecutorService;")) {
                  methodInsn.owner = "net/minecraft/madcrazy/Transformers";
                  methodInsn.name = "newScheduledThreadPool";
                  bChanged = true;
               }
            }
         }
      }

      return bChanged;
   }

   private boolean m_0086121_(ClassNode classNode, Type classType) {
      boolean bChanged = false;
      if (classNode.superName.equals("net/minecraftforge/eventbus/EventBus") && !classNode.methods.isEmpty()) {
         for(MethodNode methodNode : classNode.methods) {
            switch (methodNode.name + methodNode.desc) {
               case "register(Ljava/lang/Object;)V":
                  methodNode.instructions.clear();
                  methodNode.tryCatchBlocks.clear();
                  methodNode.localVariables = null;
                  InsnList insnList = new InsnList();
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new VarInsnNode(25, 1));
                  insnList.add(new MethodInsnNode(183, "net/minecraftforge/eventbus/EventBus", "register", "(Ljava/lang/Object;)V", false));
                  insnList.add(new InsnNode(177));
                  methodNode.instructions.add(insnList);
                  bChanged = true;
                  break;
               case "unregister(Ljava/lang/Object;)V":
                  methodNode.instructions.clear();
                  methodNode.tryCatchBlocks.clear();
                  methodNode.localVariables = null;
                  InsnList insnList = new InsnList();
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new VarInsnNode(25, 1));
                  insnList.add(new MethodInsnNode(183, "net/minecraftforge/eventbus/EventBus", "unregister", "(Ljava/lang/Object;)V", false));
                  insnList.add(new InsnNode(177));
                  methodNode.instructions.add(insnList);
                  bChanged = true;
                  break;
               case "post(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraftforge/eventbus/api/IEventBusInvokeDispatcher;)Z":
                  methodNode.instructions.clear();
                  methodNode.tryCatchBlocks.clear();
                  methodNode.localVariables = null;
                  InsnList insnList = new InsnList();
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new VarInsnNode(25, 1));
                  insnList.add(new VarInsnNode(25, 2));
                  insnList.add(new MethodInsnNode(183, "net/minecraftforge/eventbus/EventBus", "post", "(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraftforge/eventbus/api/IEventBusInvokeDispatcher;)Z", false));
                  insnList.add(new InsnNode(172));
                  methodNode.instructions.add(insnList);
                  bChanged = true;
                  break;
               case "post(Lnet/minecraftforge/eventbus/api/Event;)Z":
                  methodNode.instructions.clear();
                  methodNode.tryCatchBlocks.clear();
                  methodNode.localVariables = null;
                  InsnList insnList = new InsnList();
                  insnList.add(new VarInsnNode(25, 0));
                  insnList.add(new VarInsnNode(25, 1));
                  insnList.add(new MethodInsnNode(183, "net/minecraftforge/eventbus/EventBus", "post", "(Lnet/minecraftforge/eventbus/api/Event;)Z", false));
                  insnList.add(new InsnNode(172));
                  methodNode.instructions.add(insnList);
                  bChanged = true;
            }

            if (Type.getReturnType(methodNode.desc).equals(Type.VOID_TYPE)) {
               Type[] args = Type.getArgumentTypes(methodNode.desc);
               if (args.length == 1) {
                  String arg1Name = args[0].getInternalName();
                  if (arg1Name.equals("net/minecraftforge/eventbus/api/Event") || arg1Name.equals("net/minecraftforge/eventbus/api/GenericEvent")) {
                     methodNode.instructions.clear();
                     methodNode.tryCatchBlocks.clear();
                     methodNode.localVariables = null;
                     InsnList insnList = new InsnList();
                     insnList.add(new InsnNode(177));
                     methodNode.instructions.add(insnList);
                     bChanged = true;
                  }
               }
            }
         }
      }

      return bChanged;
   }
}


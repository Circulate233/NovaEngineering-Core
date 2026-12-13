package github.kasuminova.novaeng.common.performance;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Guards the actual pixel consumer, leaving atlas dispatch and visibility gates to their owners.
 */
public final class SpriteAnimationReadTransform {
    private static final String SPRITE = "net/minecraft/client/renderer/texture/TextureAtlasSprite";
    private static final String READS = "github/kasuminova/novaeng/client/memory/SpriteFrameReads";

    private SpriteAnimationReadTransform() {
    }

    public static boolean apply(final ClassNode type) {
        if (!type.name.equals(SPRITE)) return false;
        for (int i = 0; i < type.methods.size(); i++) {
            final MethodNode method = type.methods.get(i);
            if ((!method.name.equals("updateAnimation") && !method.name.equals("func_94219_l"))
                || !method.desc.equals("()V") || (method.access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0)
                continue;
            for (final var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.equals(READS) && call.name.equals("animationReadLock"))
                    return true;
            }
            guard(method);
            return true;
        }
        return false;
    }

    private static void guard(final MethodNode method) {
        final int monitor = method.maxLocals++;
        final int failure = method.maxLocals++;
        final LabelNode body = new LabelNode();
        final InsnList head = new InsnList();
        head.add(new VarInsnNode(Opcodes.ALOAD, 0));
        head.add(new MethodInsnNode(Opcodes.INVOKESTATIC, READS, "animationReadLock", "(L" + SPRITE + ";)Ljava/lang/Object;", false));
        head.add(new VarInsnNode(Opcodes.ASTORE, monitor));
        head.add(new VarInsnNode(Opcodes.ALOAD, monitor));
        head.add(new JumpInsnNode(Opcodes.IFNULL, body));
        head.add(new VarInsnNode(Opcodes.ALOAD, monitor));
        head.add(new InsnNode(Opcodes.MONITORENTER));
        head.add(body);
        method.instructions.insert(head);

        // Share an exit outside the protected body, including returns added by cancellable injectors.
        final LabelNode exit = new LabelNode();
        for (var instruction = method.instructions.getFirst(); instruction != null; ) {
            final var next = instruction.getNext();
            if (instruction.getOpcode() == Opcodes.RETURN) {
                method.instructions.set(instruction, new JumpInsnNode(Opcodes.GOTO, exit));
            }
            instruction = next;
        }
        final LabelNode handler = new LabelNode();
        method.instructions.add(exit);
        method.instructions.add(release(monitor));
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        method.instructions.add(handler);
        method.instructions.add(new VarInsnNode(Opcodes.ASTORE, failure));
        method.instructions.add(release(monitor));
        method.instructions.add(new VarInsnNode(Opcodes.ALOAD, failure));
        method.instructions.add(new InsnNode(Opcodes.ATHROW));
        method.tryCatchBlocks.add(new TryCatchBlockNode(body, exit, handler, null));
        method.maxStack = Math.max(method.maxStack, 2);
    }

    private static InsnList release(final int monitor) {
        final LabelNode done = new LabelNode();
        final InsnList instructions = new InsnList();
        instructions.add(new VarInsnNode(Opcodes.ALOAD, monitor));
        instructions.add(new JumpInsnNode(Opcodes.IFNULL, done));
        instructions.add(new VarInsnNode(Opcodes.ALOAD, monitor));
        instructions.add(new InsnNode(Opcodes.MONITOREXIT));
        instructions.add(done);
        return instructions;
    }
}

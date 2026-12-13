package github.kasuminova.novaeng.client.memory;

import github.kasuminova.novaeng.common.performance.SpriteAnimationReadTransform;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnimationReadMonitorTest {
    private static final String SPRITE = "net/minecraft/client/renderer/texture/TextureAtlasSprite";
    private static final String FIXTURE = "github/kasuminova/novaeng/client/memory/AnimationReadProbe";
    private static final String CALLBACK = AnimationReadMonitorTest.class.getName().replace('.', '/');
    private static final ThreadLocal<Probe> ACTIVE = new ThreadLocal<>();

    private static OwnedAnimationFrames owned() {
        final OwnedAnimationFrames frames = new OwnedAnimationFrames();
        frames.add(new int[][]{{0x12345678}});
        frames.pack();
        return frames;
    }

    private static void exercise(final List<int[][]> frames, final boolean early, final RuntimeException failure,
                                 final String method) throws Exception {
        final TextureAtlasSprite sprite = (TextureAtlasSprite) fixture(method).getConstructor().newInstance();
        sprite.framesTextureData = frames;
        final Object lock = SpriteFrameReads.animationReadLock(sprite);
        final Probe probe = new Probe(early, failure, lock);
        ACTIVE.set(probe);
        try {
            if (failure == null) {
                sprite.getClass().getMethod(method).invoke(sprite);
                assertEquals(early ? 0 : 1, probe.reads);
            } else {
                final InvocationTargetException thrown = assertThrows(InvocationTargetException.class,
                    () -> sprite.getClass().getMethod(method).invoke(sprite));
                assertSame(failure, thrown.getCause());
            }
            if (lock != null) assertFalse(Thread.holdsLock(lock));
        } finally {
            ACTIVE.remove();
        }
    }

    public static boolean returnEarly() {
        final Probe probe = ACTIVE.get();
        if (probe.lock != null) assertTrue(Thread.holdsLock(probe.lock));
        return probe.early;
    }

    public static void readPixels(final TextureAtlasSprite sprite) {
        final Probe probe = ACTIVE.get();
        if (probe.lock != null) assertTrue(Thread.holdsLock(probe.lock));
        probe.reads++;
        if (probe.failure != null) throw probe.failure;
        final List<int[][]> frames = sprite.framesTextureData;
        if (!frames.isEmpty()) {
            assertEquals(0x12345678, (frames instanceof OwnedAnimationFrames owned ? owned.internalView() : frames).get(0)[0][0]);
        }
    }

    private static Class<?> fixture(final String methodName) {
        final ClassNode type = new ClassNode();
        type.version = Opcodes.V17;
        type.access = Opcodes.ACC_PUBLIC;
        type.name = SPRITE;
        final MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, methodName, "()V", null, null);
        method.maxLocals = 1;
        method.maxStack = 1;
        final LabelNode read = new LabelNode();
        method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, CALLBACK, "returnEarly", "()Z", false));
        method.instructions.add(new JumpInsnNode(Opcodes.IFEQ, read));
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        method.instructions.add(read);
        method.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        method.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, CALLBACK, "readPixels", "(L" + SPRITE + ";)V", false));
        method.instructions.add(new InsnNode(Opcodes.RETURN));
        type.methods.add(method);
        assertTrue(SpriteAnimationReadTransform.apply(type));
        final int locals = method.maxLocals;
        assertTrue(SpriteAnimationReadTransform.apply(type));
        assertEquals(locals, method.maxLocals);
        type.name = FIXTURE;
        type.superName = SPRITE;
        final MethodNode constructor = new MethodNode(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        constructor.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
        constructor.instructions.add(new LdcInsnNode("novaeng:read_monitor_test"));
        constructor.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, SPRITE, "<init>", "(Ljava/lang/String;)V", false));
        constructor.instructions.add(new InsnNode(Opcodes.RETURN));
        type.methods.add(constructor);
        final ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
        type.accept(writer);
        final byte[] bytes = writer.toByteArray();
        return new ClassLoader(AnimationReadMonitorTest.class.getClassLoader()) {
            Class<?> define() {
                return defineClass(FIXTURE.replace('/', '.'), bytes, 0, bytes.length);
            }
        }.define();
    }

    @Test
    void ownedPixelsAreReadWhileLockedAndBothReturnsReleaseTheMonitor() throws Exception {
        final OwnedAnimationFrames frames = owned();
        exercise(frames, false, null, "updateAnimation");
        exercise(frames, true, null, "updateAnimation");
    }

    @Test
    void emptyAndOrdinaryListsRetainTheirNormalConsumerPath() throws Exception {
        exercise(new OwnedAnimationFrames(), false, null, "updateAnimation");
        exercise(new ObjectArrayList<>(), false, null, "updateAnimation");
    }

    @Test
    void aConsumerExceptionReleasesTheMonitorAndRetainsItsIdentity() throws Exception {
        final IllegalStateException failure = new IllegalStateException("pixel consumer failure");
        exercise(owned(), false, failure, "updateAnimation");
    }

    @Test
    void srgMethodsAreGuardedAndApplyingThePatchTwiceDoesNotNestMonitors() throws Exception {
        exercise(owned(), false, null, "func_94219_l");
    }

    private static final class Probe {
        private final boolean early;
        private final RuntimeException failure;
        private final Object lock;
        private int reads;

        private Probe(final boolean early, final RuntimeException failure, final Object lock) {
            this.early = early;
            this.failure = failure;
            this.lock = lock;
        }
    }
}

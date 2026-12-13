package github.kasuminova.novaeng.client.performance;

import github.kasuminova.novaeng.common.performance.RuntimeEventAllocationTransform;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmallClientAllocationTargetsTest {
    private static ClassNode read(final String type) throws Exception {
        try (final var input = SmallClientAllocationTargetsTest.class.getResourceAsStream("/" + type + ".class")) {
            assertNotNull(input, "The supported production dependency must be present: " + type);
            final ClassNode node = new ClassNode();
            new ClassReader(input).accept(node, 0);
            return node;
        }
    }

    private static byte[] bytes(final ClassNode type) {
        final ClassWriter writer = new ClassWriter(0);
        type.accept(writer);
        return writer.toByteArray();
    }

    @Test
    void constructorPatchMatchesActualSetFieldAndIsIdempotent() throws Exception {
        final ClassNode event = read("xyz/phanta/tconevo/client/event/ItemStackBarEvent");
        assertTrue(RuntimeEventAllocationTransform.apply(event));
        assertFalse(RuntimeEventAllocationTransform.apply(event));
        int factories = 0;
        for (final MethodNode method : event.methods)
            for (final var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.owner.endsWith("/LazyLinkedSet")
                    && call.name.equals("create")) factories++;
            }
        assertEquals(1, factories);
        assertTrue(event.fields.stream().anyMatch(field -> field.name.equals("bars")
            && field.desc.equals("Ljava/util/Set;")));

        // Load the actual patched constructor in a tiny probe: the Event super call and ItemStack
        // parameter are substituted only to avoid starting Forge/Minecraft during this verifier test.
        final MethodNode constructor = event.methods.stream().filter(method -> method.name.equals("<init>"))
                                                    .findFirst().orElseThrow();
        final String probeName = "github/kasuminova/novaeng/client/performance/PatchedBarEventProbe";
        final ClassNode probe = new ClassNode();
        probe.version = event.version;
        probe.access = Opcodes.ACC_PUBLIC;
        probe.name = probeName;
        probe.superName = "java/lang/Object";
        probe.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "bars", "Ljava/util/Set;", null, null));
        probe.fields.add(new FieldNode(Opcodes.ACC_PUBLIC, "stack", "Ljava/lang/Object;", null, null));
        constructor.desc = "(Ljava/lang/Object;)V";
        for (final var instruction : constructor.instructions) {
            if (instruction instanceof MethodInsnNode call && call.name.equals("<init>")
                && call.owner.equals(event.superName)) call.owner = "java/lang/Object";
            if (instruction instanceof FieldInsnNode field && field.owner.equals(event.name)) {
                field.owner = probeName;
                if (field.name.equals("stack")) field.desc = "Ljava/lang/Object;";
            }
        }
        probe.methods.add(constructor);
        final byte[] code = bytes(probe);
        final Class<?> loaded = new ClassLoader(getClass().getClassLoader()) {
            Class<?> define() {
                return defineClass(null, code, 0, code.length);
            }
        }.define();
        final Object stack = new Object();
        final Object instance = loaded.getConstructor(Object.class).newInstance(stack);
        assertInstanceOf(LazyLinkedSet.class, loaded.getField("bars").get(instance));
        assertSame(stack, loaded.getField("stack").get(instance));
    }

    @Test
    void incompatibleConstructorLeavesTheWholeClassUnchanged() throws Exception {
        final ClassNode event = read("xyz/phanta/tconevo/client/event/ItemStackBarEvent");
        event.fields.stream().filter(field -> field.name.equals("bars")).findFirst().orElseThrow()
            .desc = "Ljava/util/LinkedHashSet;";
        final byte[] before = bytes(event);
        assertFalse(RuntimeEventAllocationTransform.apply(event));
        assertArrayEquals(before, bytes(event));
    }
}

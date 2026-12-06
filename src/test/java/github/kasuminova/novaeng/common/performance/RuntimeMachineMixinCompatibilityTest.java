package github.kasuminova.novaeng.common.performance;

import github.kasuminova.novaeng.testutil.IsolatedMixinTransformer;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicInterpreter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Real Mixin target validation: no target class initialization, game launch, or live JVM attachment. */
class RuntimeMachineMixinCompatibilityTest {
    private static final String MIXINS = "github.kasuminova.novaeng.mixin";
    private static final String PERF = "github/kasuminova/novaeng/common/performance/";
    private static final List<Target> TARGETS = List.of(
        new Target("nc/tile/processor/IProcessor", "nuclearcraft.MixinProcessorAutoPushDirections",
            "nuclearcraft-overhauled-336895-6605808.jar", "autoPush"),
        new Target("com/brandon3055/draconicevolution/blocks/tileentity/TileFusionCraftingCore",
            "draconicevolution.MixinFusionInjectorScan", "draconic-evolution-223565-3431261.jar", "updateInjectors"));

    private static MethodNode method(final ClassNode node, final String name) {
        for (var method : node.methods) {
            if (method.name.equals(name)) return method;
        }
        throw new NoSuchElementException(name);
    }

    private static void verify(final Target target, final Map<String, byte[]> fixture) throws Exception {
        final byte[] original;
        if (fixture.containsKey(target.name)) original = fixture.get(target.name);
        else try (final var input = RuntimeMachineMixinCompatibilityTest.class.getClassLoader()
                                                                         .getResourceAsStream(target.name + ".class")) {
            assertNotNull(input, target.name);
            original = input.readAllBytes();
        }
        final ClassNode before = read(original);
        final Map<String, byte[]> overrides = new Object2ObjectOpenHashMap<>(fixture);
        if (target.method.equals("updateInjectors")) {
            // The real plugin runs this guarded patch in preApply for this marker. Perform the same
            // operation before isolated Mixin application without loading the production plugin.
            assertTrue(FusionInjectorScanTransform.apply(before), target.jar);
            final ClassWriter writer = new ClassWriter(0);
            before.accept(writer);
            overrides.put(target.name, writer.toByteArray());
        }
        final byte[] transformed = IsolatedMixinTransformer.transformInPackage(MIXINS,
            new String[]{target.name}, overrides, target.mixin)[0];
        assertFalse(Arrays.equals(original, transformed), target.mixin);
        final ClassNode after = read(transformed);
        final MethodNode changed = method(after, target.method);
        new Analyzer<>(new BasicInterpreter()).analyze(after.name, changed);
        switch (target.method) {
            case "autoPush" -> {
                assertTrue((after.access & Opcodes.ACC_INTERFACE) != 0);
                assertTrue((changed.access & Opcodes.ACC_PUBLIC) != 0);
                assertEquals(0, changed.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_STATIC));
                assertEquals(1, calls(changed, PERF + "ProcessorDirections", "snapshot"));
                assertEquals(1, calls(changed, target.name, "getAdjacentHandlers"));
                assertEquals(1, calls(changed, target.name, "autoPushInternal"));
                assertEquals("()Z", changed.desc);
            }
            case "updateInjectors" -> {
                assertEquals(1, calls(changed, PERF + "FusionInjectorPositions", "scan"));
                assertEquals(1, calls(changed, PERF + "FusionInjectorPositions", "view"));
                assertEquals(0, calls(changed, "com/google/common/collect/Lists", "newArrayList"));
            }
            default -> throw new AssertionError(target);
        }
    }

    @TestFactory
    List<DynamicTest> configuredDependenciesAcceptEveryMachineMixin() {
        var tests = new ArrayList<DynamicTest>();
        for (var target : TARGETS) {
            tests.add(DynamicTest.dynamicTest("classpath " + target.mixin, () -> verify(target, Map.of())));
        }
        return tests;
    }

    private static int calls(final MethodNode method, final String owner, final String name) {
        int count = 0;
        for (final var instruction : method.instructions) if (instruction instanceof MethodInsnNode call
            && call.owner.equals(owner) && call.name.equals(name)) count++;
        return count;
    }

    private static ClassNode read(final byte[] bytes) {
        final ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    @TestFactory
    List<DynamicTest> installedProductionTargetsAcceptEveryMachineMixin() throws Exception {
        // Optional external fixture: CI still checks configured dependencies above. The local baseline
        // client is the default fixture; another installation can be supplied without editing tests.
        final Path mods = Path.of(System.getProperty("novaeng.test.runtimeMods",
            "F:/nova/NovaEngineering-World-V2/run/client/mods"));
        if (!Files.isDirectory(mods)) return List.of();
        final Map<String, Map<String, byte[]>> jars = new Object2ObjectOpenHashMap<>();
        for (final Target target : TARGETS) if (!jars.containsKey(target.jar)) {
            final Path file = mods.resolve(target.jar);
            assertTrue(Files.isRegularFile(file), "Missing production fixture " + file);
            // Include inherited members and sibling classes from the same real JAR. Mixing a raw
            // target with dependency-version superclass metadata would miss compatibility failures.
            final Map<String, byte[]> classes = new Object2ObjectOpenHashMap<>();
            try (final ZipFile zip = new ZipFile(file.toFile())) {
                final var entries = zip.entries();
                while (entries.hasMoreElements()) {
                    final var entry = entries.nextElement();
                    if (!entry.getName().endsWith(".class") || entry.getName().startsWith("META-INF/")) continue;
                    try (final var input = zip.getInputStream(entry)) {
                        classes.put(entry.getName().substring(0, entry.getName().length() - 6), input.readAllBytes());
                    }
                }
            }
            jars.put(target.jar, Collections.unmodifiableMap(classes));
        }
        var tests = new ArrayList<DynamicTest>();
        for (var target : TARGETS) {
            tests.add(DynamicTest.dynamicTest("production " + target.mixin, () -> verify(target, jars.get(target.jar))));
        }
        return tests;
    }

    private record Target(String name, String mixin, String jar, String method) {
    }
}

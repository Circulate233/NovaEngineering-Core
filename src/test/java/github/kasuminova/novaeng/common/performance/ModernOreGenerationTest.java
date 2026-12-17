package github.kasuminova.novaeng.common.performance;

import github.kasuminova.novaeng.testutil.IsolatedMixinTransformer;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import xy177.farmersfuturedelight.common.worldgen.WorldGenModernOres;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModernOreGenerationTest {
    @Test
    void replacementLinksAndBothFfdVeinMethodsUseTheSharedGenerator() throws Exception {
        // Resolve the private replacement handle without bootstrapping a Minecraft world.
        Class.forName(ModernOreGeneration.class.getName());
        var transformed = IsolatedMixinTransformer.transformInPackage("github.kasuminova.novaeng.mixin.ffd",
            new String[]{WorldGenModernOres.class.getName()}, "MixinModernOres");
        var node = new ClassNode();
        new ClassReader(transformed[0]).accept(node, 0);
        var callers = new ArrayList<String>();
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.equals("generate")
                    && call.owner.equals(Type.getInternalName(ModernOreGeneration.class))) {
                    callers.add(method.name);
                }
            }
        }
        assertEquals(List.of("generateCompatVein", "generateVein"), callers.stream().sorted().toList());
    }
}

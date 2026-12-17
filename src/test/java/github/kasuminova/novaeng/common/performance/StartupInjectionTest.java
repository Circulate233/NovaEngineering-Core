package github.kasuminova.novaeng.common.performance;

import github.kasuminova.novaeng.testutil.IsolatedMixinTransformer;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StartupInjectionTest {
    private static void assertHook(final byte[] bytes, final String target, final String handler) {
        final ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        int calls = 0;
        for (final var method : node.methods) {
            for (final var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.name.endsWith(handler)) {
                    assertEquals(target, method.name);
                    calls++;
                }
            }
        }
        assertEquals(1, calls, handler);
    }

    @Test
    void optionalHooksArePresentInTheSupportedBinariesAndLimitedToTheirCallSites() throws Exception {
        final byte[][] transformed = IsolatedMixinTransformer.transformInPackage("github.kasuminova.novaeng.mixin",
            new String[]{"net.minecraft.client.renderer.texture.Stitcher", "slimeknights.tconstruct.library.TinkerRegistry",
                "com.gripe.megacells.misc.CompressionService"},
            "minecraft.MixinStitcher", "tconstruct.MixinTinkerMeltingRegistry", "megacells.MixinCompressionService");
        assertHook(transformed[0], "doStitch", "nova$place");
        assertHook(transformed[1], "getMelting", "nova$matchSingle");
        assertHook(transformed[2], "firstIngredient", "nova$first");
        assertHook(transformed[2], "ingredientCount", "nova$count");
    }
}

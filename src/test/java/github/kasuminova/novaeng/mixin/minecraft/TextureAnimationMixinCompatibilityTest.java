package github.kasuminova.novaeng.mixin.minecraft;

import github.kasuminova.novaeng.NovaEngCoreMixinConfigPlugin;
import github.kasuminova.novaeng.testutil.IsolatedMixinTransformer;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicInterpreter;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextureAnimationMixinCompatibilityTest {
    private static final String ATLAS = "net/minecraft/client/renderer/texture/TextureMap";
    private static final String SPRITE = "net/minecraft/client/renderer/texture/TextureAtlasSprite";
    private static final String NOVA = "github.kasuminova.novaeng.mixin";
    private static final String ACTINIUM = "com.dhj.actinium.mixin.vintage";

    @Test
    void vanillaAtlasRetainsTheAnimationReadLock() throws Exception {
        verify(false, NOVA);
    }

    @Test
    void actiniumAfterNovaCoreRetainsBothAnimationHooks() throws Exception {
        verify(true, NOVA, ACTINIUM);
    }

    @Test
    void actiniumBeforeNovaCoreRetainsBothAnimationHooks() throws Exception {
        verify(true, ACTINIUM, NOVA);
    }

    private static void verify(final boolean actinium, final String... mixins) throws Exception {
        final Map<String, List<String>> packages = new Object2ObjectLinkedOpenHashMap<>();
        for (final String mixinPackage : mixins) {
            packages.put(mixinPackage, ObjectArrayList.wrap(mixinPackage.equals(NOVA)
                ? new String[]{"minecraft.MixinTextureMapStaticFrames", "minecraft.MixinAnimationFrameStorage"}
                : new String[]{"features.textures.MixinTextureAtlas", "features.textures.MixinTextureAtlasSprite"}));
        }
        final byte[][] transformed = IsolatedMixinTransformer.transformInPackages(packages, new String[]{ATLAS, SPRITE}, Object2ObjectMaps.emptyMap());
        boolean locked = false;
        boolean dispatched = false;
        for (final byte[] bytes : transformed) {
            final ClassNode node = new ClassNode();
            new ClassReader(bytes).accept(node, 0);
            if (node.name.equals(SPRITE)) {
                new NovaEngCoreMixinConfigPlugin().postApply(SPRITE.replace('/', '.'), node,
                    NOVA + ".minecraft.MixinAnimationFrameStorage", null);
            }
            for (final var method : node.methods) {
                if ((method.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE)) != 0) continue;
                new Analyzer<>(new BasicInterpreter()).analyze(node.name, method);
                final boolean animation = method.name.equals("updateAnimation") || method.name.equals("updateAnimations");
                for (final var instruction : method.instructions) {
                    if (instruction.getOpcode() == Opcodes.MONITORENTER && node.name.equals(SPRITE) && method.name.equals("updateAnimation")) {
                        locked = true;
                    }
                    if (instruction instanceof MethodInsnNode call) {
                        if (animation) {
                            assertFalse(call.owner.contains("wrapoperation/Operation"), "Animation must not allocate operation wrappers");
                            assertFalse(call.name.contains("nova$consumePrivateAnimationFrames"), "Atlas dispatch must belong to Actinium or vanilla");
                        }
                        if (call.owner.equals(ATLAS) && call.name.contains("actinium$tickAnimation")) dispatched = true;
                    }
                }
            }
        }
        assertTrue(locked, "The pixel-consuming sprite method must hold the decode-window lock");
        if (actinium) assertTrue(dispatched, "Actinium must retain its animation dispatcher");
    }
}

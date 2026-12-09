package github.kasuminova.novaeng.mixin.minecraft;

import github.kasuminova.novaeng.client.memory.StaticSpriteFrames;
import net.minecraft.client.renderer.block.model.ModelManager;
import net.minecraft.client.resources.IResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Allows the sprite frame release to run after item model baking.
 *
 * <p>Forge's {@code ItemLayerModel.getQuadsForSprite} needs the sprite frame pixels while models
 * are baked. {@code TextureMap.loadTextureAtlas} only queues the affected sprites; this hook runs
 * after {@code ModelManager} baked every model, so static frames can be released without losing the
 * side quads of generated item models.</p>
 */
@Mixin(ModelManager.class)
public abstract class MixinModelManager {

    @Inject(method = "onResourceManagerReload", at = @At("RETURN"), require = 1)
    private void nova$releaseSpriteFramesAfterBake(final IResourceManager resourceManager,
                                                   final CallbackInfo callbackInfo) {
        StaticSpriteFrames.releaseAfterBake();
    }
}

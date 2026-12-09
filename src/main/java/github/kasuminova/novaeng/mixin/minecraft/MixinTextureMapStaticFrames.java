package github.kasuminova.novaeng.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import github.kasuminova.novaeng.client.memory.OwnedAnimationFrames;
import github.kasuminova.novaeng.client.memory.StaticSpriteFrames;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * Static sprites no longer need their CPU-side frame arrays after the atlas has uploaded them, but
 * Forge's item model baking reads them to build the side quads of generated items. The frames are
 * therefore only queued here and released by {@link MixinModelManager} after the model bake.
 * Animated sprites keep their frames for animation updates.
 */
@Mixin(TextureMap.class)
public abstract class MixinTextureMapStaticFrames {

    @Shadow
    @Final
    public Map<String, TextureAtlasSprite> mapRegisteredSprites;

    /** Cleanroom performs the initial upload synchronously in this Forge-named method. */
    @WrapOperation(method = "finishLoading", remap = false, require = 1, at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;getFrameTextureData(I)[[I"))
    private int[][] nova$borrowFinishedUpload(final TextureAtlasSprite sprite, final int frame,
                                             final Operation<int[][]> original) {
        return nova$initialUploadPixels(sprite, frame, original);
    }

    @Unique
    private static int[][] nova$initialUploadPixels(final TextureAtlasSprite sprite, final int frame,
                                                   final Operation<int[][]> original) {
        if (sprite.getClass() == TextureAtlasSprite.class && sprite.framesTextureData instanceof OwnedAnimationFrames owned) {
            return owned.internalView().get(frame);
        }
        return original.call(sprite, frame);
    }

    @Inject(method = "loadTextureAtlas", at = @At("RETURN"), require = 1)
    private void nova$queueStaticSpriteFrames(final IResourceManager resourceManager, final CallbackInfo callbackInfo) {
        StaticSpriteFrames.enqueue(this.mapRegisteredSprites.values());
    }

}

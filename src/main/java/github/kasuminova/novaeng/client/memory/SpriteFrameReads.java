package github.kasuminova.novaeng.client.memory;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public final class SpriteFrameReads {
    private SpriteFrameReads() {
    }

    /**
     * Read outside the sprite's redirected pixel-access sites to obtain the actual owning list.
     */
    public static Object animationReadLock(final TextureAtlasSprite sprite) {
        return sprite.framesTextureData instanceof OwnedAnimationFrames owned && !owned.isEmpty() ? owned.readLock() : null;
    }

    /**
     * For synchronous callers that immediately copy the returned pixels before calling back into the game.
     */
    public static int[][] forImmediateCopy(final TextureAtlasSprite sprite, final int frame, final Operation<int[][]> original) {
        if (sprite.getClass() == TextureAtlasSprite.class && sprite.framesTextureData instanceof OwnedAnimationFrames owned) {
            return owned.forImmediateCopy(frame);
        }
        return original.call(sprite, frame);
    }
}

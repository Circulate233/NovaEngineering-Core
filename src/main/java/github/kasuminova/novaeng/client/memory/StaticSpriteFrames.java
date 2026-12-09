package github.kasuminova.novaeng.client.memory;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Releases static sprite frames only after the model manager finished baking.
 *
 * <p>Forge's {@code ItemLayerModel.getQuadsForSprite} reads the sprite frame pixels during model
 * baking to emit the side quads of generated item models. Releasing the frames at the end of
 * {@code TextureMap.loadTextureAtlas} happens before that bake and strips every item of its sides
 * (held and dropped items then render as two separate caps). The atlas load only queues the
 * sprites here; {@code ModelManager.onResourceManagerReload} drains the queue once all models have
 * been baked.</p>
 */
public final class StaticSpriteFrames {
    private static final List<TextureAtlasSprite> PENDING = new ArrayList<>();

    private StaticSpriteFrames() {
    }

    /** Queues the sprites of one finished atlas load until the following model bake completes. */
    public static synchronized void enqueue(final Iterable<TextureAtlasSprite> sprites) {
        for (final TextureAtlasSprite sprite : sprites) {
            if (sprite != null) PENDING.add(sprite);
        }
    }

    public static void releaseAfterBake() {
        final List<TextureAtlasSprite> pending;
        synchronized (StaticSpriteFrames.class) {
            if (PENDING.isEmpty()) return;
            pending = new ArrayList<>(PENDING);
            PENDING.clear();
        }
        final Set<TextureAtlasSprite> released = Collections.newSetFromMap(new IdentityHashMap<>());
        PixelFrameCodec.Encoder encoder = null;
        for (final TextureAtlasSprite sprite : pending) {
            if (!released.add(sprite)) continue;
            if (!sprite.hasAnimationMetadata()) {
                sprite.clearFramesTextureData();
            } else if (sprite.framesTextureData instanceof OwnedAnimationFrames owned) {
                if (encoder == null) encoder = new PixelFrameCodec.Encoder();
                owned.pack(encoder);
            }
        }
    }
}

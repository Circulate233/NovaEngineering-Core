package github.kasuminova.novaeng.client.texture;

import net.minecraft.client.renderer.texture.Stitcher;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.util.List;

/**
 * One full stitch. A rejected root cannot gain free space by subdivision.
 */
public final class StitchSearch {
    private int expectedRoots;
    private int side;
    private int first;

    public boolean begin(final List<Stitcher.Slot> roots, final Stitcher.Holder holder) {
        if (roots.size() != expectedRoots || holder == null || holder.getClass() != Stitcher.Holder.class) {
            expectedRoots = -1;
            return false;
        }
        final TextureAtlasSprite sprite = holder.getAtlasSprite();
        final int width = holder.getWidth();
        if (width <= 0 || width != holder.getHeight() || holder.isRotated() || sprite == null) {
            // The original allocator may rotate or expand. Resume only with a new pass.
            expectedRoots = -1;
            return false;
        }
        // Different raw dimensions may have rounded to the same mipmap size.
        final int rawWidth = sprite.getIconWidth();
        if (rawWidth <= 0 || rawWidth != sprite.getIconHeight()) {
            expectedRoots = -1;
            return false;
        }
        if (side != width) {
            side = width;
            first = 0;
        }
        return true;
    }

    public boolean place(final List<Stitcher.Slot> roots, final Stitcher.Holder holder) {
        while (first < expectedRoots) {
            // Keep the successful root: its other children may still fit.
            if (roots.get(first).addSlot(holder)) return true;
            first++;
        }
        expectedRoots++; // Vanilla expansion appends one root or fails the stitch.
        return false;
    }
}

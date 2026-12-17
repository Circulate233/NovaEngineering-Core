package github.kasuminova.novaeng.client.texture;

import net.minecraft.client.renderer.texture.Stitcher.Holder;
import net.minecraft.client.renderer.texture.Stitcher.Slot;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StitchSearchTest {
    private static Holder icon(final int w, final int h) {
        final TextureAtlasSprite sprite = new TextureAtlasSprite("test") {
        };
        sprite.setIconWidth(w);
        sprite.setIconHeight(h);
        return new Holder(sprite, 0);
    }

    @Test
    void revisitsSuccessfulRootAndResetsOnResize() {
        final StitchSearch search = new StitchSearch();
        final List<Slot> roots = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            final Holder holder = icon(16, 16);
            assertTrue(search.begin(roots, holder));
            if (i < 2) {
                assertFalse(search.place(roots, holder));
                final Slot root = new Slot(i * 24, 0, i == 0 ? 24 : 48, 16);
                assertTrue(root.addSlot(holder));
                roots.add(root);
            } else assertTrue(search.place(roots, holder));
        }
        final Holder small = icon(8, 8);
        assertTrue(search.begin(roots, small));
        assertTrue(search.place(roots, small));
        final List<Slot> occupied = new ArrayList<>();
        roots.getFirst().getAllStitchSlots(occupied);
        assertSame(small, occupied.getLast().getStitchHolder());
        assertEquals(16, occupied.getLast().getOriginX());
        assertFalse(new StitchSearch().begin(roots, small));
        roots.clear();
        assertFalse(search.begin(roots, small));
        assertTrue(new StitchSearch().begin(roots, small));
    }

    @Test
    void incompatibleHoldersLeaveRotationAndOriginalSearchUntouched() {
        final Holder rotated = icon(16, 16);
        rotated.rotate();
        final Holder rounded = new Holder(icon(15, 16).getAtlasSprite(), 2);
        assertEquals(rounded.getWidth(), rounded.getHeight());
        final Holder custom = new Holder(icon(16, 16).getAtlasSprite(), 0) {
        };
        for (final Holder holder : List.of(rotated, rounded, custom, icon(16, 32), icon(32, 16), icon(0, 0), icon(-4, -4))) {
            final boolean orientation = holder.isRotated();
            final StitchSearch search = new StitchSearch();
            assertFalse(search.begin(List.of(), holder));
            assertEquals(orientation, holder.isRotated());
            assertFalse(search.begin(List.of(), icon(16, 16)));
        }
        assertFalse(new StitchSearch().begin(List.of(), null));
    }
}

package github.kasuminova.novaeng.mixin.enderutilities;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import fi.dy.masa.enderutilities.gui.client.GuiHandyBag;
import fi.dy.masa.enderutilities.gui.client.base.GuiEnderUtilities;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandyBagTooltipTest {
    @Test
    void onlyHandyBagDefersTheParentPassAndOtherGuiArgumentsStayIntact() throws Exception {
        final var handler = MixinGuiEnderUtilitiesTooltip.class.getDeclaredMethod("nova$deferHandyBagTooltip",
            GuiEnderUtilities.class, int.class, int.class, Operation.class);
        handler.setAccessible(true);
        final List<Object[]> calls = new ObjectArrayList<>();
        final Operation<Void> draw = args -> { calls.add(args); return null; };
        final var mixin = new MixinGuiEnderUtilitiesTooltip();
        final GuiHandyBag bag = allocate(GuiHandyBag.class);
        handler.invoke(mixin, bag, 20, 31, draw);
        assertTrue(calls.isEmpty());
        final GuiEnderUtilities ordinary = allocate(GuiEnderUtilities.class);
        handler.invoke(mixin, ordinary, 40, 51, draw);
        assertEquals(1, calls.size());
        assertSame(ordinary, calls.getFirst()[0]);
        assertEquals(40, calls.getFirst()[1]);
        assertEquals(51, calls.getFirst()[2]);
    }

    private static <T> T allocate(final Class<T> type) throws Exception {
        final Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        final var field = unsafe.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(unsafe.getMethod("allocateInstance", Class.class).invoke(field.get(null), type));
    }
}

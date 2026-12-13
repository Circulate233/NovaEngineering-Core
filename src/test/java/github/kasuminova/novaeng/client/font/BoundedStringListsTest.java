package github.kasuminova.novaeng.client.font;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BoundedStringListsTest {
    @Test
    void pureWordSplittingCoversLatinCjkBidiAndControlInputs() throws Exception {
        final Class<?> type = Class.forName("neofontrender.core.font.cosmic.CosmicTextSegmenter");
        final Method method = type.getDeclaredMethod("splitReusableWords", String.class);
        method.setAccessible(true);
        final BoundedStringLists words = new BoundedStringLists();
        for (final String text : List.of("", "hello world  next", "中文测试 mixed", "abc שלום", "line\nnext", "emoji 👨‍👩‍👧 text")) {
            @SuppressWarnings("unchecked") final List<String> expected = (List<String>) method.invoke(null, text);
            words.put(text, expected);
            assertEquals(expected, words.get(text));
            assertSame(words.get(text), words.get(text));
            assertEquals(text, String.join("", words.get(text)));
        }
    }

    @Test
    void cachedResultsStayImmutableAndIndependentOfTheInput() {
        final BoundedStringLists cache = new BoundedStringLists();
        final List<String> mutable = new ObjectArrayList<>(List.of("one", "two"));
        cache.put("onetwo", mutable);
        mutable.clear();
        assertEquals(List.of("one", "two"), cache.get("onetwo"));
        assertThrows(UnsupportedOperationException.class, () -> cache.get("onetwo").clear());
    }
}

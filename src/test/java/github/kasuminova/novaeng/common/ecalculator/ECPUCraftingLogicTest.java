package github.kasuminova.novaeng.common.ecalculator;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ECPUCraftingLogicTest {
    @Test
    void rollingSamplesMatchRecentTicksIncludingIdleTicksAndLargeDispatchCounts() {
        final Random random = new Random(381979);
        for (final int capacity : new int[]{1, 7, 31}) {
            final ECPUCraftingLogic.Samples samples = new ECPUCraftingLogic.Samples(capacity);
            final ArrayDeque<Tick> recent = new ArrayDeque<>();
            for (int tick = 0; tick < capacity * 4; tick++) {
                final Tick sample = new Tick(random.nextLong(10_000_000_000L),
                    tick % 3 == 0 ? 0 : random.nextInt(Integer.MAX_VALUE));
                samples.record(sample.nanos, sample.dispatches);
                recent.addLast(sample);
                if (recent.size() > capacity) recent.removeFirst();

                long nanos = 0;
                long dispatches = 0;
                for (final Tick value : recent) {
                    nanos += value.nanos;
                    dispatches += value.dispatches;
                }
                assertEquals((double) nanos / recent.size(), samples.averageNanos());
                assertEquals((double) dispatches / recent.size(), samples.averageDispatches());
            }
        }
    }

    private record Tick(long nanos, long dispatches) {
    }
}

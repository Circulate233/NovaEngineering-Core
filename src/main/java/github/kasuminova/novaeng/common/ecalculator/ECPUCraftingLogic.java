package github.kasuminova.novaeng.common.ecalculator;

import ae2.api.crafting.IPatternDetails;
import ae2.api.networking.crafting.ICraftingProvider;
import ae2.api.networking.energy.IEnergyService;
import ae2.crafting.execution.CraftingCpuLogic;
import ae2.crafting.execution.ExecutingCraftingJob;
import ae2.me.cluster.implementations.CraftingCPUCluster;
import ae2.me.service.CraftingService;
import net.minecraft.world.World;

import java.util.function.Function;

/**
 * Samples ECO-owned CPUs without changing AE's scheduling or dispatch rules.
 */
public final class ECPUCraftingLogic extends CraftingCpuLogic {
    private final Samples samples = new Samples(100);
    private long dispatchedPatterns;

    public ECPUCraftingLogic(final CraftingCPUCluster cluster) {
        super(cluster);
    }

    @Override
    protected void tickOwnedCraftingLogic(final IEnergyService energy, final CraftingService crafting) {
        dispatchedPatterns = 0;
        final long started = System.nanoTime();
        try {
            super.tickOwnedCraftingLogic(energy, crafting);
        } finally {
            samples.record(System.nanoTime() - started, dispatchedPatterns);
        }
    }

    @Override
    protected int dispatchCrafting(final ExecutingCraftingJob job, final int maxPatterns,
                                   final IEnergyService energy, final World world,
                                   final Function<IPatternDetails, Iterable<ICraftingProvider>> providers) {
        try {
            return super.dispatchCrafting(job, maxPatterns, energy, world, providers);
        } finally {
            dispatchedPatterns += confirmedDispatchPatterns;
        }
    }

    public double getAverageDispatches() {
        return samples.averageDispatches();
    }

    public double getAverageMicros() {
        return samples.averageNanos() / 1000.0;
    }

    static final class Samples {
        private final long[] nanos;
        private final long[] dispatches;
        private int cursor;
        private int size;
        private long totalNanos;
        private long totalDispatches;

        Samples(final int capacity) {
            nanos = new long[capacity];
            dispatches = new long[capacity];
        }

        void record(final long elapsedNanos, final long acceptedPatterns) {
            totalNanos += elapsedNanos - nanos[cursor];
            totalDispatches += acceptedPatterns - dispatches[cursor];
            nanos[cursor] = elapsedNanos;
            dispatches[cursor] = acceptedPatterns;
            if (++cursor == nanos.length) cursor = 0;
            if (size < nanos.length) size++;
        }

        double averageNanos() {
            return size == 0 ? 0 : (double) totalNanos / size;
        }

        double averageDispatches() {
            return size == 0 ? 0 : (double) totalDispatches / size;
        }
    }
}

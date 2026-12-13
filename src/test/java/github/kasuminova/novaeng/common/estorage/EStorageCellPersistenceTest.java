package github.kasuminova.novaeng.common.estorage;

import ae2.api.config.Actionable;
import ae2.api.networking.security.IActionSource;
import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEItemKey;
import github.kasuminova.novaeng.common.item.estorage.EStorageCell;
import github.kasuminova.novaeng.testutil.AETestEnvironment;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EStorageCellPersistenceTest {
    @Test
    void drainedMatrixCanBeRefilledWithMixedKeysAndReopened() {
        AETestEnvironment.initialize();
        var matrix = new ItemStack(EStorageCell.LEVEL_A);
        int[] changes = {0};
        var inventory = EStorageCell.LEVEL_A.open(matrix, () -> changes[0]++);
        var source = IActionSource.empty();
        var iron = AEItemKey.of(Items.IRON_INGOT);
        var water = Objects.requireNonNull(AEFluidKey.of(FluidRegistry.WATER));
        inventory.insert(iron, 21, Actionable.MODULATE, source);
        inventory.persist();
        inventory.extract(iron, 21, Actionable.MODULATE, source);
        inventory.persist();
        inventory.insert(water, 3500, Actionable.MODULATE, source);
        inventory.insert(iron, 9, Actionable.MODULATE, source);
        inventory.persist();
        var reopened = EStorageCell.LEVEL_A.open(matrix.copy(), () -> changes[0]++);
        assertEquals(2, reopened.getStoredTypes());
        assertEquals(3500, reopened.extract(water, Long.MAX_VALUE, Actionable.MODULATE, source));
        assertEquals(9, reopened.extract(iron, Long.MAX_VALUE, Actionable.MODULATE, source));
        assertEquals(6, changes[0]);
    }

    @Test
    void fullBudgetSimulationMatchesInsertionAndCanBeReusedAfterDraining() {
        AETestEnvironment.initialize();
        var iron = AEItemKey.of(Items.IRON_INGOT);
        var water = Objects.requireNonNull(AEFluidKey.of(FluidRegistry.WATER));
        var source = IActionSource.empty();
        for (var cell : List.of(EStorageCell.LEVEL_A, EStorageCell.LEVEL_B, EStorageCell.LEVEL_C)) {
            var matrix = new ItemStack(cell);
            var inventory = cell.open(matrix, null);
            long simulated = inventory.insert(iron, Long.MAX_VALUE, Actionable.SIMULATE, source);
            assertTrue(simulated > 0);
            assertTrue(inventory.getAvailableStacks().isEmpty());
            long inserted = inventory.insert(iron, Long.MAX_VALUE, Actionable.MODULATE, source);
            assertEquals(simulated, inserted);
            assertEquals(0, inventory.insert(iron, 1, Actionable.MODULATE, source));
            assertEquals(0, inventory.insert(water, 1, Actionable.MODULATE, source));

            inventory.persist();
            var reopened = cell.open(matrix.copy(), null);
            assertEquals(inserted, reopened.extract(iron, Long.MAX_VALUE, Actionable.MODULATE, source));
            assertTrue(reopened.getAvailableStacks().isEmpty());
            assertEquals(inserted, reopened.insert(iron, Long.MAX_VALUE, Actionable.MODULATE, source));
        }
    }

}

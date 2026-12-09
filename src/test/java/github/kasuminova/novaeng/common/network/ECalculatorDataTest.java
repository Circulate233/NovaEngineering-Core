package github.kasuminova.novaeng.common.network;

import java.util.Objects;
import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.prop.Levels;
import github.kasuminova.novaeng.common.container.data.ECalculatorData;
import github.kasuminova.novaeng.testutil.AETestEnvironment;
import io.netty.buffer.Unpooled;
import net.minecraft.init.Items;
import net.minecraftforge.fluids.FluidRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ECalculatorDataTest {
    @Test
    void monitorRoundTripsConcurrentItemAndFluidJobsWithTheirAmounts() {
        AETestEnvironment.initialize();
        var data = new ECalculatorData(16384, 2000, 100, 4, 1.5, 234.75,
            List.of(new ECalculatorData.ThreadCoreData(Levels.L4, 1, 1, 1, 1)),
            List.of(new ECalculatorData.ECPUData(new GenericStack(AEItemKey.of(Items.DIAMOND), 4), 1000, 12.5, 200.25),
                new ECalculatorData.ECPUData(new GenericStack(Objects.requireNonNull(AEFluidKey.of(FluidRegistry.WATER)), 3_000_000_000L), 1000, 0.125, 34.5)));
        var buffer = Unpooled.buffer();
        try {
            data.write(buffer);
            assertEquals(data, ECalculatorData.read(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}

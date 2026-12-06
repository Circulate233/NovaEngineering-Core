package github.kasuminova.novaeng.common.efabricator;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.api.stacks.KeyCounter;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker.CraftWork;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker.CraftingQueue;
import github.kasuminova.novaeng.testutil.AETestEnvironment;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EFabricatorQueueTest {
    @Test
    void partialBatchResumesWithItsRecipeRemaindersInOrder() {
        AETestEnvironment.initialize();
        var queue = new CraftingQueue();
        var product = AEItemKey.of(Items.CAKE);
        var remainder = AEItemKey.of(Items.BUCKET);
        var next = AEItemKey.of(Items.BREAD);
        var outputs = List.of(new GenericStack(product, 1), new GenericStack(remainder, 3));
        queue.add(new CraftWork(outputs, 2));
        queue.add(new CraftWork(outputs, 3));
        queue.add(new CraftWork(List.of(new GenericStack(next, 1)), 1));
        var buffer = new KeyCounter();
        assertEquals(3, queue.finish(3, buffer));

        var saved = new NBTTagCompound();
        queue.writeToNBT(saved);
        var resumed = new CraftingQueue();
        resumed.readFromNBT(saved);
        assertEquals(2, resumed.finish(2, buffer));
        assertEquals(0, buffer.get(next));
        assertEquals(5, buffer.get(product));
        assertEquals(15, buffer.get(remainder));
        assertEquals(1, resumed.finish(4, buffer));
        assertEquals(1, buffer.get(next));
        assertTrue(resumed.isEmpty());
    }
}

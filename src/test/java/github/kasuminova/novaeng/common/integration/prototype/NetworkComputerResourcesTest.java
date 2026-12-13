package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.config.Actionable;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKeyType;
import com.circulation.prototype_eng.api.network.resource.NetworkComputerComponentInventory;
import com.circulation.prototype_eng.api.network.resource.NetworkComputerComponentRegistry;
import com.circulation.prototype_eng.storage.SlottedResourceBuffer;
import github.kasuminova.novaeng.testutil.AETestEnvironment;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import it.unimi.dsi.fastutil.objects.Reference2LongMaps;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COOLING;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.MEMORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkComputerResourcesTest {
    @BeforeAll
    static void initialize() {
        AETestEnvironment.initialize();
        for (var name : new String[]{"ice", "liquid_nitrogen", "cryotheum"}) {
            if (FluidRegistry.getFluid(name) == null) {
                var texture = new ResourceLocation("minecraft", "blocks/water_still");
                FluidRegistry.registerFluid(new Fluid(name, texture, texture));
            }
        }
    }

    @Test
    void nativeComponentInventoryAggregatesMemoryCoolingAndEnergyCosts() {
        var registry = new NetworkComputerComponentRegistry();
        var processor = new ItemStack(Items.DIAMOND);
        var memory = new ItemStack(Items.EMERALD);
        registry.register(processor, (_, _) -> NetworkComponentItem.definition(false, 60, 200_000));
        registry.register(memory, (_, _) -> NetworkComponentItem.definition(true, 125, 150_000));
        registry.freeze();
        var inventory = new SlottedResourceBuffer(2, Reference2LongMaps.singleton(AEKeyType.items(), 64), () -> {
        });
        inventory.insert(AEItemKey.of(processor), 2, Actionable.MODULATE);
        inventory.insert(AEItemKey.of(memory), 1, Actionable.MODULATE);
        var captured = NetworkComputerComponentInventory.capture(registry, null, ObjectLists.singleton(inventory));
        assertEquals(120, captured.resourcesPerTick().getDouble(COMPUTE));
        assertEquals(125, captured.resourcesPerTick().getDouble(MEMORY));
        assertEquals(0, captured.resourcesPerTick().getDouble(COOLING));
        assertEquals(120, captured.requiredResources().getDouble(MEMORY));
        assertEquals(240, captured.requiredResources().getDouble(COOLING));
        assertEquals(550_000, captured.energyPerTick());
        assertEquals(0, captured.concurrencyPerTick());
    }

    @Test
    void everyComputerUsesTheSameNativeWholeBatchCoolingConversionIncludingTierOne() {
        var cooling = NetworkDevices.coolingRecipes();
        assertEquals(3, cooling.size());
        long[] inputs = {100, 8, 7};
        for (int index = 0; index < cooling.size(); index++) {
            var recipe = cooling.get(index);
            assertEquals(inputs[index], recipe.unitInputs().getFirst().amount());
            assertEquals(3_000, recipe.unitResources().getDouble(COOLING));
            assertEquals(0, recipe.unitsFor(Reference2DoubleMaps.singleton(COOLING, 0), Reference2DoubleMaps.emptyMap()));
            assertEquals(1, recipe.unitsFor(Reference2DoubleMaps.singleton(COOLING, 40), Reference2DoubleMaps.emptyMap()));
            assertEquals(2, recipe.unitsFor(Reference2DoubleMaps.singleton(COOLING, 3_001), Reference2DoubleMaps.emptyMap()));
            assertEquals(1, recipe.unitsFor(Reference2DoubleMaps.singleton(COOLING, 3_001), Reference2DoubleMaps.singleton(COOLING, 1)));
        }
        double[] limits = {20, 2_000, 24_000, 80_000};
        for (int tier = 0; tier < limits.length; tier++)
            assertEquals(limits[tier], NetworkDevices.computeLimit(tier, 1));
        for (int sections = 1; sections <= 10; sections++) {
            assertEquals(80_000.0 * sections, NetworkDevices.computeLimit(3, sections));
            assertTrue(cooling.getFirst().unitsFor(Reference2DoubleMaps.singleton(COOLING, 160_000 * sections),
                Reference2DoubleMaps.emptyMap()) > 0);
        }
        assertThrows(IllegalArgumentException.class, () -> NetworkDevices.computeLimit(0, 2));
        assertThrows(IllegalArgumentException.class, () -> NetworkDevices.computeLimit(3, 11));
    }
}

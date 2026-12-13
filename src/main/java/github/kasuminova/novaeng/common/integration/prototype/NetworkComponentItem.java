package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.network.resource.NetworkComputerComponent;
import com.circulation.prototype_eng.api.network.resource.NetworkResourceType;
import github.kasuminova.novaeng.common.core.CreativeTabNovaEng;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import it.unimi.dsi.fastutil.objects.Reference2DoubleOpenHashMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class NetworkComponentItem extends Item implements NetworkComputerComponent {
    private final Capture definition;
    private final boolean glint;
    private final boolean memory;

    public NetworkComponentItem(boolean memory, double capacity, long energy, boolean glint) {
        setMaxStackSize(1);
        setCreativeTab(CreativeTabNovaEng.INSTANCE);
        this.glint = glint;
        this.memory = memory;
        definition = definition(memory, capacity, energy);
    }

    static Capture definition(boolean memory, double capacity, long energy) {
        var required = new Reference2DoubleOpenHashMap<NetworkResourceType>();
        if (!memory) {
            required.put(NovaNetworkResources.MEMORY, capacity);
            required.put(NovaNetworkResources.COOLING, capacity * 2);
        }
        return new Capture(Reference2DoubleMaps.singleton(memory ? NovaNetworkResources.MEMORY : NovaNetworkResources.COMPUTE, capacity),
            required, energy, () -> true);
    }

    public boolean memory() {
        return memory;
    }

    public double capacity() {
        return definition.resourcesPerItem().getDouble(memory ? NovaNetworkResources.MEMORY : NovaNetworkResources.COMPUTE);
    }

    public long energy() {
        return definition.energyPerTick();
    }

    @Override
    public Capture capture(ItemStack item, MachineInstance computer) {
        return definition;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return glint;
    }
}

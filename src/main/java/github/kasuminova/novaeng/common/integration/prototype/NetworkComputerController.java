package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.machine.ComputerController;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.identity.MachineIdentityRegistry;
import com.circulation.prototype_eng.api.network.NetworkDeviceSnapshot;
import com.circulation.prototype_eng.api.network.NetworkRuntime;
import com.circulation.prototype_eng.api.network.resource.ComputerRecipe;
import com.circulation.prototype_eng.api.network.resource.NetworkResourceType;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;

import java.util.List;

/**
 * All computer models require network level 1, independently of their hardware tier.
 */
public final class NetworkComputerController extends ComputerController {
    public NetworkComputerController(MachineType type, Reference2DoubleMap<NetworkResourceType> limits, List<ComputerRecipe> recipes) {
        super(type, 0, limits, recipes);
    }

    @Override
    public NetworkRuntime.Capture networkCapture(MachineIdentityRegistry.Registration identity) {
        var capture = super.networkCapture(identity);
        var snapshot = capture.snapshot();
        var leveled = new NetworkDeviceSnapshot(snapshot.identity(), snapshot.role(), 1,
            snapshot.formed(), snapshot.loadOrder(), snapshot.concurrencyPerTick(), snapshot.resourcesPerTick(),
            snapshot.resourceModifier(), snapshot.dataCenterCapacity(), snapshot.storedResearchCount(), snapshot.dataCenterResearch());
        return new NetworkRuntime.Capture(leveled, capture.current(), capture.centerPower(), capture.computerWork());
    }
}

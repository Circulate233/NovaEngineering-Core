package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.gui.MachineGuiRegistry;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.process.RecipeParallelism;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.crafttweaker.util.NovaEngUtils.formatDouble;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NetworkControllerInfo {
    private NetworkControllerInfo() {
    }

    @SubscribeEvent
    public static void register(MachineRuntimeRegistrationEvent event) {
        for (var type : event.registry().types()) {
            if (Tags.MOD_ID.equals(type.id().getNamespace()) && type.networkRequirement() == 1)
                MachineGuiRegistry.registerInfo(type.id(), NetworkControllerInfo::gui);
        }
    }

    private static void gui(MachineGuiInfoEvent event) {
        var machine = event.machine();
        var device = machine.networkDevice();
        var view = device == null ? null : device.view();
        var team = view == null ? null : view.team();
        if (team == null || !device.allowsNetworkWork()) {
            event.addLine(new TextComponentTranslation("novaeng.network.gui.disconnected"));
            return;
        }
        event.addLine(new TextComponentTranslation("novaeng.network.gui.connected"));
        double supply = team.resourcesPerTick().getDouble(COMPUTE);
        double used = view.occupiedResource().applyAsDouble(COMPUTE);
        event.addLine(new TextComponentTranslation("novaeng.network.gui.compute",
            formatDouble(used, 2), formatDouble(Math.max(0, supply - used), 2), formatDouble(supply, 2)));
        double demand = computeDemand(machine);
        if (demand > 0)
            event.addLine(new TextComponentTranslation("novaeng.network.gui.demand", formatDouble(demand, 2)));
    }

    public static double computeDemand(MachineInstance machine) {
        double demand = 0;
        for (var host : machine.recipeHosts()) {
            for (var slot : host.slots()) {
                var process = slot.process();
                if (process == null) continue;
                for (var requirement : process.orderedRequirements()) {
                    if (requirement.payload() instanceof NetworkRecipeWork.Binding binding) {
                        demand += binding.requirements().resources().getDouble(COMPUTE) * RecipeParallelism.effective(process);
                    }
                }
            }
        }
        return demand;
    }
}

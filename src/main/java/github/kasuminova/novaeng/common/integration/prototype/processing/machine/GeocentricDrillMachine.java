package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.GeocentricDrillState;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.MiningInventory;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.GeocentricDrillBlock;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class GeocentricDrillMachine {
    public static final ResourceLocation ID = id("earth_drill");
    public static final ResourceLocation POOL_ID = id("earth_drill/recipes");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("earth_drill/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    public static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.geocentric_drill_controller.name", id("earth_drill/structure"))
                                                      .saveRevision("earth-drill-pe-v1").recipePool(POOL_ID)
                                                      .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).requiresNetwork(true)
                                                      .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                      .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 1_000)
                                                      .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 1_000)
                                                      .component(GeocentricDrillState.TYPE, GeocentricDrillState.CODEC)
                                                      .component(MiningInventory.TYPE, MiningInventory.CODEC)
                                                      .controllerInventorySlots(MiningInventory.SLOT_COUNT)
                                                      .onEvent(ControllerInventoryEvent.class, MiningInventory::changed)
                                                      .onEvent(MachineLifecycleEvent.Loaded.class, MiningInventory::loaded)
                                                      .recreated(NETWORK).build();

    private GeocentricDrillMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
        event.controllerFactory(ID, GeocentricDrillBlock::new);
    }
}

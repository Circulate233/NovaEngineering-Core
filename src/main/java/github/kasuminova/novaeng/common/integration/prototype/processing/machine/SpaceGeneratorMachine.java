package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.data.DataComponents;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.SpaceGeneratorState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.SpaceGeneratorControllerTile;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpaceGeneratorMachine {
    public static final ResourceLocation ID = id("space_generator");
    public static final ResourceLocation POOL_ID = id("space_generator/recipes");
    public static final ResourceLocation CORE = id("space_generator/core");
    public static final ResourceLocation SINGULARITY = id("space_generator/singularity");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("space_generator/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = definition();

    private SpaceGeneratorMachine() {
    }

    private static MachineType definition() {
        var builder = MachineType.builder(ID, () -> "tile.novaeng_core.space_generator.name", id("space_generator/structure"))
                                 .saveRevision("space-generator-v1").recipePool(POOL_ID)
                                 .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).requiresNetwork(true)
                                 .component(SpaceGeneratorState.TYPE, SpaceGeneratorState.CODEC).recreated(NETWORK)
                                 .recreated(DataComponents.MACHINE)
                                 .onEvent(MachineLifecycleEvent.Loaded.class, event -> SpaceGeneratorState.syncMode(event.machine()))
                                 .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 2)
                                 .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 2_000_000_000)
                                 .workSlot(new WorkSlotDefinition("novaeng.space_generator.thread.core", ObjectSets.singleton(CORE)))
                                 .workSlot(new WorkSlotDefinition("novaeng.space_generator.thread.singularity", ObjectSets.singleton(SINGULARITY)))
                                 .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, SpaceGeneratorState::tick)
                                 .onEvent(MachineGuiInfoEvent.class, SpaceGeneratorState::gui)
                                 .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(64, 64));
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
        GameRegistry.registerTileEntity(SpaceGeneratorControllerTile.class, id("space_generator_controller"));
        event.controllerFactory(ID, SpaceGeneratorControllerTile::block);
    }
}

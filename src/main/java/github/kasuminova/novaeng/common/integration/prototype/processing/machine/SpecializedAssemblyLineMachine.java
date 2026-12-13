package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.AssemblyLineState;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.network.MachineNetworkDevice.DEFAULT;
import static com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements.EMPTY;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpecializedAssemblyLineMachine {
    public static final ResourceLocation ID = id("assembly_line_plus");
    public static final ResourceLocation STRUCTURE_ID = id("assembly_line_plus/structure");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("assembly_line_plus/network_work"),
            DEFAULT,
            EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.assembly_line_plus.name", STRUCTURE_ID)
                                                       .saveRevision("assembly_line_plus-v1")
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_3"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_4"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_5"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_6"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_7"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_8"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_9"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_10"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_11"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_12"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_13"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_14"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_15"))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 16)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 64)
                                                       .attribute(StandardMachineAttributes.PROCESS_SPEED, 4)
                                                       .controllerInventorySlots(1)
                                                       .component(AssemblyLineState.TYPE, AssemblyLineState.CODEC)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, AssemblyLineState::markerLoaded)
                                                       .onEvent(ControllerInventoryEvent.class, AssemblyLineState::markerChanged)
                                                       .onEvent(MachineGuiInfoEvent.class, AssemblyLineState::gui)
                                                       .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, AssemblyLineState::checkMarker)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .recipePool(AssemblyLineMachine.POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private SpecializedAssemblyLineMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

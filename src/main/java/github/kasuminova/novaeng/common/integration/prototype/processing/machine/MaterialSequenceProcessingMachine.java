package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.SequenceCompartments;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MaterialSequenceProcessingMachine {
    public static final ResourceLocation ID = id("material_sequence_processing");
    public static final ResourceLocation POOL_ID = id("material_sequence_processing/recipes");
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("material_sequence_processing/network_work"),
            MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = create();

    private MaterialSequenceProcessingMachine() {
    }

    private static MachineType create() {
        var builder = MachineType.builder(ID, () -> "tile.novaeng_core.material_sequence_processing.name",
                                     id("material_sequence_processing/structure"))
                                 .saveRevision("material-sequence-processing-v1")
                                 .requiresNetwork(true)
                                 .recreated(NETWORK_WORK)
                                 .recreated(SequenceCompartments.TYPE)
                                 .onEvent(MachineStructureUpdateEvent.class, event -> SequenceCompartments.refresh(event.machine()))
                                 .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 8)
                                 .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                 .recipePool(POOL_ID)
                                 .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16));
        for (int index = 0; index < 8; index++)
            builder.workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_" + index));
        return builder.build();
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

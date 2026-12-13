package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.network.MachineNetworkDevice.DEFAULT;
import static com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements.EMPTY;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AtomicReconstructorMachine {
    public static final ResourceLocation ID = id("atomic_reconstructor");
    public static final ResourceLocation STRUCTURE_ID = id("atomic_reconstructor/structure");
    public static final ResourceLocation POOL_ID = id("atomic_reconstructor/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("atomic_reconstructor/network_work"),
            DEFAULT,
            EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.atomic_reconstructor.name", STRUCTURE_ID)
                                                       .saveRevision("atomic-reconstructor-v1")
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
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 10)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private AtomicReconstructorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

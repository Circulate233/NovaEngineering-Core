package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FluixRecastingMachine {
    public static final ResourceLocation ID = id("fluix");
    public static final ResourceLocation STRUCTURE_ID = id("fluix/structure");
    public static final ResourceLocation POOL_ID = id("fluix/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.fluix.name", STRUCTURE_ID)
                                                       .saveRevision("fluix-v1")
                                                       .attribute(PROCESS_PARALLELISM, 32)
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_3"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_4"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_5"))
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 6)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private FluixRecastingMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

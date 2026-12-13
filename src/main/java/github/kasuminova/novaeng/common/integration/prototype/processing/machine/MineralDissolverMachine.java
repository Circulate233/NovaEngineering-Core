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
public final class MineralDissolverMachine {
    public static final ResourceLocation ID = id("mineral_dissolver");
    public static final ResourceLocation STRUCTURE_ID = id("mineral_dissolver/structure");
    public static final ResourceLocation POOL_ID = id("mineral_dissolver/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.mineral_dissolver.name", STRUCTURE_ID)
                                                       .saveRevision("mineral-dissolver-v1")
                                                       .attribute(PROCESS_PARALLELISM, 128)
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_3"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_4"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_5"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_6"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_7"))
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 8)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private MineralDissolverMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HybridGeneratorMachine {
    public static final String TITLE = "tile.novaeng_core.hybrid_generator.name";
    public static final ResourceLocation POOL_ID = id("hybrid_generator/recipes");
    private static final MachineType TYPE = MachineType.builder(id("hybrid_generator"), () -> TITLE, id("hybrid_generator/structure"))
                                                       .saveRevision("hybrid-generator-v1").recipePool(POOL_ID).requiresNetwork(false).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .workSlot(new WorkSlotDefinition("novaeng.hybrid_generator.thread.fuel_1")).workSlot(new WorkSlotDefinition("novaeng.hybrid_generator.thread.fuel_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.hybrid_generator.thread.fuel_3")).workSlot(new WorkSlotDefinition("novaeng.hybrid_generator.thread.fuel_4"))
                                                       .attribute(MAX_CONCURRENT_PROCESSES, 4)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)).build();

    private HybridGeneratorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

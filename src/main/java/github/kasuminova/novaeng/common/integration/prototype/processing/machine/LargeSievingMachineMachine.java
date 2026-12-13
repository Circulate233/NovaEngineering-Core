package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.StructureTier;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeSievingMachineMachine {
    public static final ResourceLocation POOL_ID = id("large_sieving_machine/recipes");
    public static final String TITLE = "tile.novaeng_core.large_sieving_machine.name";

    private static final BlockPos ENERGY_HATCH = new BlockPos(-1, 0, 0);
    private static final MachineType TYPE = MachineType.builder(id("large_sieving_machine"), () -> TITLE, id("large_sieving_machine/structure"))
                                                       .saveRevision("large-sieving-machine-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(StructureTier.TYPE)
                                                       .onEvent(MachineStructureUpdateEvent.class, StructureTier.energy(ENERGY_HATCH, false))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 4)
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_3"))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private LargeSievingMachineMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

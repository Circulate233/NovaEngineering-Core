package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.energy.EnergyHatchConfiguration;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ManaAggregatorMachine {
    public static final ResourceLocation ID = id("bot_crafter");
    public static final ResourceLocation STRUCTURE_ID = id("bot_crafter/structure");
    public static final ResourceLocation POOL_ID = id("bot_crafter/recipes");
    public static final String TITLE = "tile.novaeng_core.bot_crafter.name";

    private static final BlockPos ENERGY_HATCH_POSITION = new BlockPos(0, 0, -1);
    private static final ComponentType<MachineInstance, EnergyHatchState> ENERGY_HATCH =
        new ComponentType<>(id("bot_crafter/energy_hatch"), _ -> new EnergyHatchState(), ObjectLists.emptyList());

    private static final MachineType TYPE = MachineType.builder(ID, () -> TITLE, STRUCTURE_ID)
                                                       .saveRevision("bot-crafter-v1")
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_0"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_1"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_2"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_3"))
                                                       .workSlot(new WorkSlotDefinition("novaeng.machine.thread.processing_4"))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 5)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .recreated(ENERGY_HATCH)
                                                       .onEvent(MachineStructureUpdateEvent.class, event -> refreshHatchTier(event.machine(), event.formed()))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> refreshHatchTier(event.machine(), true))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private ManaAggregatorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static int energyHatchTier(MachineInstance machine) {
        return machine.components().get(ENERGY_HATCH).tier;
    }

    private static void refreshHatchTier(MachineInstance machine, boolean formed) {
        var state = machine.components().get(ENERGY_HATCH);
        state.tier = 0;
        if (!formed) return;
        var binding = structureHatch(machine, ENERGY_HATCH_POSITION);
        if (binding.energyInput() != null && binding.provider() instanceof ReconfigurableHatch hatch
            && hatch.effectiveConfiguration() instanceof EnergyHatchConfiguration energy && energy.input() != null) {
            state.tier = hatch.tier().level();
        }
    }

    private static final class EnergyHatchState {
        private int tier;
    }
}

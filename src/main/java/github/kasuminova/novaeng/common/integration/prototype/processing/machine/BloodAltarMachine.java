package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.BloodAltarController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BloodAltarMachine {
    public static final ResourceLocation ID = id("mm_altar");
    public static final ResourceLocation STRUCTURE_ID = id("mm_altar/structure");
    public static final ResourceLocation POOL_ID = id("mm_altar/recipes");
    public static final ResourceLocation CRAFTING = id("mm_altar/crafting");
    public static final ResourceLocation FILLING = id("mm_altar/filling");
    public static final ResourceLocation EXPORTING = id("mm_altar/exporting");
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.mm_altar.name", STRUCTURE_ID)
                                                       .saveRevision("blood-altar-v1")
                                                       .instanceFactory(BloodAltarController::new)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .requiresNetwork(false)
                                                       .onEvent(MachineStructureUpdateEvent.class, BloodAltarController::structure)
                                                       .onEvent(MachineGuiInfoEvent.class, BloodAltarController::gui)
                                                       .workSlot(new WorkSlotDefinition("novaeng.mm_altar.thread.crafting", ObjectSets.singleton(CRAFTING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.mm_altar.thread.filling", ObjectSets.singleton(FILLING)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.mm_altar.thread.exporting", ObjectSets.singleton(EXPORTING)))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 3)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 256)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 256)
                                                       .recipePool(POOL_ID)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private BloodAltarMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

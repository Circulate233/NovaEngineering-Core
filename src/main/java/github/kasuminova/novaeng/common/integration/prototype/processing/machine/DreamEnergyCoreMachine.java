package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DreamEnergyState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.DreamEnergyCoreController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DreamEnergyCoreMachine {
    public static final ResourceLocation ID = id("dream_energy_core");
    public static final ResourceLocation STRUCTURE_ID = id("dream_energy_core/structure");
    public static final ResourceLocation POOL_ID = id("dream_energy_core/recipes");
    public static final ResourceLocation RECEIVE = id("dream_energy_core/receive");
    public static final ResourceLocation EXTRACT = id("dream_energy_core/extract");
    public static final ResourceLocation FAIRY = id("dream_energy_core/fairy");
    public static final ResourceLocation MANA = id("dream_energy_core/mana");
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.dream_energy_core.name", STRUCTURE_ID)
                                                       .saveRevision("dream-energy-core-v1").recipePool(POOL_ID).requiresNetwork(false)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .instanceFactory(DreamEnergyCoreController::new)
                                                       .controllerInventorySlots(2)
                                                       .workSlot(new WorkSlotDefinition("novaeng.dream_energy_core.thread.receive", ObjectSets.singleton(RECEIVE)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.dream_energy_core.thread.extract", ObjectSets.singleton(EXTRACT)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.dream_energy_core.thread.fairy", ObjectSets.singleton(FAIRY)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.dream_energy_core.thread.mana", ObjectSets.singleton(MANA)))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 4)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 4)
                                                       .component(DreamEnergyState.TYPE, DreamEnergyState.CODEC)
                                                       .onEvent(ControllerInventoryEvent.class, DreamEnergyState::inventory)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, DreamEnergyState::loaded)
                                                       .onEvent(MachineStructureUpdateEvent.class, DreamEnergyState::structure)
                                                       .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, DreamEnergyState::tick)
                                                       .onEvent(MachineGuiInfoEvent.class, DreamEnergyState::gui)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)).build();

    private DreamEnergyCoreMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

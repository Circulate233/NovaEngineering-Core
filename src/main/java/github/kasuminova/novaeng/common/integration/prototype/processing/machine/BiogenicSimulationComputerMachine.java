package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.ControllerInventoryEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineAssembly;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.machine.workslot.MachineWorkSlots;
import com.circulation.prototype_eng.api.machine.workslot.MachineWorkSlotsNbt;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.BiogenicSimulationState;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.BiogenicSimulationComputerRecipes;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BiogenicSimulationComputerMachine {
    public static final ResourceLocation POOL_ID = id("biogenic_simulation_computer");
    private static final String SAVE_REVISION = "biogenic-simulation-computer-v1";
    private static final MachineWorkSlotsNbt BATCH_SLOTS =
        MachineWorkSlotsNbt.following("biogenic-simulation-computer-v2", RecipeRegistry.INSTANCE);
    private static final MachineType TYPE = MachineType.builder(POOL_ID,
                                                           () -> "tile.novaeng_core.biogenic_simulation_computer.name", id("biogenic_simulation_computer/structure"))
                                                       .saveRevision(SAVE_REVISION).requiresNetwork(true)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).recreated(BiogenicSimulationComputerRecipes.NETWORK)
                                                       .component(BiogenicSimulationState.TYPE, BiogenicSimulationState.CODEC)
                                                       .controllerInventorySlots(BiogenicSimulationState.SLOT_COUNT)
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, BiogenicSimulationState::loaded)
                                                       .onEvent(ControllerInventoryEvent.class, BiogenicSimulationState::changed)
                                                       .onEvent(MachineGuiInfoEvent.class, BiogenicSimulationState::gui)
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 1)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 1)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 32)
                                                       .recipePool(POOL_ID).processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)).build();

    private BiogenicSimulationComputerMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    @SubscribeEvent
    public static void runtime(MachineRuntimeRegistrationEvent event) {
        event.assembly(MachineAssembly.builder(TYPE, SAVE_REVISION)
                                      .component(MachineWorkSlots.TYPE, new MachineComponentCodec<>() {
                                          @Override
                                          public void validate(MachineInstance owner, MachineWorkSlots slots) {
                                              for (var scanner : owner.recipeScanners()) {
                                                  if (scanner.host() == slots)
                                                      scanner.validateProcessCodecs(BATCH_SLOTS.processCodecs());
                                              }
                                          }

                                          @Override
                                          public NBTTagCompound encode(MachineInstance owner, MachineWorkSlots slots) {
                                              return BATCH_SLOTS.encode(slots);
                                          }

                                          @Override
                                          public MachineWorkSlots restore(MachineInstance owner, MachineWorkSlots slots, NBTTagCompound saved) {
                                              // Only the old work slots are retired. The saved models are restored by their component.
                                              if (!SAVE_REVISION.equals(saved.getString("Revision")))
                                                  BATCH_SLOTS.restore(slots, saved);
                                              return slots;
                                          }
                                      }).build());
    }
}

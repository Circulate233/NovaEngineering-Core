package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.storage.ReconfigurableHatch;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.ProcessingCondition;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.structureHatch;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PhaseLenseMachine {
    public static final ResourceLocation POOL_ID = id("phaselense/recipes");
    public static final String TITLE = "tile.novaeng_core.phaselense.name";
    public static final ComponentType<MachineInstance, ProcessingCondition> CONDITION =
        ProcessingCondition.component("phaselense", ProcessingCondition.Profile.PRISM);
    private static final BlockPos MODIFIER_HATCH = new BlockPos(-1, 0, 0);

    private static final MachineType TYPE = MachineType.builder(id("phaselense"), () -> TITLE, id("phaselense/structure"))
                                                       .saveRevision("phaselense-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 16)
                                                       .attribute(StandardMachineAttributes.PROCESS_SPEED, 0.4)
                                                       .component(CONDITION, ProcessingCondition.CODEC)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.machine().components().get(CONDITION).gui(event))
                                                       .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                           ProcessingCondition.processed(event, CONDITION);
                                                       })
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> ProcessingCondition.tick(event, CONDITION))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> ProcessingCondition.loaded(event, CONDITION))
                                                       .onEvent(MachineStructureUpdateEvent.class, PhaseLenseMachine::updateHatch)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private PhaseLenseMachine() {
    }

    private static void updateHatch(MachineStructureUpdateEvent event) {
        var machine = event.machine();
        var binding = event.formed() ? structureHatch(machine, MODIFIER_HATCH) : null;
        int tier = binding != null && binding.energyInput() != null && binding.provider() instanceof ReconfigurableHatch hatch
            ? hatch.tier().level() : 0;
        machine.components().get(CONDITION).hatch(machine, tier);
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

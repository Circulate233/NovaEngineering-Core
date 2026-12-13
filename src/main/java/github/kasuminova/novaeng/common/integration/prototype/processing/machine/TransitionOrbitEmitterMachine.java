package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DysonLink;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_CONCURRENT_PROCESSES;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class TransitionOrbitEmitterMachine {
    public static final String TITLE = "tile.novaeng_core.transition_orbit_emitter.name";
    public static final ResourceLocation POOL_ID = id("transition_orbit_emitter/recipes");
    public static final ResourceLocation LAUNCH = id("transition_orbit_emitter/launch");
    public static final ResourceLocation OPTICS = id("transition_orbit_emitter/optics");
    public static final String LAUNCH_SLOT = "novaeng.transition_orbit_emitter.thread.launch";
    private static final MachineType TYPE = DysonLink.configure(MachineType.builder(id("transition_orbit_emitter"), () -> TITLE,
                                                                               id("transition_orbit_emitter/structure"))
                                                                           .saveRevision("transition-orbit-emitter-v1").recipePool(POOL_ID)
                                                                           .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).attribute(MAX_CONCURRENT_PROCESSES, 2)
                                                                           .workSlot(new WorkSlotDefinition(LAUNCH_SLOT, ObjectSets.singleton(LAUNCH)))
                                                                           .workSlot(new WorkSlotDefinition("novaeng.transition_orbit_emitter.thread.optics", ObjectSets.singleton(OPTICS)))
                                                                           .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16)), 1)
                                                     .onEvent(MachineGuiInfoEvent.class, event -> DysonLink.get(event.machine()).gui(event, false))
                                                     .build();

    private TransitionOrbitEmitterMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

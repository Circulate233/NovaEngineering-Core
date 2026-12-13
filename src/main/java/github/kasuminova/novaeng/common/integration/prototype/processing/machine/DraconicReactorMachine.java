package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.machine.workslot.WorkSlotDefinition;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import com.circulation.prototype_eng.api.structure.json.StructurePredicateRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DraconicReactorState;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DraconicReactorMachine {
    public static final String TITLE = "tile.novaeng_core.draconic_reactor.name";
    public static final ResourceLocation POOL_ID = id("draconic_reactor/recipes");
    public static final ResourceLocation REACTION = id("draconic_reactor/reaction");
    public static final ResourceLocation FUEL = id("draconic_reactor/fuel");

    private static final MachineType TYPE = MachineType.builder(id("draconic_reactor"), () -> TITLE, id("draconic_reactor/structure"))
                                                       .saveRevision("draconic-reactor-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .workSlot(new WorkSlotDefinition("novaeng.draconic_reactor.thread.reaction", ObjectSets.singleton(REACTION)))
                                                       .workSlot(new WorkSlotDefinition("novaeng.draconic_reactor.thread.fuel", ObjectSets.singleton(FUEL)))
                                                       .attribute(StandardMachineAttributes.MAX_CONCURRENT_PROCESSES, 2)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 1_000)
                                                       .component(DraconicReactorState.TYPE, DraconicReactorState.CODEC)
                                                       .onEvent(MachineTickEvent.Normal.class, CallbackThread.ASYNC, DraconicReactorState::tick)
                                                       .onEvent(MachineStructureUpdateEvent.class, DraconicReactorState::structure)
                                                       .onEvent(MachineGuiInfoEvent.class, DraconicReactorState::gui)
                                                       .onEvent(MachineLifecycleEvent.Unloaded.class, event -> DraconicReactorState.get(event.machine()).clearEffects())
                                                       .onEvent(MachineLifecycleEvent.ControllerBroken.class, event -> DraconicReactorState.get(event.machine()).clearEffects())
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private DraconicReactorMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    @SubscribeEvent
    public static void predicates(StructurePredicateRegistrationEvent event) {
        var coolant = new ResourceLocation(Loader.isModLoaded("super_solar_panels")
            ? "super_solar_panels:neutronfluid" : "minecraft:flowing_water");
        event.registry().register(id("draconic_reactor/neutron_coolant"), ObjectSets.singleton("meta"),
            (params, resolver) -> resolver.resolveState(coolant, params.meta(),
                Object2ObjectMaps.emptyMap(), Object2ObjectMaps.emptyMap()));
    }
}

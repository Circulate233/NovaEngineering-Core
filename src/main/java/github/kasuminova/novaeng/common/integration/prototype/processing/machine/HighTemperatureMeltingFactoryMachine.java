package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.machine.lifecycle.MachineLifecycleEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.event.RecipeTickEvent;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.ProcessingCondition;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HighTemperatureMeltingFactoryMachine {
    public static final ResourceLocation POOL_ID = id("high_temp_melting_factory/recipes");
    public static final String TITLE = "tile.novaeng_core.high_temp_melting_factory.name";
    public static final ComponentType<MachineInstance, ProcessingCondition> CONDITION =
        ProcessingCondition.component("high_temp_melting_factory", ProcessingCondition.Profile.MELTER);

    private static final MachineType TYPE = MachineType.builder(id("high_temp_melting_factory"), () -> TITLE, id("high_temp_melting_factory/structure"))
                                                       .saveRevision("high-temp-melting-factory-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 256)
                                                       .attribute(StandardMachineAttributes.MAX_PROCESS_PARALLELISM, 256)
                                                       .attribute(StandardMachineAttributes.PROCESS_SPEED, 0.4)
                                                       .component(CONDITION, ProcessingCondition.CODEC)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.machine().components().get(CONDITION).gui(event))
                                                       .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                           ProcessingCondition.processed(event, CONDITION);
                                                       })
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> ProcessingCondition.tick(event, CONDITION))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> ProcessingCondition.loaded(event, CONDITION))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private HighTemperatureMeltingFactoryMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

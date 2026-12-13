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
public final class CovalentOverloaderMachine {
    public static final ResourceLocation POOL_ID = id("covalent_overloader/recipes");
    public static final String TITLE = "tile.novaeng_core.covalent_overloader.name";
    public static final ComponentType<MachineInstance, ProcessingCondition> CONDITION =
        ProcessingCondition.component("covalent_overloader", ProcessingCondition.Profile.INFUSER);

    private static final MachineType TYPE = MachineType.builder(id("covalent_overloader"), () -> TITLE, id("covalent_overloader/structure"))
                                                       .saveRevision("covalent-overloader-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .attribute(StandardMachineAttributes.PROCESS_SPEED, 0.2)
                                                       .component(CONDITION, ProcessingCondition.CODEC)
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.machine().components().get(CONDITION).gui(event))
                                                       .onEvent(RecipeTickEvent.class, CallbackThread.ASYNC, event -> {
                                                           ProcessingCondition.processed(event, CONDITION);
                                                       })
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> ProcessingCondition.tick(event, CONDITION))
                                                       .onEvent(MachineLifecycleEvent.Loaded.class, event -> ProcessingCondition.loaded(event, CONDITION))
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private CovalentOverloaderMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

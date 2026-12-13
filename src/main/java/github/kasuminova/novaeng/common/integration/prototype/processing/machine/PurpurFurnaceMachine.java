package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineTickEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.common.integration.prototype.processing.FurnaceExperience;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PurpurFurnaceMachine {
    public static final ResourceLocation ID = id("purpur_furance");
    public static final ResourceLocation STRUCTURE_ID = id("purpur_furance/structure");
    public static final ResourceLocation POOL_ID = id("purpur_furance/recipes");

    public static final ComponentType<MachineInstance, FurnaceExperience> EXPERIENCE =
        FurnaceExperience.component("purpur_furance", 100_000);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.purpur_furance.name", STRUCTURE_ID)
                                                       .saveRevision("purpur-furnace-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .component(EXPERIENCE, FurnaceExperience.CODEC)
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> event.machine().components().get(EXPERIENCE).output(event))
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.machine().components().get(EXPERIENCE).gui(event))
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private PurpurFurnaceMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

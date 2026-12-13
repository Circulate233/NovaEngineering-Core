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
public final class MelodicSmeltingPlantMachine {
    public static final ResourceLocation ID = id("melodic_smelting_plant");
    public static final ResourceLocation STRUCTURE_ID = id("melodic_smelting_plant/structure");
    public static final ResourceLocation POOL_ID = id("melodic_smelting_plant/recipes");

    public static final ComponentType<MachineInstance, FurnaceExperience> EXPERIENCE =
        FurnaceExperience.component("melodic_smelting_plant", 25_600_000);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.melodic_smelting_plant.name", STRUCTURE_ID)
                                                       .saveRevision("melodic-smelting-plant-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .component(EXPERIENCE, FurnaceExperience.CODEC)
                                                       .onEvent(MachineTickEvent.Post.class, CallbackThread.ASYNC, event -> event.machine().components().get(EXPERIENCE).output(event))
                                                       .onEvent(MachineGuiInfoEvent.class, event -> event.machine().components().get(EXPERIENCE).gui(event))
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private MelodicSmeltingPlantMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

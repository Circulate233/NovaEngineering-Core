package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudTransmitterMachine {
    public static final String TITLE = "tile.novaeng_core.dyson_cloud_transmitter.name";
    public static final ResourceLocation POOL_ID = id("dyson_cloud_transmitter/recipes");
    private static final MachineType TYPE = MachineType.builder(id("dyson_cloud_transmitter"), () -> TITLE, id("dyson_cloud_transmitter/structure"))
                                                       .saveRevision("dyson-cloud-transmitter-v1").recipePool(POOL_ID).executionPolicy(ControllerExecutionPolicy.FULL_ASYNC)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(12, 16)).build();

    private DysonCloudTransmitterMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HawkingStellarCollapserMachine {
    public static final ResourceLocation ID = id("star_collapser");
    public static final ResourceLocation STRUCTURE_ID = id("star_collapser/structure");
    public static final ResourceLocation POOL_ID = id("star_collapser/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("star_collapser/network_work"),
            MachineNetworkDevice.DEFAULT,
            NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.star_collapser.name", STRUCTURE_ID)
                                                       .saveRevision("star-collapser-v1")
                                                       .attribute(StandardMachineAttributes.PROCESS_PARALLELISM, 64)
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private HawkingStellarCollapserMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

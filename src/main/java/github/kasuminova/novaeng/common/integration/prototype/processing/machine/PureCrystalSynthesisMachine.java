package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.network.MachineNetworkDevice.DEFAULT;
import static com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements.EMPTY;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PureCrystalSynthesisMachine {
    public static final ResourceLocation ID = id("pure_crystal_synthesis_instrument");
    public static final ResourceLocation STRUCTURE_ID = id("pure_crystal_synthesis_instrument/structure");
    public static final ResourceLocation POOL_ID = id("pure_crystal_synthesis_instrument/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("pure_crystal_synthesis_instrument/network_work"),
            DEFAULT,
            EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.pure_crystal_synthesis_instrument.name", STRUCTURE_ID)
                                                       .saveRevision("pure-crystal-synthesis-instrument-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private PureCrystalSynthesisMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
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
public final class PelotrioRitualMachine {
    public static final ResourceLocation ID = id("pelotrio_ritual");
    public static final ResourceLocation STRUCTURE_ID = id("pelotrio_ritual/structure");
    public static final ResourceLocation POOL_ID = id("pelotrio_ritual/recipes");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_WORK =
        NetworkRecipeWork.component(id("pelotrio_ritual/network_work"),
            MachineNetworkDevice.DEFAULT,
            NetworkWorkRequirements.EMPTY);
    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.pelotrio_ritual.name", STRUCTURE_ID)
                                                       .saveRevision("pelotrio-ritual-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(true)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private PelotrioRitualMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.identity.MachineOwnership;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.requirement.MachineRecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SoulFabricationRitualBuilderMachine {
    public static final ResourceLocation POOL_ID = id("soul_fabrication_ritual_builder/recipes");
    public static final String TITLE = "tile.novaeng_core.soul_fabrication_ritual_builder.name";
    public static final ResourceLocation DRAGON_EGG_RECIPE = id("soul_fabrication_ritual_builder/dragon_egg");

    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK_REQUIREMENTS =
        NetworkRecipeWork.component(id("soul_fabrication_ritual_builder/network_work"),
            MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final ComponentType<MachineInstance, MachineRecipeRequirements> NETWORK_WORK =
        new ComponentType<>(NETWORK_REQUIREMENTS.id(), machine -> {
            var network = NETWORK_REQUIREMENTS.create(machine);
            return recipe -> DRAGON_EGG_RECIPE.equals(recipe.id())
                ? ObjectLists.emptyList() : network.requirementsFor(recipe);
        }, ObjectLists.emptyList(), NETWORK_REQUIREMENTS.dependencies());

    private static final MachineType TYPE = MachineType.builder(id("soul_fabrication_ritual_builder"), () -> TITLE, id("soul_fabrication_ritual_builder/structure"))
                                                       .saveRevision("soul-fabrication-ritual-builder-v1")
                                                       .recipePool(POOL_ID)
                                                       .requiresNetwork(false)
                                                       .component(MachineOwnership.TYPE)
                                                       .component(MachineNetworkDevice.DEFAULT)
                                                       .recreated(NETWORK_WORK)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private SoulFabricationRitualBuilderMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }
}

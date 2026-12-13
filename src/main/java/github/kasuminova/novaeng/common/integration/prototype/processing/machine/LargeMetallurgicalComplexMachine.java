package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class LargeMetallurgicalComplexMachine {
    public static final ResourceLocation ID = id("large_metallurgical_complex");
    public static final ResourceLocation STRUCTURE_ID = id("large_metallurgical_complex/structure");
    public static final ResourceLocation POOL_ID = id("large_metallurgical_complex/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.large_metallurgical_complex.name", STRUCTURE_ID)
                                                       .saveRevision("large-metallurgical-complex-v1")
                                                       .attribute(PROCESS_PARALLELISM, 4)
                                                       .recipePool(POOL_ID)
                                                       .recipePool(id("large_metallurgical_complex/nuclearcraft"))
                                                       .requiresNetwork(false)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private LargeMetallurgicalComplexMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

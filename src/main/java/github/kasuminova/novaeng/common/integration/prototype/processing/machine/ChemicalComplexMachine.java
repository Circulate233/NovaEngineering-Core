package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.MAX_PROCESS_PARALLELISM;
import static com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes.PROCESS_PARALLELISM;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ChemicalComplexMachine {
    public static final ResourceLocation ID = id("chemical_complex");
    public static final ResourceLocation STRUCTURE_ID = id("chemical_complex/structure");
    public static final ResourceLocation POOL_ID = id("chemical_complex/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.chemical_complex.name", STRUCTURE_ID)
                                                       .saveRevision("chemical-complex-v1")
                                                       .attribute(PROCESS_PARALLELISM, 8)
                                                       .attribute(MAX_PROCESS_PARALLELISM, 256)
                                                       .recipePool(POOL_ID)
                                                       .recipePool(id("chemical_complex/nuclearcraft"))
                                                       .requiresNetwork(false)
                                                       .processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private ChemicalComplexMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

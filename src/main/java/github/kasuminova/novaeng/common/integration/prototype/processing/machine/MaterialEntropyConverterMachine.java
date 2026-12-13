package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MaterialEntropyConverterMachine {
    public static final ResourceLocation ID = id("material_entropy_converter");
    public static final ResourceLocation STRUCTURE_ID = id("material_entropy_converter/structure");
    public static final ResourceLocation POOL_ID = id("material_entropy_converter/recipes");

    private static final MachineType TYPE = MachineType.builder(ID, () -> "tile.novaeng_core.material_entropy_converter.name", STRUCTURE_ID)
                                                       .saveRevision("material-entropy-converter-v1")
                                                       .recipePool(POOL_ID)
                                                       .recipePool(id("material_entropy_converter/multiple_inputs"))
                                                       .requiresNetwork(false)
                                                       .crossRecipeProcessing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .build();

    private MaterialEntropyConverterMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static MachineType type() {
        return TYPE;
    }
}

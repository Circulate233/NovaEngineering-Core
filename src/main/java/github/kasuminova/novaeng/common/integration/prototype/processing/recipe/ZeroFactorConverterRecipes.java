package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ZeroFactorConverterMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ZeroFactorConverterRecipes {
    private static final ResourceLocation RESOURCES = id("zero_factor_converter/resources");
    private static final ResourceLocation ENERGY = id("zero_factor_converter/energy");

    private ZeroFactorConverterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("zero_factor_converter/crystalloid_to_uu"), 1)
            .addInput(RESOURCES, fluid("crystalloid", 1))
            .addOutput(RESOURCES, fluid("ic2uu_matter", 10_000))
            .energy(ENERGY, 0, 25_000_000, 0, 0)
            .build());
        register(event, SimpleRecipePool.forRecipes(ZeroFactorConverterMachine.POOL_ID,
            "tile.novaeng_core.zero_factor_converter.name", recipes));
    }
}

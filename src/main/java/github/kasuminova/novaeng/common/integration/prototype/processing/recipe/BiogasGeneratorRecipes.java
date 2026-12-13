package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BiogasGeneratorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BiogasGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("biogas_generator/resources");
    private static final ResourceLocation ENERGY = id("biogas_generator/energy");

    private BiogasGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("biogas_generator/refined_biofuel"), 1000)
            .addInput(RESOURCES, fluid("refined_biofuel", 800))
            .energy(ENERGY, 0, 0, 160_000, 0)
            .build());
        recipes.add(new RecipeBuilder(id("biogas_generator/substrate"), 800)
            .addInput(RESOURCES, item(MekanismItems.Substrate, 0, 48))
            .energy(ENERGY, 0, 0, 50_000, 0)
            .build());
        recipes.add(new RecipeBuilder(id("biogas_generator/biogas"), 200)
            .addInput(RESOURCES, fluid("ic2biogas", 35_000))
            .energy(ENERGY, 0, 0, 114_514, 0)
            .build());
        register(event, SimpleRecipePool.forRecipes(BiogasGeneratorMachine.POOL_ID,
            "tile.novaeng_core.biogas_generator.name", recipes));
    }
}

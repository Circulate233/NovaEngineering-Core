package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.StarburstReactorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import singulariteam.eternalsingularity.item.EternalSingularityItem;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class StarburstReactorRecipes {
    private static final ResourceLocation RESOURCES = id("starburst_reactor/resources");
    private static final ResourceLocation ENERGY = id("starburst_reactor/energy");

    private StarburstReactorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("starburst_reactor/chaos"), 20_000);
        builder.addInput(RESOURCES, fluid("crystalloid", 10_000));
        builder.addInput(RESOURCES, fluid("cryotheum", 360_000));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1));
        builder.energy(ENERGY, 0, 0, 100_000_000_000L, 0);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1));
        builder.randomOutput(id("starburst_reactor/chaos_shards"),
            item(DEFeatures.chaosShard, 0, 1).what(), 100, 1_000);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("starburst_reactor/singularity"), 20_000);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 72_000));
        builder.addInput(RESOURCES, fluid("cryotheum", 360_000));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1));
        builder.energy(ENERGY, 0, 0, 100_000_000_000L, 0);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1));
        builder.randomOutput(id("starburst_reactor/eternal_singularities"),
            item(EternalSingularityItem.instance, 0, 1).what(), 400, 2_000);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("starburst_reactor/antimatter"), 20_000);
        builder.addInput(RESOURCES, fluid("cryotheum", 360_000));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1));
        builder.addInput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 1));
        builder.energy(ENERGY, 0, 0, 100_000_000_000L, 0);
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1));
        builder.randomOutput(id("starburst_reactor/antimatter_pellets"),
            item(MekanismItems.AntimatterPellet, 0, 1).what(), 40, 240);
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(StarburstReactorMachine.POOL_ID, "tile.novaeng_core.starburst_reactor.name", recipes));
    }
}

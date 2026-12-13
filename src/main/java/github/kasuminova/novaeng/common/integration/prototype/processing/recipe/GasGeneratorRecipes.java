package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEBlocks;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.GasGeneratorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.catalysts;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class GasGeneratorRecipes {
    private static final ResourceLocation RESOURCES = id("gas_generator/resources");
    private static final ResourceLocation ENERGY = id("gas_generator/energy");

    private GasGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(new RecipeBuilder(id("gas_generator/water"), 20)
            .addInputPerTick(RESOURCES, fluid("water", 10_000))
            .addOutputPerTick(RESOURCES, fluid("steam", 10_000))
            .energy(ENERGY, 0, 0, 40_000, 0)
            .build());
        recipes.add(new RecipeBuilder(id("gas_generator/infinite_water"), 20)
            .addRequirement(catalysts("gas_generator", new GenericStack(infiniteWater(), 1), item(AEBlocks.IO_PORT.item(), 0, 1)))
            .addOutputPerTick(RESOURCES, fluid("steam", 10_000))
            .energy(ENERGY, 0, 0, 40_000, 0)
            .build());
        register(event, new DefaultRecipePool(GasGeneratorMachine.POOL_ID,
            "tile.novaeng_core.gas_generator.name", recipes));
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEBlocks;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.HeavyWaterPumpMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class HeavyWaterPumpRecipes {
    private HeavyWaterPumpRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var resources = id("beng/resources");
        var energy = id("beng/energy");
        var brine = new RecipeBuilder(id("beng/brine"), 20)
            .energy(energy, 0, 25_000, 0, 0)
            .addInput(resources, fluid("water", 165_000))
            .addOutput(resources, fluid("brine", 16_500)).build();
        var lithium = new RecipeBuilder(id("beng/lithium"), 20)
            .energy(energy, 0, 60_000, 0, 0)
            .addInput(resources, fluid("brine", 16_500))
            .addOutput(resources, fluid("liquidlithium", 1_650)).build();
        register(event, SimpleRecipePool.forRecipes(HeavyWaterPumpMachine.POOL_ID, "tile.novaeng_core.beng.name",
            ObjectArrayList.of(brine, lithium)));
        var infinite = new RecipeBuilder(id("beng/infinite_water"), 20)
            .energy(energy, 0, 25_000, 0, 0)
            .addRequirement(presence("beng/infinite_water", new GenericStack(infiniteWater(), 1), item(AEBlocks.IO_PORT.item(), 0, 1)))
            .addOutput(resources, fluid("brine", 16_500)).build();
        var heavyWater = new RecipeBuilder(id("beng/heavy_water"), 40)
            .energy(energy, 0, 37_500, 0, 0)
            .addRequirement(presence("beng/filter", item(MekanismItems.FilterUpgrade, 0, 1)))
            .addOutput(resources, fluid("heavywater", 1_200)).build();
        register(event, new DefaultRecipePool(id("beng/presence_recipes"), "tile.novaeng_core.beng.name",
            ObjectArrayList.of(infinite, heavyWater)));
    }
}

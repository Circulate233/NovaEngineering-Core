package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SupercriticalPhaseShifterMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SupercriticalPhaseShifterRecipes {
    private static final ResourceLocation RESOURCES = id("supercritical_phase_shifter/resources");
    private static final ResourceLocation ENERGY = id("supercritical_phase_shifter/energy");

    private SupercriticalPhaseShifterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        builder = new RecipeBuilder(id("supercritical_phase_shifter/antimatter"), 400);
        builder.energy(ENERGY, 0, 150000000000L, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 3));
        builder.addOutput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 2));
        recipes.add(builder.build());

        register(event, SimpleRecipePool.forRecipes(SupercriticalPhaseShifterMachine.POOL_ID, "tile.novaeng_core.supercritical_phase_shifter.name", recipes));
    }
}

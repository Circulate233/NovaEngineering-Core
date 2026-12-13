package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BetaEnergyCrystalMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.EnergyCrystalFuelRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BetaEnergyCrystalRecipes {
    private BetaEnergyCrystalRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        String title = "tile.novaeng_core.energy_crystal_2.name";
        var inherited = InheritedRecipePool.create(EnergyCrystalFuelRecipePool.pool(),
            id("energy_crystal_2/energy_crystal"), title,
            builder -> EnergyCrystalFuelRecipePool.adapt(builder, 2, 6.25, 1));
        register(event, new CompositeRecipePool(BetaEnergyCrystalMachine.POOL_ID, title, ObjectLists.singleton(inherited)));
    }
}

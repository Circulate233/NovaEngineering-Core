package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AdvancedEnergyReleaserMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.EnergyCrystalFuelRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AdvancedEnergyReleaserRecipes {
    private AdvancedEnergyReleaserRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        String title = "tile.novaeng_core.advanced_energy_releaser.name";
        var inherited = InheritedRecipePool.create(EnergyCrystalFuelRecipePool.pool(),
            id("advanced_energy_releaser/energy_crystal"), title,
            builder -> EnergyCrystalFuelRecipePool.adapt(builder, 0.02, 15, 0.6));
        register(event, new CompositeRecipePool(AdvancedEnergyReleaserMachine.POOL_ID, title, ObjectLists.singleton(inherited)));
    }
}

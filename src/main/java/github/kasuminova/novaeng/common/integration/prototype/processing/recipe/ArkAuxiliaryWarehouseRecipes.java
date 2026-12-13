package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ArkAuxiliaryWarehouseMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ArkAuxiliaryWarehouseRecipes {
    private static final ResourceLocation ENERGY = id("ark_auxiliary_warehouse/energy");

    private ArkAuxiliaryWarehouseRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("ark_auxiliary_warehouse/energy"), 2_147_483_647);
        builder.energy(ENERGY, 0, 0, 2_500_000_000L, 0);
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(ArkAuxiliaryWarehouseMachine.POOL_ID, "tile.novaeng_core.ark_auxiliary_warehouse.name", recipes));
    }
}

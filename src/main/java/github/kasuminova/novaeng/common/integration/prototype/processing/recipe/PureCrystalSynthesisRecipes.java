package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PureCrystalSynthesisMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PureCrystalSynthesisRecipes {
    private static final ResourceLocation RESOURCES = id("pure_crystal_synthesis_instrument/resources");
    private static final ResourceLocation ENERGY = id("pure_crystal_synthesis_instrument/energy");

    private PureCrystalSynthesisRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("pure_crystal_synthesis_instrument/energycrystal_lv1"), 800);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, item(ModObject.itemMaterial.getItem(), 15, 16));
        builder.addOutput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "plentiful_crystal");

        builder = new RecipeBuilder(id("pure_crystal_synthesis_instrument/energycrystal_lv2"), 3600);
        builder.energy(ENERGY, 0, 150000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(4));
        builder.addOutput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "plentiful_crystal");

        register(event, SimpleRecipePool.forRecipes(PureCrystalSynthesisMachine.POOL_ID, "tile.novaeng_core.pure_crystal_synthesis_instrument.name", recipes));
    }
}

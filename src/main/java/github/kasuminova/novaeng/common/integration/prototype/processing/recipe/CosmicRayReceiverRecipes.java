package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.CosmicRayReceiverMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import morph.avaritia.init.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CosmicRayReceiverRecipes {
    private static final ResourceLocation RESOURCES = id("cosmic_ray_receiver/resources");
    private static final ResourceLocation ENERGY = id("cosmic_ray_receiver/energy");

    private CosmicRayReceiverRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_iron"), 1200);
        ore(builder, RESOURCES, "ingotIron", 24);
        builder.energy(ENERGY, 0, 0, 8000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_enderium"), 1800);
        ore(builder, RESOURCES, "ingotEndSteel", 8);
        builder.energy(ENERGY, 0, 0, 64000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_enderium_1"), 1800);
        ore(builder, RESOURCES, "ingotEnderium", 12);
        builder.energy(ENERGY, 0, 0, 128000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_iridium"), 2400);
        ore(builder, RESOURCES, "ingotIridium", 12);
        builder.energy(ENERGY, 0, 0, 256000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_alloy_endergy_ingot_3"), 4800);
        builder.addInput(RESOURCES, item(ModObject.itemAlloyEndergyIngot.getItem(), 3, 8));
        builder.energy(ENERGY, 0, 0, 512000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_draconic_ingot"), 9600);
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 8));
        builder.energy(ENERGY, 0, 0, 2048000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_eb_material"), 25600);
        builder.addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 1, 1));
        builder.energy(ENERGY, 0, 0, 2048000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_ava_resource_1"), 12800);
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 6));
        builder.energy(ENERGY, 0, 0, 6144000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("cosmic_ray_receiver/crr_ava_resource_4"), 25600);
        builder.addInput(RESOURCES, item(ModItems.resource, 4, 8));
        builder.energy(ENERGY, 0, 0, 6144000, 0);
        recipe = builder.build();
        recipes.add(recipe);

        register(event, SimpleRecipePool.forRecipes(CosmicRayReceiverMachine.POOL_ID, "tile.novaeng_core.cosmic_ray_receiver.name", recipes));
    }
}

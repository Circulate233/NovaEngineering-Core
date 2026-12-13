package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import cofh.redstonearsenal.init.RABlocks;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.CompositeNeutronReplicationCompressorMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import morph.avaritia.init.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thundr.redstonerepository.init.RedstoneRepositoryBlocks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CompositeNeutronReplicationCompressorRecipes {
    private static final ResourceLocation RESOURCES = id("cnrc/resources");
    private static final ResourceLocation ENERGY = id("cnrc/energy");

    private CompositeNeutronReplicationCompressorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("cnrc/tin_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/tin_model", RegistryPackItems.DATA_MODEL_TIN.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 6, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/tin_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/tin_model", RegistryPackItems.DATA_MODEL_TIN.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 6, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/iron_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/iron_model", RegistryPackItems.DATA_MODEL_IRON.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 0, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/iron_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/iron_model", RegistryPackItems.DATA_MODEL_IRON.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 0, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/copper_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/copper_model", RegistryPackItems.DATA_MODEL_COPPER.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 5, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/copper_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/copper_model", RegistryPackItems.DATA_MODEL_COPPER.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 5, 6));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/lapis_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/lapis_model", RegistryPackItems.DATA_MODEL_LAPIS.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 2, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/lapis_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/lapis_model", RegistryPackItems.DATA_MODEL_LAPIS.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 2, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/redstone_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/redstone_model", RegistryPackItems.DATA_MODEL_REDSTONE.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 3, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/redstone_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/redstone_model", RegistryPackItems.DATA_MODEL_REDSTONE.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 3, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/gold_sudam"), 400);
        builder.energy(ENERGY, 0, 12000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gold_model", RegistryPackItems.DATA_MODEL_GOLD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 2));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 1, 7));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/gold_crystalloid"), 800);
        builder.energy(ENERGY, 0, 4000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gold_model", RegistryPackItems.DATA_MODEL_GOLD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 12));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 1, 7));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 200);

        builder = new RecipeBuilder(id("cnrc/lead_sudam"), 400);
        builder.energy(ENERGY, 0, 12000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/lead_model", RegistryPackItems.DATA_MODEL_LEAD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 2));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 7, 7));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/lead_crystalloid"), 800);
        builder.energy(ENERGY, 0, 4000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/lead_model", RegistryPackItems.DATA_MODEL_LEAD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 12));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 7, 7));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 200);

        builder = new RecipeBuilder(id("cnrc/nickel_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/nickel_model", RegistryPackItems.DATA_MODEL_NICKEL.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 9, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/nickel_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/nickel_model", RegistryPackItems.DATA_MODEL_NICKEL.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 9, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/quartz_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/quartz_model", RegistryPackItems.DATA_MODEL_QUARTZ.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 4, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/quartz_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/quartz_model", RegistryPackItems.DATA_MODEL_QUARTZ.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 4, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/silver_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/silver_model", RegistryPackItems.DATA_MODEL_SILVER.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 8, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/silver_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/silver_model", RegistryPackItems.DATA_MODEL_SILVER.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 8, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/electrum_flux_sudam"), 400);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/electrum_flux_model", RegistryPackItems.DATA_MODEL_ELECTRUM_FLUX.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 1));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 12, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50);

        builder = new RecipeBuilder(id("cnrc/electrum_flux_crystalloid"), 800);
        builder.energy(ENERGY, 0, 2000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/electrum_flux_model", RegistryPackItems.DATA_MODEL_ELECTRUM_FLUX.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 6));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 12, 4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100);

        builder = new RecipeBuilder(id("cnrc/crystal_flux_sudam"), 400);
        builder.energy(ENERGY, 0, 18000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/crystal_flux_model", RegistryPackItems.DATA_MODEL_CRYSTAL_FLUX.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 3));
        builder.addOutput(RESOURCES, item(RABlocks.blockStorage, 1, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 150);

        builder = new RecipeBuilder(id("cnrc/crystal_flux_crystalloid"), 800);
        builder.energy(ENERGY, 0, 6000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/crystal_flux_model", RegistryPackItems.DATA_MODEL_CRYSTAL_FLUX.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 18));
        builder.addOutput(RESOURCES, item(RABlocks.blockStorage, 1, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 300);

        builder = new RecipeBuilder(id("cnrc/diamond_sudam"), 400);
        builder.energy(ENERGY, 0, 1050000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/diamond_model", RegistryPackItems.DATA_MODEL_DIAMOND.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 175));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 10, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 8750);

        builder = new RecipeBuilder(id("cnrc/diamond_crystalloid"), 800);
        builder.energy(ENERGY, 0, 350000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/diamond_model", RegistryPackItems.DATA_MODEL_DIAMOND.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 1050));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 10, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 17500);

        builder = new RecipeBuilder(id("cnrc/iridium_sudam"), 400);
        builder.energy(ENERGY, 0, 1290000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/iridium_model", RegistryPackItems.DATA_MODEL_IRIDIUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 215));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 14, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 10750);

        builder = new RecipeBuilder(id("cnrc/iridium_crystalloid"), 800);
        builder.energy(ENERGY, 0, 430000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/iridium_model", RegistryPackItems.DATA_MODEL_IRIDIUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 1290));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 14, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 21500);

        builder = new RecipeBuilder(id("cnrc/platinum_sudam"), 400);
        builder.energy(ENERGY, 0, 570000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/platinum_model", RegistryPackItems.DATA_MODEL_PLATINUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 95));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 13, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 4750);

        builder = new RecipeBuilder(id("cnrc/platinum_crystalloid"), 800);
        builder.energy(ENERGY, 0, 190000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/platinum_model", RegistryPackItems.DATA_MODEL_PLATINUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 570));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 13, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 9500);

        builder = new RecipeBuilder(id("cnrc/emerald_sudam"), 400);
        builder.energy(ENERGY, 0, 1650000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/emerald_model", RegistryPackItems.DATA_MODEL_EMERALD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 275));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 11, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 13750);

        builder = new RecipeBuilder(id("cnrc/emerald_crystalloid"), 800);
        builder.energy(ENERGY, 0, 550000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/emerald_model", RegistryPackItems.DATA_MODEL_EMERALD.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 1650));
        builder.addOutput(RESOURCES, item(ModItems.singularity, 11, 3));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 27500);

        builder = new RecipeBuilder(id("cnrc/gelid_enderium_sudam"), 400);
        builder.energy(ENERGY, 0, 270000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gelid_enderium_model", RegistryPackItems.DATA_MODEL_GELID_ENDERIUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 45));
        builder.addOutput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 0, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2250);

        builder = new RecipeBuilder(id("cnrc/gelid_enderium_crystalloid"), 800);
        builder.energy(ENERGY, 0, 90000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gelid_enderium_model", RegistryPackItems.DATA_MODEL_GELID_ENDERIUM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 270));
        builder.addOutput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 0, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 4500);

        builder = new RecipeBuilder(id("cnrc/gelid_gem_sudam"), 400);
        builder.energy(ENERGY, 0, 210000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gelid_gem_model", RegistryPackItems.DATA_MODEL_GELID_GEM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 35));
        builder.addOutput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 1, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 1750);

        builder = new RecipeBuilder(id("cnrc/gelid_gem_crystalloid"), 800);
        builder.energy(ENERGY, 0, 70000000, 0, 0);
        builder.maxConcurrentThreads(1);
        builder.addRequirement(presence("cnrc/gelid_gem_model", RegistryPackItems.DATA_MODEL_GELID_GEM.genericStack(1)));
        builder.addInput(RESOURCES, fluid("crystalloid", 210));
        builder.addOutput(RESOURCES, item(RedstoneRepositoryBlocks.blockStorage, 1, 64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 3500);

        register(event, SimpleRecipePool.forRecipes(CompositeNeutronReplicationCompressorMachine.POOL_ID, "tile.novaeng_core.cnrc.name", recipes));
    }
}

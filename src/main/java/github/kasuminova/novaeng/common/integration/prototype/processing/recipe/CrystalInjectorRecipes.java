package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.CrystalInjectorMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mekanism.common.MekanismItems;
import morph.avaritia.init.ModItems;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class CrystalInjectorRecipes {
    private static final ResourceLocation RESOURCES = id("crystal_injector/resources");
    private static final ResourceLocation ENERGY = id("crystal_injector/energy");

    private CrystalInjectorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_v1"), 300);
        builder.energy(ENERGY, 0, 256000, 0, 0);
        builder.addInput(RESOURCES, fluid("pyrotheum", 10000));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V1.genericStack(1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustEnergetic", 48),
            oreGroup("powderMana", 16),
            oreGroup("nuggetCosmicNeutronium", 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_v2"), 600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, fluid("plasma", 15000));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V2.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "tokmak_reactor");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_v3"), 1200);
        builder.energy(ENERGY, 0, 4096000, 0, 0);
        builder.addInput(RESOURCES, fluid("draconic_metal", 2160));
        builder.addInput(RESOURCES, fluid("chaotic_metal", 72));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V3.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_crystal");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_v4"), 2400);
        builder.energy(ENERGY, 0, 16384000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 10000));
        builder.addInput(RESOURCES, item(ModItems.resource, 5, 8));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_depleted_v1"), 150);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V1.genericStack(1));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("crystal_injector/chance_0"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(oreOutput("dustEnergetic", 8)), false, new ResourceChance(15.0, null), null)));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "crystal_injector");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_depleted_v2"), 300);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V2.genericStack(1));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("crystal_injector/chance_0"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(fluid("unsteady_plasma", 10000)), false, new ResourceChance(25.0, null), null)));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("crystal_injector/chance_1"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(fluid("unsteady_plasma", 5000)), false, new ResourceChance(10.0, null), null)));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "tokmak_reactor");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_depleted_v3"), 450);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V3.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V3.genericStack(1));
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("crystal_injector/chance_0"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(fluid("chaotic_metal", 144)), false, new ResourceChance(25.0, null), null)));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "energy_crystal");

        builder = new RecipeBuilder(id("crystal_injector/energized_fuel_depleted_v4"), 600);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_DEPLETED_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENERGIZED_FUEL_CONTAINER_V4.genericStack(1));
        builder.addOutput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");

        builder = new RecipeBuilder(id("crystal_injector/mana_crystal_v1"), 300);
        builder.energy(ENERGY, 0, 102400, 0, 0);
        builder.addInput(RESOURCES, mana(250_000));
        builder.addInput(RESOURCES, item(WizardryItems.magic_crystal, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/mana_crystal_v2"), 600);
        builder.energy(ENERGY, 0, 409600, 0, 0);
        builder.addInput(RESOURCES, mana(1_000_000));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_1.genericStack(1));
        ore(builder, RESOURCES, "elvenDragonstone", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/mana_crystal_v3"), 1200);
        builder.energy(ENERGY, 0, 1638400, 0, 0);
        builder.addInput(RESOURCES, mana(4_000_000));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_2.genericStack(1));
        ore(builder, RESOURCES, "eternalLifeEssence", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/uu_crystal_v1"), 150);
        builder.energy(ENERGY, 0, 204800, 0, 0);
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 20000));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.UU_CRYSTAL_1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/uu_crystal_v2"), 450);
        builder.energy(ENERGY, 0, 819200, 0, 0);
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 300000));
        builder.addInput(RESOURCES, RegistryPackItems.UU_CRYSTAL_1.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.UU_CRYSTAL_2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/uu_crystal_v3"), 1300);
        builder.energy(ENERGY, 0, 3276800, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 800));
        builder.addInput(RESOURCES, RegistryPackItems.UU_CRYSTAL_2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.UU_CRYSTAL_3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/crystal_rgp"), 2400);
        builder.energy(ENERGY, 0, 160000000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 288000));
        builder.addInput(RESOURCES, mana(1_000_000));
        dynamicInputs(builder, RESOURCES,
            oreGroup("gemCrystalRed", 6),
            oreGroup("gemCrystalGreen", 6),
            oreGroup("gemCrystalPurple", 6));
        builder.addOutput(RESOURCES, RegistryExtended.GEM_CRYSTAL_RGP.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("crystal_injector/fwzzz"), 20);
        builder.addInput(RESOURCES, RegistryPackItems.LJGZ.genericStack(1400000));
        builder.addOutput(RESOURCES, item(MekanismItems.AntimatterPellet, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        register(event, new DefaultRecipePool(CrystalInjectorMachine.POOL_ID, "tile.novaeng_core.crystal_injector.name", recipes));
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AtomicReconstructorMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import morph.avaritia.init.ModItems;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.orePresence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AtomicReconstructorRecipes {
    private static final ResourceLocation RESOURCES = id("atomic_reconstructor/resources");
    private static final ResourceLocation ENERGY = id("atomic_reconstructor/energy");

    private AtomicReconstructorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("atomic_reconstructor/field_generator_v4"), 600);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(2));
        ore(builder, RESOURCES, "circuitArk", 2);
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V5.genericStack(4));
        builder.addInput(RESOURCES, item(DEFeatures.chaoticCore, 0, 2));
        builder.addInput(RESOURCES, item(ModTweaks.enhancementCrystal, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 5000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/industrial_circuit_v4"), 600);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitArk", 4),
            oreGroup("ingotInfinity", 2),
            oreGroup("plateChaoticMetal", 2));
        builder.addInput(RESOURCES, item(ModTweaks.enhancementCrystal, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 1500.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/sensor_v5"), 600);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitArk", 1),
            oreGroup("stickWillowalloy", 2),
            oreGroup("ingotInfinity", 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(1));
        builder.addInput(RESOURCES, item(WizardryItems.astral_diamond, 0, 1));
        builder.addInput(RESOURCES, item(ETRItems.AETHIUM_CRYSTAL, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.SENSOR_V5.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2500.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/electric_motor_v5"), 600);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V5.genericStack(2));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateChaoticMetal", 2),
            oreGroup("ingotInfinity", 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V5.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/robot_arm_v5"), 600);
        builder.energy(ENERGY, 0, 50000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V5.genericStack(2));
        ore(builder, RESOURCES, "ingotInfinity", 1);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ROBOT_ARM_V5.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2250.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arkforcefieldcontrolblock"), 600);
        builder.energy(ENERGY, 0, 100000000, 0, 0);
        ore(builder, RESOURCES, "ingotArk", 8);
        builder.addInput(RESOURCES, item(RegistryPackBlocks.ARKMACHINEBLOCK, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V5.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V4.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V5.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_WIRE.genericStack(18));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.ARKFORCEFIELDCONTROLBLOCK, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2750.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/ark_circuit"), 1800);
        builder.energy(ENERGY, 0, 75000000, 0, 0);
        builder.addInput(RESOURCES, item(ModItems.resource, 5, 1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(8));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotArk", 2),
            oreGroup("ingotAlloyT2", 1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 2));
        builder.addOutput(RESOURCES, RegistryExtended.CIRCUIT_ARK.genericStack(8));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 5000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_ultimate_stew"), 600);
        builder.energy(ENERGY, 0, 100000000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 20));
        builder.addRequirement(presence("atomic_reconstructor/presence_3", item(ModItems.ultimate_stew, 0, 1)));
        builder.addOutput(RESOURCES, item(ModItems.ultimate_stew, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 250.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_endest_pearl"), 10);
        builder.energy(ENERGY, 0, 175000000, 0, 0);
        builder.addInput(RESOURCES, item(Items.NETHER_STAR, 0, 1));
        builder.addInput(RESOURCES, item(Items.ENDER_EYE, 0, 1));
        builder.addOutput(RESOURCES, item(ModItems.endest_pearl, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_ark_ingot_stellar"), 3000);
        builder.energy(ENERGY, 0, 45000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotStellarAlloy", 1),
            oreGroup("ingotAdamant", 1),
            oreGroup("ingotChaoticMetal", 1),
            oreGroup("ingotTerraAlloy", 1),
            oreGroup("ingotInfinity", 1));
        builder.addOutput(RESOURCES, RegistryExtended.INGOT_ARK.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_ark_ingot_gelid_enderium"), 3000);
        builder.energy(ENERGY, 0, 45000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotGelidEnderium", 1),
            oreGroup("ingotAdamant", 1),
            oreGroup("ingotChaoticMetal", 1),
            oreGroup("ingotTerraAlloy", 1),
            oreGroup("ingotInfinity", 1));
        builder.addOutput(RESOURCES, RegistryExtended.INGOT_ARK.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_ark_ingot_bound"), 3000);
        builder.energy(ENERGY, 0, 45000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotBoundMetal", 2),
            oreGroup("ingotAdamant", 1),
            oreGroup("ingotChaoticMetal", 1),
            oreGroup("ingotTerraAlloy", 1),
            oreGroup("ingotInfinity", 1));
        builder.addOutput(RESOURCES, RegistryExtended.INGOT_ARK.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_ark_ingot_sentient"), 3000);
        builder.energy(ENERGY, 0, 45000000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotSentientMetal", 2),
            oreGroup("ingotAdamant", 1),
            oreGroup("ingotChaoticMetal", 1),
            oreGroup("ingotTerraAlloy", 1),
            oreGroup("ingotInfinity", 1));
        builder.addOutput(RESOURCES, RegistryExtended.INGOT_ARK.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/arc_exotic_crystal"), 300);
        builder.energy(ENERGY, 0, 250000000, 0, 0);
        builder.addRequirement(orePresence("atomic_reconstructor/presence_gemcrystalred", "gemCrystalRed", 1));
        builder.addRequirement(chancedOutput(id("atomic_reconstructor/chance_0"),
            RegistryPackItems.CRYSTALPURPLE.genericStack(1), 5));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 750.0);

        builder = new RecipeBuilder(id("atomic_reconstructor/tfyV3_plus"), 1920);
        builder.energy(ENERGY, 0, 24000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.KJCL.genericStack(128));
        builder.addInput(RESOURCES, RegistryExtended.INGOT_ARK.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.TYF2.genericStack(2));
        builder.addOutput(RESOURCES, RegistryPackItems.TYF3.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere_v3");
        compute(event, recipe, 5000.0);

        register(event, new DefaultRecipePool(AtomicReconstructorMachine.POOL_ID, "tile.novaeng_core.atomic_reconstructor.name", recipes));
    }

}

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.AEItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.glodblock.github.dmeblood.common.Registry;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.endergy.init.EndergyObject;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PrecisionAssemblerMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.InheritedRecipePool;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryCoreItems;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import ic2.core.ref.BlockName;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import mekanism.common.MekanismItems;
import mekanism.generators.common.GeneratorsBlocks;
import mekanism.multiblockmachine.common.registries.MultiblockMachineItems;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import slimeknights.tconstruct.world.TinkerWorld;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.chancedOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

public final class PrecisionAssemblerRecipes {
    private static final ResourceLocation RESOURCES = id("precision_assembler/resources");
    private static final ResourceLocation ENERGY = id("precision_assembler/energy");
    private static final ResourceLocation INHERITED = id("precision_assembler/recipes/inherited/board");

    private PrecisionAssemblerRecipes() {
    }

    static ResourceLocation inheritedRecipeId(ResourceLocation source) {
        return id(INHERITED.getPath() + "/" + source.getNamespace() + "/" + source.getPath());
    }

    static void registerRecipes(RecipeRegistrationEvent event, RecipePool boardRecipes) {
        var children = new ObjectArrayList<RecipePool>(2);
        children.add(new DefaultRecipePool(id("precision_assembler/recipes/own"), PrecisionAssemblerMachine.TITLE, ownRecipes(event)));
        children.add(InheritedRecipePool.create(boardRecipes, INHERITED, PrecisionAssemblerMachine.TITLE,
            PrecisionAssemblerRecipes::adaptBoard));
        register(event, new CompositeRecipePool(PrecisionAssemblerMachine.POOL_ID, PrecisionAssemblerMachine.TITLE, children));
    }

    private static void adaptBoard(RecipeBuilder builder) {
        builder.durationTicks(Math.max(1, builder.durationTicks() / 2));
        for (var requirement : builder.requirements()) {
            if (requirement.type() != RecipeRequirements.ENERGY) continue;
            var energy = (EnergyRequirement) requirement.payload();
            builder.energy(requirement.id(), energy.input(), energy.inputPerTick() * 2, energy.outputPerTick(), energy.output());
        }
    }

    private static ObjectList<MachineRecipe> ownRecipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("precision_assembler/field_generator_v1"), 400);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitUltimate", 1),
            oreGroup("netherStar", 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V2.genericStack(2));
        builder.addOutput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "field_generator_v1");
        compute(event, recipe, 10.0);

        builder = new RecipeBuilder(id("precision_assembler/industrial_circuit_v2"), 800);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitUltimate", 4),
            oreGroup("ingotEnergium", 2),
            oreGroup("plateWillowalloy", 2));
        builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 4.0);

        builder = new RecipeBuilder(id("precision_assembler/sensor_v2"), 400);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        ore(builder, RESOURCES, "stickWillowalloy", 2);
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 2));
        builder.addInput(RESOURCES, item(ETRItems.ERODIUM_CRYSTAL, 0, 2));
        builder.addOutput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 6.0);

        builder = new RecipeBuilder(id("precision_assembler/sensor_v3"), 400);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        ore(builder, RESOURCES, "stickWillowalloy", 2);
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 2));
        builder.addInput(RESOURCES, item(EnderUtilitiesItems.ENDER_PART, 12, 1));
        builder.addInput(RESOURCES, item(ETRItems.KYRONITE_CRYSTAL, 0, 4));
        builder.addOutput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 30.0);

        builder = new RecipeBuilder(id("precision_assembler/electric_motor_v3"), 400);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        ore(builder, RESOURCES, "ingotWillowalloy", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 15.0);

        builder = new RecipeBuilder(id("precision_assembler/robot_arm_v3"), 400);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V3.genericStack(2));
        ore(builder, RESOURCES, "stickWillowalloy", 2);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 20.0);

        builder = new RecipeBuilder(id("precision_assembler/engineering_battery_v3"), 400);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorMelodic.getItem(), 0, 8));
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 20.0);

        builder = new RecipeBuilder(id("precision_assembler/stellar_alloy_wire"), 40);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        ore(builder, RESOURCES, "plateStellarAlloy", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.STELLAR_ALLOY_WIRE.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/infinity_wire"), 80);
        builder.energy(ENERGY, 0, 4_096_000, 0, 0);
        ore(builder, RESOURCES, "plateInfinity", 1);
        builder.addOutput(RESOURCES, RegistryPackItems.INFINITY_WIRE.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");

        builder = new RecipeBuilder(id("precision_assembler/neutron_coil_discs"), 200);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        dynamicInputs(builder, RESOURCES,
            oreGroup("gearCosmicNeutronium", 2),
            oreGroup("plateCosmicNeutronium", 4),
            oreGroup("itemInfinityRod", 4));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.NEUTRON_COIL_DISCS, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/crystalmatrixforcefieldcontrolblock"), 400);
        builder.energy(ENERGY, 0, 768_000, 0, 0);
        ore(builder, RESOURCES, "blockCrystalMatrix", 1);
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 0, 4));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.CRYSTALMATRIXFORCEFIELDCONTROLBLOCK, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/neutronforcefieldcontrolblock"), 400);
        builder.energy(ENERGY, 0, 768_000, 0, 0);
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 12));
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V2.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 0, 4));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.NEUTRONFORCEFIELDCONTROLBLOCK, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/general_data_card"), 400);
        builder.energy(ENERGY, 0, 64_000, 0, 0);
        ore(builder, RESOURCES, "circuitElite", 8);
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 4));
        builder.addInput(RESOURCES, item(ModItems.resource, 1, 4));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 8));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 8));
        builder.addOutput(RESOURCES, RegistryPackItems.GENERAL_DATA_CARD.genericStack(12));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 25.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_card"), 60);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 5));
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 72));
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.DATA_MODEL_CARD.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_zombie"), 600);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Items.ROTTEN_FLESH, 0, 16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("cropCarrot", 64),
            oreGroup("cropPotato", 64),
            oreGroup("ingotIron", 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("zombie").getItem(), 0, 1), 50));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_skeleton"), 600);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        ore(builder, RESOURCES, "bone", 64);
        builder.addInput(RESOURCES, item(Items.ARROW, 0, 64));
        builder.addInput(RESOURCES, item(Items.SKULL, 0, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("skeleton").getItem(), 0, 1), 50));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_creeper"), 900);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        ore(builder, RESOURCES, "gunpowder", 64);
        builder.addInput(RESOURCES, item(Items.SKULL, 4, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("creeper").getItem(), 0, 1), 40));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 75.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_spider"), 600);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Items.SPIDER_EYE, 0, 64));
        ore(builder, RESOURCES, "string", 64);
        builder.addInput(RESOURCES, item(Blocks.WEB, 0, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("spider").getItem(), 0, 1), 50));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 75.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_slime"), 900);
        builder.energy(ENERGY, 0, 128_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        ore(builder, RESOURCES, "slimeballGreen", 64);
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("slime").getItem(), 0, 1), 40));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 150.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_glitch"), 1200);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_GLITCH_HEART, 0, 16));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("glitch").getItem(), 0, 1), 30));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 300.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_witch"), 1200);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("listAllsugar", 64),
            oreGroup("dustGlowstone", 64),
            oreGroup("dustRedstone", 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("witch").getItem(), 0, 1), 30));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 200.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_blaze"), 1200);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("itemBlazeRod", 64),
            oreGroup("dustSulfur", 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("blaze").getItem(), 0, 1), 30));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 300.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_ghast"), 1500);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("itemGhastTear", 64),
            oreGroup("gunpowder", 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("ghast").getItem(), 0, 1), 20));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 400.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_wither_skeleton"), 1500);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Items.SKULL, 1, 64));
        ore(builder, RESOURCES, "itemCoal", 64);
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("wither_skeleton").getItem(), 0, 1), 20));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 800.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_enderman"), 1200);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Items.ENDER_PEARL, 0, 16));
        builder.addInput(RESOURCES, item(Items.END_CRYSTAL, 0, 64));
        builder.addInput(RESOURCES, item(ModObject.blockEndermanSkull.getBlock(), 0, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("enderman").getItem(), 0, 1), 30));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 600.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_shulker"), 1500);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Items.SHULKER_SHELL, 0, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("shulker").getItem(), 0, 1), 20));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 800.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_guardian"), 1200);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("shardPrismarine", 64),
            oreGroup("dustPrismarine", 64));
        builder.addInput(RESOURCES, item(Items.FISH, 0, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("guardian").getItem(), 0, 1), 30));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 700.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_thermal_elemental"), 1500);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("rodBlizz", 64),
            oreGroup("rodBasalz", 64),
            oreGroup("rodBlitz", 64),
            oreGroup("dustObsidian", 64),
            oreGroup("dustNiter", 64));
        builder.addInput(RESOURCES, item(Items.SNOWBALL, 0, 16));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("thermal_elemental").getItem(), 0, 1), 20));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 700.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_tinker_slime"), 1500);
        builder.energy(ENERGY, 0, 512_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("slimeballBlue", 64),
            oreGroup("slimeballPurple", 64),
            oreGroup("slimeballMagma", 64));
        builder.addInput(RESOURCES, item(TinkerWorld.slimeSapling, 0, 64));
        builder.addInput(RESOURCES, item(TinkerWorld.slimeSapling, 1, 64));
        builder.addInput(RESOURCES, item(TinkerWorld.slimeSapling, 2, 64));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), item(DMLRegistry.getDataModel("tinker_slime").getItem(), 0, 1), 20));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 600.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_wither"), 1800);
        builder.energy(ENERGY, 0, 1_024_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        ore(builder, RESOURCES, "netherStar", 64);
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), taggedItem(DMLRegistry.getDataModel("wither").getItem(), 0, 1, tag -> tag.setInteger("tier", 0)), 10));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("precision_assembler/data_model_dragon"), 1800);
        builder.energy(ENERGY, 0, 1_024_000, 0, 0);
        builder.addInput(RESOURCES, item(DMLRegistry.ITEM_DATA_MODEL_BLANK, 0, 1));
        builder.addInput(RESOURCES, item(Blocks.DRAGON_EGG, 0, 16));
        builder.addInput(RESOURCES, item(DEFeatures.draconiumDust, 0, 32));
        builder.addInput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        builder.addRequirement(chancedOutput(id("precision_assembler/chance"), taggedItem(DMLRegistry.getDataModel("dragon").getItem(), 0, 1, tag -> tag.setInteger("tier", 0)), 10));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 3000.0);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("precision_assembler/ltzzhc"), 1);
            builder.energy(ENERGY, 0, 80_000_000, 0, 0);
            builder.addInput(RESOURCES, item("super_solar_panels:machines", 10, 1));
            builder.addOutput(RESOURCES, fluid("neutron", 1));
            recipe = add(builder, line("novaeng.precision_assembler.jei.machine_consumed")).build();
            recipes.add(recipe);
        }

        builder = new RecipeBuilder(id("precision_assembler/uuwzhc"), 1);
        builder.energy(ENERGY, 0, 4_000_000, 0, 0);
        builder.addInput(RESOURCES, item(BlockName.te.getInstance(), 61, 1));
        builder.addOutput(RESOURCES, fluid("ic2uu_matter", 1));
        recipe = add(builder, line("novaeng.precision_assembler.jei.machine_consumed")).build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/xcsj"), 100);
        builder.energy(ENERGY, 0, 1_000_000, 0, 0);
        builder.addInput(RESOURCES, item(MekanismItems.TierInstaller, 3, 4));
        builder.addInput(RESOURCES, item(MekanismItems.AtomicAlloy, 0, 128));
        builder.addInput(RESOURCES, item(MekanismItems.ModuleBase, 0, 2));
        builder.addInput(RESOURCES, item(MekanismItems.EnergyTablet, 0, 4));
        ore(builder, RESOURCES, "ingotSteel", 256);
        builder.addOutput(RESOURCES, item(MultiblockMachineItems.ThreadUpgrade, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/mekanismgenerators_generator"), 1200);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V1.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V3.genericStack(24));
        builder.addOutput(RESOURCES, item(GeneratorsBlocks.Generator, 8, 1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("precision_assembler/digital_will_injector"), 600);
        builder.energy(ENERGY, 0, 102_400, 0, 0);
        builder.addInput(RESOURCES, item(PackMachineItems.SOUL_FABRICATION_RITUAL_BUILDER_CONTROLLER, 0, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_GEM, 4, 1));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.SENTIENT_SWORD, 0, 1));
        builder.addInput(RESOURCES, item(DMLRegistry.BLOCK_MACHINE_CASING, 0, 4));
        builder.addInput(RESOURCES, item(RegistrarBloodMagicItems.SOUL_SNARE, 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(16));
        builder.addOutput(RESOURCES, item(Registry.blockDigitalWillInjectorItem, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "emo");

        builder = new RecipeBuilder(id("precision_assembler/ecalculator_cell_1024m"), 600);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.parallelismSelection(RecipeParallelismSelection.fixed(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(4));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(8));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 2, 2));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 8));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 32));
        dynamicInputs(builder, RESOURCES,
            oreGroup("gemBoronNitride", 64),
            oreGroup("gemBoronNitride", 64));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 16));
        builder.addOutput(RESOURCES, RegistryCoreItems.ECALCULATOR_CELL_1024M.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l6");
        compute(event, recipe, 30.0);

        builder = new RecipeBuilder(id("precision_assembler/estorage_cell_64m"), 600);
        builder.energy(ENERGY, 0, 256_000, 0, 0);
        builder.parallelismSelection(RecipeParallelismSelection.fixed(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T2.genericStack(2));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T2.genericStack(4));
        dynamicInputs(builder, RESOURCES,
            oreGroup("dustRedstone", 32),
            oreGroup("gemBoronNitride", 64),
            oreGroup("gemBoronNitride", 64));
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 16));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 8));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 8));
        builder.addInput(RESOURCES, item(AEItems.CERTUS_QUARTZ_CRYSTAL.item(), 0, 16));
        builder.addOutput(RESOURCES, RegistryCoreItems.ESTORAGE_CELL_64M.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l6");
        compute(event, recipe, 20.0);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_crafting_injector"), 200);
        builder.energy(ENERGY, 0, 115_200, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 1);
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotDraconium", 2),
            oreGroup("gearWillowalloy", 2),
            oreGroup("ingotElvenElementium", 1),
            oreGroup("ingotVibrantAlloy", 2),
            oreGroup("ingotPsiAlloy", 1),
            oreGroup("ingotGelidEnderium", 2),
            oreGroup("blockDiamond", 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicCore, 0, 1));
        builder.addInput(RESOURCES, item(AEBlocks.SMOOTH_SKY_STONE_BLOCK.block(), 0, 6));
        builder.addOutput(RESOURCES, item(DEFeatures.craftingInjector, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_energy_crystal_2"), 200);
        builder.energy(ENERGY, 0, 115_200, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 1);
        builder.addInput(RESOURCES, item(DEFeatures.energyCrystal, 1, 4));
        ore(builder, RESOURCES, "gemDiamond", 4);
        builder.addInput(RESOURCES, item(DEFeatures.wyvernEnergyCore, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.wyvernCore, 0, 1));
        builder.addOutput(RESOURCES, item(DEFeatures.energyCrystal, 2, 4));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_reactor_core"), 200);
        builder.energy(ENERGY, 0, 44_800_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 2);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.draconiumIngot, 0, 3));
        builder.addOutput(RESOURCES, item(DEFeatures.reactorCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_reactor_component"), 200);
        builder.energy(ENERGY, 0, 12_800_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 2);
        builder.addInput(RESOURCES, item(DEFeatures.reactorPart, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.reactorPart, 4, 1));
        builder.addInput(RESOURCES, item(DEFeatures.reactorPart, 3, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaoticCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 4));
        builder.addOutput(RESOURCES, item(DEFeatures.reactorComponent, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_reactor_component_1"), 200);
        builder.energy(ENERGY, 0, 16_000_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 2);
        builder.addInput(RESOURCES, item(DEFeatures.wyvernCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.reactorPart, 1, 4));
        builder.addInput(RESOURCES, item(DEFeatures.draconiumIngot, 0, 4));
        builder.addInput(RESOURCES, item(Items.IRON_INGOT, 0, 2));
        builder.addOutput(RESOURCES, item(DEFeatures.reactorComponent, 1, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_draconium_chest"), 200);
        builder.energy(ENERGY, 0, 2_000_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 1);
        builder.addInput(RESOURCES, item(Blocks.CHEST, 0, 1));
        builder.addInput(RESOURCES, item(Blocks.FURNACE, 0, 5));
        ore(builder, RESOURCES, "workbench", 2);
        builder.addInput(RESOURCES, item(DEFeatures.draconicCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.draconiumBlock, 0, 1));
        builder.addOutput(RESOURCES, item(DEFeatures.draconiumChest, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_awakened_core"), 200);
        builder.energy(ENERGY, 0, 900_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 1);
        builder.addInput(RESOURCES, item(Items.NETHER_STAR, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.wyvernCore, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 5));
        builder.addOutput(RESOURCES, item(DEFeatures.awakenedCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicevolution_chaotic_core"), 200);
        builder.energy(ENERGY, 0, 80_000_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 1);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.awakenedCore, 0, 4));
        builder.addInput(RESOURCES, item(DEFeatures.draconicIngot, 0, 4));
        builder.addOutput(RESOURCES, item(DEFeatures.chaoticCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicadditions_chaos_stabilizer_core"), 200);
        builder.energy(ENERGY, 0, 500_000_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 2);
        builder.addInput(RESOURCES, item(DEFeatures.reactorCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 1, 2));
        builder.addInput(RESOURCES, item(DEFeatures.infusedObsidian, 0, 2));
        builder.addOutput(RESOURCES, item(DAFeatures.chaosStabilizerCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);

        builder = new RecipeBuilder(id("precision_assembler/draconicadditions_chaotic_energy_core"), 200);
        builder.energy(ENERGY, 0, 800_000_000, 0, 0);
        PrecisionAssemblerMachine.requireUpgrade(builder, 2);
        builder.addInput(RESOURCES, item(DEFeatures.draconicEnergyCore, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 1, 4));
        ore(builder, RESOURCES, "blockRedstone", 4);
        builder.addOutput(RESOURCES, item(DAFeatures.chaoticEnergyCore, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        return recipes;
    }
}

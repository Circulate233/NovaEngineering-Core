package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.core.definitions.AEItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.chocohead.gravisuite.GS_Items;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.gripe.megacells.definition.MEGAItems;
import com.valkyrieofnight.et.m_resources.features.ETRItems;
import crazypants.enderio.base.init.ModObject;
import crazypants.enderio.endergy.init.EndergyObject;
import de.ellpeck.actuallyadditions.mod.blocks.InitBlocks;
import fi.dy.masa.enderutilities.registry.EnderUtilitiesItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AdvancedBoardAssemblyRoomMachine;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryCoreItems;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryNetworkItems;
import github.kasuminova.novaeng.common.registry.RegistryPackBlocks;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import jackyy.avaritiatweaks.tweaks.ModTweaks;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.lrsoft.mets.item.reactor.ReactorItemManager;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.dynamicInputs;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.gas;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreGroup;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AdvancedBoardAssemblyRoomRecipes {
    private static final ResourceLocation RESOURCES = id("acar/resources");
    private static final ResourceLocation ENERGY = id("acar/energy");

    private AdvancedBoardAssemblyRoomRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        MachineRecipe recipe;
        builder = new RecipeBuilder(id("acar/dyson_kjcl_plus"), 120);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        ore(builder, RESOURCES, "plateElvenElementium", 16);
        builder.addInput(RESOURCES, item(ItemCraftingManager.neutron_plate, 0, 32));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 15, 32));
        builder.addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(32));
        builder.addOutput(RESOURCES, RegistryPackItems.KJCL.genericStack(16));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/dyson_kjzj_gpu"), 2400);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_T2.genericStack(2));
        builder.addInput(RESOURCES, item(ItemCraftingManager.super_iridium_compress_plate, 0, 64));
        builder.addInput(RESOURCES, item("moreplates:stellar_alloy_plate", 0, 16));
        builder.addOutput(RESOURCES, RegistryPackItems.KJZJ.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/dyson_kjzj_cpu"), 2400);
        builder.energy(ENERGY, 0, 96000, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T4.genericStack(1));
        builder.addInput(RESOURCES, item(ItemCraftingManager.super_iridium_compress_plate, 0, 64));
        builder.addInput(RESOURCES, item("moreplates:stellar_alloy_plate", 0, 16));
        builder.addOutput(RESOURCES, RegistryPackItems.KJZJ.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/tfyV1_plus"), 240);
        builder.energy(ENERGY, 0, 2400000, 0, 0);
        builder.addInput(RESOURCES, fluid("chaotic_metal", 36));
        builder.addInput(RESOURCES, RegistryPackItems.KJCL.genericStack(32));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateCrystalMatrix", 4),
            oreGroup("plateCosmicNeutronium", 1));
        builder.addOutput(RESOURCES, RegistryPackItems.TYF1.genericStack(8));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/tfyV2_plus"), 480);
        builder.energy(ENERGY, 0, 2400000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.KJCL.genericStack(64));
        builder.addInput(RESOURCES, item("moreplates:infinity_plate", 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.TYF1.genericStack(2));
        builder.addOutput(RESOURCES, RegistryPackItems.TYF2.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "dyson_sphere_v2");
        compute(event, recipe, 500.0);

        builder = new RecipeBuilder(id("acar/draconic_reactor_controller"), 7200);
        builder.energy(ENERGY, 0, 10_240_000L, 0, 0);
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(8));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(32));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(24));
        builder.addInput(RESOURCES, RegistryPackItems.ROBOT_ARM_V3.genericStack(16));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(12));
        builder.addInput(RESOURCES, item(DAFeatures.chaoticEnergyCore, 0, 4));
        ore(builder, RESOURCES, "pristine", 16);
        builder.addInput(RESOURCES, item(InitBlocks.blockMisc, 8, 1));
        builder.addOutput(RESOURCES, item(PackMachineItems.DRACONIC_REACTOR_CONTROLLER, 0, 1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "draconic_reactor");
        compute(event, recipe, 400.0);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("acar/exponential_level_processor_line"), 300);
            builder.energy(ENERGY, 0, 96000, 0, 0);
            builder.addInput(RESOURCES, fluid("neutron", 600));
            builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 1));
            builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 1));
            builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
            builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
            builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
            builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
            dynamicInputs(builder, RESOURCES,
                oreGroup("ingotCrystalMatrix", 1),
                oreGroup("ingotCrystalMatrix", 1),
                oreGroup("plateWillowalloy", 1),
                oreGroup("plateWillowalloy", 1),
                oreGroup("plateWillowalloy", 1),
                oreGroup("plateWillowalloy", 1));
            builder.addOutput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(6));
            recipe = builder.build();
            recipes.add(recipe);
            compute(event, recipe, 40.0);
        }

        builder = new RecipeBuilder(id("acar/cpu_t3_zombie"), 9600);
        builder.energy(ENERGY, 0, 16000000, 0, 0);
        builder.addInput(RESOURCES, gas("nutrientsolution", 20000));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(ModObject.itemMaterial.getItem(), 42, 1));
        builder.addInput(RESOURCES, item(DMLRegistry.getDataModel("zombie").getItem(), 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/cpu_t3_player"), 7200);
        builder.energy(ENERGY, 0, 16000000, 0, 0);
        builder.addInput(RESOURCES, gas("nutrientsolution", 30000));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(Items.SKULL, 3, 1));
        builder.addInput(RESOURCES, item(Items.SKULL, 3, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addInput(RESOURCES, item(DEFeatures.mobSoul, 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/ram_t3"), 7200);
        builder.energy(ENERGY, 0, 16000000, 0, 0);
        builder.addInput(RESOURCES, fluid("gold", 4320));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 32));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addInput(RESOURCES, item(ItemName.advanced_heat_vent.getInstance(), 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 50.0);

        builder = new RecipeBuilder(id("acar/gpu_t2"), 7200);
        builder.energy(ENERGY, 0, 32000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.LIFESENSE_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T3.genericStack(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(1));
        builder.addInput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T3.genericStack(1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advOCHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advOCHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_T2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t3");
        compute(event, recipe, 100.0);

        builder = new RecipeBuilder(id("acar/cpu_t4"), 9600);
        builder.energy(ENERGY, 0, 128000000, 0, 0);
        builder.addInput(RESOURCES, fluid("solarium_fluid", 432));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(ItemsAS.useableDust, 0, 64));
        builder.addInput(RESOURCES, item(ItemsAS.useableDust, 0, 64));
        builder.addInput(RESOURCES, item(ItemsAS.useableDust, 0, 64));
        builder.addInput(RESOURCES, item(ItemsAS.useableDust, 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_CPU_T4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t4");
        compute(event, recipe, 750.0);

        builder = new RecipeBuilder(id("acar/ram_t4"), 7200);
        builder.energy(ENERGY, 0, 128000000, 0, 0);
        builder.addInput(RESOURCES, fluid("gold", 8640));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t4");
        compute(event, recipe, 750.0);

        builder = new RecipeBuilder(id("acar/gpu_t3"), 9600);
        builder.energy(ENERGY, 0, 512000000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_GPU_T3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t5");
        compute(event, recipe, 2000.0);

        builder = new RecipeBuilder(id("acar/ram_t5"), 7200);
        builder.energy(ENERGY, 0, 512000000, 0, 0);
        builder.addInput(RESOURCES, fluid("gold", 34560));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR.item(), 0, 64));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addInput(RESOURCES, item(ReactorItemManager.advHeatVent, 0, 1));
        builder.addOutput(RESOURCES, RegistryNetworkItems.HYPERNET_RAM_T5.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "cpu_t5");
        compute(event, recipe, 1500.0);

        builder = new RecipeBuilder(id("acar/field_generator_v2"), 600);
        builder.energy(ENERGY, 0, 4096000, 0, 0);
        ore(builder, RESOURCES, "circuitExtreme", 1);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        builder.addInput(RESOURCES, item(ModItems.endest_pearl, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 190.0);

        builder = new RecipeBuilder(id("acar/fallenstarforcefieldcontrolblock"), 800);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        ore(builder, RESOURCES, "ingotFallenStarAlloy", 8);
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V2.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V3.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 4));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.FALLENSTARFORCEFIELDCONTROLBLOCK, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 270.0);

        builder = new RecipeBuilder(id("acar/field_generator_v3"), 600);
        builder.energy(ENERGY, 0, 8192000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        builder.addInput(RESOURCES, item(DEFeatures.awakenedCore, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 1500.0);

        builder = new RecipeBuilder(id("acar/universalforcefieldcontrolblock"), 1200);
        builder.energy(ENERGY, 0, 16384000, 0, 0);
        ore(builder, RESOURCES, "plateInfinity", 8);
        builder.addInput(RESOURCES, item(RegistryPackBlocks.EXTREMEMACHINEBLOCK, 0, 2));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.FIELD_GENERATOR_V3.genericStack(12));
        builder.addInput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_WIRE.genericStack(6));
        builder.addOutput(RESOURCES, item(RegistryPackBlocks.UNIVERSALFORCEFIELDCONTROLBLOCK, 0, 2));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 270.0);

        builder = new RecipeBuilder(id("acar/industrial_circuit_v3"), 1200);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloidneutron", 1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitExtreme", 1),
            oreGroup("circuitExtreme", 1),
            oreGroup("circuitExtreme", 1),
            oreGroup("circuitExtreme", 1),
            oreGroup("ingotFallenStarAlloy", 1),
            oreGroup("ingotFallenStarAlloy", 1),
            oreGroup("plateDraconicMetal", 1),
            oreGroup("plateDraconicMetal", 1));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 4));
        builder.addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 4));
        builder.addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 4));
        builder.addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 1, 4));
        builder.addInput(RESOURCES, RegistryPackItems.CARBON_NANOTUBE.genericStack(2));
        builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 120.0);

        builder = new RecipeBuilder(id("acar/sensor_v4"), 600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("stickWillowalloy", 1),
            oreGroup("stickWillowalloy", 1),
            oreGroup("ingotFallenStarAlloy", 1));
        builder.addInput(RESOURCES, item(EnderUtilitiesItems.ENDER_PART, 12, 1));
        builder.addInput(RESOURCES, item(ETRItems.PLADIUM_CRYSTAL, 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.SENSOR_V4.genericStack(2));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 1250.0);

        builder = new RecipeBuilder(id("acar/electric_motor_v4"), 600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.COIL_V4.genericStack(1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("plateDraconicMetal", 1),
            oreGroup("plateDraconicMetal", 1),
            oreGroup("ingotFallenStarAlloy", 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 1000.0);

        builder = new RecipeBuilder(id("acar/engineering_battery_v4"), 600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V3.genericStack(1));
        dynamicInputs(builder, RESOURCES,
            oreGroup("ingotFallenStarAlloy", 1),
            oreGroup("plateDraconicMetal", 1));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addInput(RESOURCES, item(EndergyObject.itemCapacitorStellar.getItem(), 0, 1));
        builder.addOutput(RESOURCES, RegistryPackItems.ENGINEERING_BATTERY_V4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 35.0);

        builder = new RecipeBuilder(id("acar/robot_arm_v4"), 600);
        builder.energy(ENERGY, 0, 1024000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.ELECTRIC_MOTOR_V4.genericStack(1));
        ore(builder, RESOURCES, "ingotFallenStarAlloy", 1);
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V3.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.ROBOT_ARM_V4.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 1150.0);

        builder = new RecipeBuilder(id("acar/circuitEx"), 1200);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 200));
        builder.addInput(RESOURCES, fluid("terrasteel", 288));
        builder.addInput(RESOURCES, fluid("energetic_metal", 1152));
        builder.addInput(RESOURCES, fluid("signalum", 2304));
        dynamicInputs(builder, RESOURCES,
            oreGroup("crystalPladium", 8),
            oreGroup("crystalKyronite", 8),
            oreGroup("plateDraconicMetal", 4));
        builder.addInput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(2));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(2));
        builder.addOutput(RESOURCES, RegistryExtended.CIRCUIT_EXTREME.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 100.0);

        builder = new RecipeBuilder(id("acar/infinity_processor"), 1200);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 880));
        dynamicInputs(builder, RESOURCES,
            oreGroup("circuitExtreme", 4),
            oreGroup("crystalKyronite", 4),
            oreGroup("crystalPladium", 8));
        builder.addInput(RESOURCES, item(ModTweaks.enhancementCrystal, 0, 1));
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL_BLOCK.genericStack(1));
        builder.addOutput(RESOURCES, RegistryPackItems.INFINITY_PROCESSOR.genericStack(4));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "beyond_limits");
        compute(event, recipe, 800.0);

        if (Loader.isModLoaded("super_solar_panels")) {
            builder = new RecipeBuilder(id("acar/industrial_circuit_v1_ex"), 800);
            builder.energy(ENERGY, 0, 512000, 0, 0);
            builder.addInput(RESOURCES, fluid("redstone", 8000));
            dynamicInputs(builder, RESOURCES,
                oreGroup("circuitUltimate", 8),
                oreGroup("plateDenseIridium", 6));
            builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V1.genericStack(64));
            recipe = builder.build();
            recipes.add(recipe);
            compute(event, recipe, 4);
        }

        builder = new RecipeBuilder(id("acar/industrial_circuit_v2_ex"), 1600);
        builder.energy(ENERGY, 0, 2048000, 0, 0);
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(16));
        dynamicInputs(builder, RESOURCES,
            oreGroup("blockEnergium", 4),
            oreGroup("plateDenseWillowalloy", 4));
        builder.addOutput(RESOURCES, RegistryPackItems.INDUSTRIAL_CIRCUIT_V2.genericStack(64));
        recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 40.0);

        builder = new RecipeBuilder(id("acar/ecalculator_cell_16384m"), 600);
        builder.energy(ENERGY, 0, 32000000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 432));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(16));
        builder.addInput(RESOURCES, item(AEItems.CONCURRENT_PROCESSOR.item(), 0, 32));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 64));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 2));
        builder.addInput(RESOURCES, item(GS_Items.CRAFTING.getInstance(), 2, 4));
        builder.addInput(RESOURCES, item(ItemName.crafting.getInstance(), 4, 8));
        builder.addOutput(RESOURCES, RegistryCoreItems.ECALCULATOR_CELL_16384M.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_calculator_subsystem", "extendable_digital_storage_subsystem_l9");
        compute(event, recipe, 150.0);

        builder = new RecipeBuilder(id("acar/estorage_cell_256m"), 600);
        builder.energy(ENERGY, 0, 32000000, 0, 0);
        builder.addInput(RESOURCES, fluid("crystalloid", 432));
        builder.addInput(RESOURCES, RegistryPackItems.EXPONENTIAL_LEVEL_PROCESSOR.genericStack(8));
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 16));
        builder.addInput(RESOURCES, item(AEItems.FORMATION_CORE.item(), 0, 24));
        builder.addInput(RESOURCES, item(AEItems.ANNIHILATION_CORE.item(), 0, 24));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 2));
        ore(builder, RESOURCES, "dustRedstone", 64);
        builder.addOutput(RESOURCES, RegistryCoreItems.ESTORAGE_CELL_256M.genericStack(1));
        recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "extendable_digital_storage_subsystem_l9");
        compute(event, recipe, 100.0);

        register(event, new DefaultRecipePool(AdvancedBoardAssemblyRoomMachine.POOL_ID, "tile.novaeng_core.acar.name", recipes));
    }
}

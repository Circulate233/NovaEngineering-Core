package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.core.definitions.AEItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.matching.NamedResourceMatcher;
import com.circulation.prototype_eng.api.recipe.overlay.EnergyRequirementPatch;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.EnergyRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import com.formlesslab.ae2additions.init.ModContent;
import com.gripe.megacells.definition.MEGAItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.EngineeringInscriberMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import zmaster587.advancedRocketry.api.AdvancedRocketryItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class EngineeringInscriberRecipes {
    private static final ResourceLocation RESOURCES = id("engineering_inscriber/resources");
    private static final ResourceLocation ENERGY = id("engineering_inscriber/energy");
    private static final String[] INSCRIBER_MODELS = {
        "ae2:calculation_processor_press", "ae2:engineering_processor_press", "ae2:logic_processor_press",
        "ae2:silicon_press", "ae2:concurrent_processor_press", "megacells:accumulation_processor_press",
        "ae2additions:quantum_processor_press"
    };
    private static final String[] CIRCUIT_CONSUMABLES = {
        "gemCertusQuartz", "gemDiamond", "ingotGold", "itemSilicon", "gemEntro", "ingotSkySteel", "ingotQuantumAlloy"
    };
    private static final String[] CIRCUITS = {
        "ae2:printed_calculation_processor", "ae2:printed_engineering_processor", "ae2:printed_logic_processor",
        "ae2:printed_silicon", "ae2:concurrent_processor_print", "megacells:printed_accumulation_processor",
        "ae2additions:printed_quantum_processor"
    };
    private static final String[] PROCESSORS = {
        "ae2:calculation_processor", "ae2:engineering_processor", "ae2:logic_processor"
    };
    private static final String[] ADVANCED_PROCESSORS = {
        "ae2:concurrent_processor", "megacells:accumulation_processor", "ae2additions:quantum_processor"
    };
    private static final String[] ADVANCED_BINDERS = {"dustRedstone", "dustFluix", "dustRedstone"};

    private EngineeringInscriberRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(27);
        addProcessorMaterialRecipes(event, recipes);
        addPressRecipes(event, recipes);
        addDustRecipes(event, recipes);
        addWaferRecipe(event, recipes);
        register(event, new DefaultRecipePool(EngineeringInscriberMachine.POOL_ID,
            "tile.novaeng_core.engineering_inscriber.name", recipes));
    }

    private static void addProcessorMaterialRecipes(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes) {
        var builder = recipe("engineering_inscriber_speculation_processor", 30, 2_000);
        builder.addInput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR_PRINT.item(), 0, 1));
        alternatives(builder, "speculation_silicon", 1, CIRCUITS[3], CIRCUIT_CONSUMABLES[3]);
        ore(builder, RESOURCES, "dustRedstone", 1);
        builder.addOutput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR.item(), 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_speculation_processor"));

        for (int index = 0; index < PROCESSORS.length; index++) {
            builder = recipe("engineering_inscriber_circult_to_processor_" + index, 30, 1_000);
            alternatives(builder, "processor_circuit_" + index, 1, CIRCUITS[index], CIRCUIT_CONSUMABLES[index]);
            alternatives(builder, "processor_silicon_" + index, 1, CIRCUITS[3], CIRCUIT_CONSUMABLES[3]);
            ore(builder, RESOURCES, "dustRedstone", 1);
            builder.addOutput(RESOURCES, item(PROCESSORS[index], 0, 1));
            recipes.add(build(event, builder, "engineering_inscriber_circult_to_processor_" + index));
        }

        for (int index = 0; index < CIRCUITS.length; index++) {
            builder = recipe("engineering_inscriber_circult_" + index, 30, 1_000);
            builder.addRequirement(presence("engineering_inscriber/press/" + index, item(INSCRIBER_MODELS[index], 0, 1)));
            ore(builder, RESOURCES, CIRCUIT_CONSUMABLES[index], 1);
            builder.addOutput(RESOURCES, item(CIRCUITS[index], 0, 1));
            recipes.add(build(event, builder, "engineering_inscriber_circult_" + index));
        }

        for (int index = 0; index < ADVANCED_PROCESSORS.length; index++) {
            int circuitIndex = index + 4;
            builder = recipe("engineering_inscriber_advanced_processor_" + index, 30, 2_000);
            alternatives(builder, "advanced_processor_circuit_" + index, 1, CIRCUITS[circuitIndex], CIRCUIT_CONSUMABLES[circuitIndex]);
            alternatives(builder, "advanced_processor_silicon_" + index, 1, CIRCUITS[3], CIRCUIT_CONSUMABLES[3]);
            ore(builder, RESOURCES, ADVANCED_BINDERS[index], 1);
            builder.addOutput(RESOURCES, item(ADVANCED_PROCESSORS[index], 0, 1));
            recipes.add(build(event, builder, "engineering_inscriber_advanced_processor_" + index));
        }
    }

    private static void addPressRecipes(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes) {
        RecipeBuilder builder;
        for (int index = 0; index < INSCRIBER_MODELS.length; index++) {
            builder = recipe("engineering_inscriber_press_copy_" + index, 30, 1_000);
            builder.addRequirement(presence("engineering_inscriber/press_copy/" + index, item(INSCRIBER_MODELS[index], 0, 1)));
            builder.addInput(RESOURCES, item(Blocks.IRON_BLOCK, 0, 1));
            builder.addOutput(RESOURCES, item(INSCRIBER_MODELS[index], 0, 1));
            recipes.add(build(event, builder, "engineering_inscriber_press_copy_" + index));
        }

        builder = recipe("engineering_inscriber_concurrent_press", 30, 2_000);
        builder.addInput(RESOURCES, item(Items.ENDER_EYE, 0, 3));
        builder.addInput(RESOURCES, item(AEItems.ENTRO_CRYSTAL.item(), 0, 4));
        builder.addInput(RESOURCES, item(AEItems.SILICON_PRESS.item(), 0, 1));
        builder.addOutput(RESOURCES, item(AEItems.CONCURRENT_PROCESSOR_PRESS.item(), 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_concurrent_press"));

        builder = recipe("engineering_inscriber_accumulation_press", 30, 2_000);
        builder.addInput(RESOURCES, item(AEItems.ENGINEERING_PROCESSOR_PRESS.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.CALCULATION_PROCESSOR_PRESS.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        builder.addOutput(RESOURCES, item(MEGAItems.ACCUMULATION_PROCESSOR_PRESS.item(), 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_accumulation_press"));

        builder = recipe("engineering_inscriber_quantum_press", 30, 2_000);
        builder.addInput(RESOURCES, item(AEItems.ENGINEERING_PROCESSOR_PRESS.item(), 0, 1));
        builder.addInput(RESOURCES, item(AEItems.LOGIC_PROCESSOR_PRESS.item(), 0, 1));
        builder.addInput(RESOURCES, item(ModContent.SHATTERED_SINGULARITY, 0, 1));
        builder.addOutput(RESOURCES, item(ModContent.QUANTUM_PROCESSOR_PRESS, 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_quantum_press"));
    }

    private static void addDustRecipes(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes) {
        var builder = recipe("engineering_inscriber_entro_dust", 30, 1_000);
        builder.addInput(RESOURCES, item(AEItems.ENTRO_CRYSTAL.item(), 0, 1));
        builder.addOutput(RESOURCES, item(AEItems.ENTRO_DUST.item(), 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_entro_dust"));

        builder = recipe("engineering_inscriber_quantum_infused_dust", 30, 1_000);
        builder.addInput(RESOURCES, item(ModContent.SHATTERED_SINGULARITY, 0, 1));
        builder.addOutput(RESOURCES, item(ModContent.QUANTUM_INFUSED_DUST, 0, 1));
        recipes.add(build(event, builder, "engineering_inscriber_quantum_infused_dust"));
    }

    private static void addWaferRecipe(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes) {
        var builder = recipe("wafer_plate_engineering", 20, 10_000);
        builder.addRequirement(presence("engineering_inscriber/wafer_plate/silicon_press",
            item(AEItems.SILICON_PRESS.item(), 0, 1)));
        builder.addInput(RESOURCES, item(AdvancedRocketryItems.itemWafer, 0, 1));
        builder.addOutput(RESOURCES, item(AEItems.SILICON_PRINT.item(), 0, 4));
        recipes.add(build(event, builder, "wafer_plate_engineering"));
    }

    private static RecipeBuilder recipe(String name, int duration, long energyPerTick) {
        return new RecipeBuilder(id("engineering_inscriber/" + name), duration)
            .addRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES,
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList())))
            .energy(ENERGY, 0, energyPerTick, 0, 0);
    }

    private static MachineRecipe build(RecipeRegistrationEvent event, RecipeBuilder builder, String name) {
        @SuppressWarnings("unchecked")
        var energy = (RecipeRequirement<EnergyRequirement>) builder.requirement(ENERGY);
        var modifiers = new ObjectArrayList<SelectiveModifierDescriptor>(3);
        modifiers.add(energyHatchModifier(name, energy, 4, 1.0 / 0.75, 4));
        modifiers.add(energyHatchModifier(name, energy, 5, 2, 8));
        modifiers.add(energyHatchModifier(name, energy, 6, 4, 20));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("engineering_inscriber/" + name + "/energy_hatch"),
            new SelectiveRequirement(ObjectLists.singleton(presence(
                "engineering_inscriber/" + name + "/energy_hatch_trigger")), modifiers)));
        var recipe = builder.build();
        compute(event, recipe, 0.1);
        return recipe;
    }

    private static SelectiveModifierDescriptor energyHatchModifier(String recipe, RecipeRequirement<EnergyRequirement> energy,
                                                                   int tier, double speed, double energyFactor) {
        return new SelectiveModifierDescriptor(id("engineering_inscriber/" + recipe + "/tier_" + tier), CallbackThread.ASYNC, context -> {
            if (EngineeringInscriberMachine.modifierTier(context.machine()) != tier) return;
            context.mulProcessSpeed("engineering_inscriber_energy_tier_" + tier, speed);
            var current = RecipeOverlays.getOrCreate(context.process()).resolve(energy).payload();
            context.putRequirementOverlay(energy, "engineering_inscriber/" + recipe + "/energy_tier_" + tier,
                RecipeOverlayTypes.ENERGY_RATES,
                new EnergyRequirementPatch(Math.round(current.inputPerTick() * energyFactor), -1, -1));
        });
    }

    private static void alternatives(RecipeBuilder builder, String name, long amount, String preferred, String oreName) {
        var preferredKey = item(preferred, 0, 1).what();
        var candidates = new ObjectArrayList<AEKey>();
        candidates.add(preferredKey);
        var oreEntries = new ObjectArrayList<ItemStack>();
        for (var entry : OreDictionary.getOres(oreName, false)) {
            if (entry.isEmpty()) continue;
            oreEntries.add(entry.copy());
            var key = AEItemKey.of(entry);
            if (key != null && !candidates.contains(key)) candidates.add(key);
        }
        if (oreEntries.isEmpty()) throw new IllegalArgumentException("Empty recipe ore dictionary entry: " + oreName);
        var matcher = new NamedResourceMatcher(id("engineering_inscriber/alternatives/" + name),
            (candidate, _) -> {
                if (!(candidate instanceof AEItemKey itemKey)) return false;
                if (preferredKey.equals(itemKey)) return true;
                for (var entry : oreEntries) {
                    if (OreDictionary.itemMatches(entry, itemKey.getReadOnlyStack(), false)) return true;
                }
                return false;
            });
        var base = builder.resources(RESOURCES);
        var dynamic = new ObjectArrayList<>(base.dynamicInputs());
        dynamic.add(new DynamicInputGroup(matcher, preferredKey, amount, candidates, Integer.MAX_VALUE));
        builder.replaceRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES,
            new ResourceRequirement(base.inputs(), base.inputsPerTick(), base.outputsPerTick(), base.outputs(),
                base.voidExcessOutputs(), base.chance(), base.randomOutputs(), base.fuzzyInputs(), dynamic,
                base.inputAllocation())));
    }
}

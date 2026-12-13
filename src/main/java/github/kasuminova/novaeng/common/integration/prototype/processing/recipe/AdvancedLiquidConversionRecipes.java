package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEBlocks;
import com.circulation.prototype_eng.api.client.jei.JeiRecipeDisplay;
import com.circulation.prototype_eng.api.client.jei.RecipePoolJeiRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementSystem;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirementType;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.AdvancedLiquidConversionState;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AdvancedLiquidConversionMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AdvancedLiquidConversionRecipes {
    private static final ResourceLocation RESOURCES = id("advanced_liquid_conversion_machine/resources");
    private static final ResourceLocation ENERGY = id("advanced_liquid_conversion_machine/energy");
    private static final RecipeRequirementType<List<String>> TOOLTIP = new RecipeRequirementType<>(
        id("advanced_liquid_conversion_machine/jei_tooltip"), new RecipeRequirementSystem<>() {
    });

    private AdvancedLiquidConversionRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();

        var deuterium = recipe("deuterium_tritium_fuel", 20, 400_000);
        deuterium.addInput(RESOURCES, fluid("heavywater", 1_200));
        deuterium.addInput(RESOURCES, fluid("liquidlithium", 1_200));
        deuterium.addOutput(RESOURCES, fluid("liquidfusionfuel", 2_400));
        recipes.add(build(deuterium, "deuterium_tritium_fuel"));

        var pyrotheum = recipe("pyrotheum", 10, 512_000);
        pyrotheum.addInput(RESOURCES, fluid("lava", 10_000));
        pyrotheum.addOutput(RESOURCES, fluid("pyrotheum", 1_000));
        recipes.add(build(pyrotheum, "pyrotheum"));

        var cryotheum = recipe("cryotheum", 10, 512_000);
        cryotheum.addInput(RESOURCES, fluid("water", 10_000));
        cryotheum.addOutput(RESOURCES, fluid("cryotheum", 1_000));
        recipes.add(build(cryotheum, "cryotheum"));

        var infiniteCryotheum = recipe("infinite_water_cryotheum", 10, 512_000);
        infiniteCryotheum.addRequirement(presence("advanced_liquid_conversion_machine/infinite_water",
            new GenericStack(infiniteWater(), 1)));
        infiniteCryotheum.addRequirement(presence("advanced_liquid_conversion_machine/io_port", item(AEBlocks.IO_PORT.item(), 0, 1)));
        infiniteCryotheum.addOutput(RESOURCES, fluid("cryotheum", 1_000));
        infiniteCryotheum.addRequirement(TOOLTIP.requirement(id("advanced_liquid_conversion_machine/infinite_water_cryotheum/tooltip"),
            ObjectLists.singleton("jei.advanced_liquid_conversion_machine.recipe.0")));
        recipes.add(build(infiniteCryotheum, "infinite_water_cryotheum"));

        var neutronium = recipe("neutronium_crystal_fluid", 5, 2_560_000);
        neutronium.addInput(RESOURCES, fluid("crystal_matrix", 18));
        neutronium.addInput(RESOURCES, fluid("neutronium", 18));
        neutronium.addInput(RESOURCES, fluid("crystalloid", 2));
        neutronium.addOutput(RESOURCES, fluid("crystalloidneutron", 36));
        recipes.add(build(neutronium, "neutronium_crystal_fluid"));

        var denseMatter = recipe("steady_ultra_dense_atomic_matter", 200, 40_960_000);
        denseMatter.addInput(RESOURCES, fluid("unsteady_plasma", 8_000));
        denseMatter.addInput(RESOURCES, fluid("crystalloidneutron", 144));
        denseMatter.addInput(RESOURCES, fluid("water", 1));
        denseMatter.addOutput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 440));
        recipes.add(build(denseMatter, "steady_ultra_dense_atomic_matter"));

        var denseMatterInfinity = recipe("steady_ultra_dense_atomic_matter_infinity_metal", 200, 163_840_000);
        denseMatterInfinity.addInput(RESOURCES, fluid("unsteady_plasma", 8_000));
        denseMatterInfinity.addInput(RESOURCES, fluid("crystalloidneutron", 144));
        denseMatterInfinity.addInput(RESOURCES, fluid("infinity_metal", 2));
        denseMatterInfinity.addOutput(RESOURCES, fluid("steady_ultra_dense_atomic_matter", 4_400));
        recipes.add(build(denseMatterInfinity, "steady_ultra_dense_atomic_matter_infinity_metal"));

        register(event, new DefaultRecipePool(AdvancedLiquidConversionMachine.POOL_ID,
            "tile.novaeng_core.advanced_liquid_conversion_machine.name", recipes));
    }

    private static RecipeBuilder recipe(String name, int duration, long energyPerTick) {
        var builder = new RecipeBuilder(id("advanced_liquid_conversion_machine/" + name), duration);
        builder.energy(ENERGY, 0, energyPerTick, 0, 0);
        return builder;
    }

    private static MachineRecipe build(RecipeBuilder builder, String name) {
        @SuppressWarnings("unchecked")
        var target = (RecipeRequirement<ResourceRequirement>) builder.requirements().stream()
                                                                     .filter(requirement -> requirement.id().equals(RESOURCES)).findFirst().orElseThrow();

        var modifiers = new ObjectArrayList<SelectiveModifierDescriptor>();
        modifiers.add(fluidModifier(name, "input_a", AdvancedLiquidConversionState.INPUT_A, true, 0.95, target));
        modifiers.add(fluidModifier(name, "input_b", AdvancedLiquidConversionState.INPUT_B, true, 0.95, target));
        modifiers.add(fluidModifier(name, "output_a", AdvancedLiquidConversionState.OUTPUT_A, false, 1.05, target));
        modifiers.add(fluidModifier(name, "output_b", AdvancedLiquidConversionState.OUTPUT_B, false, 1.05, target));

        var trigger = RecipeRequirements.RESOURCES.requirement(id("advanced_liquid_conversion_machine/" + name + "/modifier_trigger"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList()));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(
            id("advanced_liquid_conversion_machine/" + name + "/structure_modifiers"),
            new SelectiveRequirement(ObjectLists.singleton(trigger), modifiers)));
        return builder.build();
    }

    private static SelectiveModifierDescriptor fluidModifier(String recipe, String name, int hatch, boolean input,
                                                             double factor, RecipeRequirement<ResourceRequirement> target) {
        var modifierId = id("advanced_liquid_conversion_machine/" + recipe + "/" + name);
        return new SelectiveModifierDescriptor(modifierId, CallbackThread.ASYNC, context -> {
            if (!AdvancedLiquidConversionState.has(context.process().owner(), hatch)) return;
            var current = RecipeOverlays.getOrCreate(context.process()).resolve(target).payload();
            List<GenericStack> source = input ? current.inputs() : current.outputs();
            var scaled = new ObjectArrayList<GenericStack>(source.size());
            for (var stack : source) {
                scaled.add(stack.what() instanceof AEFluidKey
                    ? new GenericStack(stack.what(), Math.round(stack.amount() * factor)) : stack);
            }
            context.putRequirementOverlay(target, name, RecipeOverlayTypes.RESOURCE_IO,
                new ResourceRequirementPatch(input ? scaled : null, null, null, input ? null : scaled, -1));
        });
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Displays {
        private Displays() {
        }

        @SubscribeEvent
        public static void register(RecipePoolJeiRegistrationEvent event) {
            event.displays().register(TOOLTIP, (_, requirement, display) -> {
                for (String key : requirement.payload()) display.information(JeiRecipeDisplay.Text.of(() -> key));
            });
        }
    }
}

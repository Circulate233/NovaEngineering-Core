package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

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
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.NeutronActivatorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import me.ramidzkh.mekae2.ae2.AEGasKey;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.gas;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.infiniteWater;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronActivatorRecipes {
    private static final ResourceLocation RESOURCES = id("neutron_activator/resources");
    private static final ResourceLocation ENERGY = id("neutron_activator/energy");
    private static final RecipeRequirementType<List<String>> TOOLTIP = new RecipeRequirementType<>(
        id("neutron_activator/jei_tooltip"), new RecipeRequirementSystem<>() {
    });

    private NeutronActivatorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(4);

        var pyrotheum = recipe("na_pyrotheum", 10);
        pyrotheum.addInput(RESOURCES, fluid("lava", 10_000));
        pyrotheum.addOutput(RESOURCES, fluid("pyrotheum", 1_000));
        recipes.add(build(pyrotheum, "na_pyrotheum"));

        var cryotheum = recipe("na_cyrotheum", 10);
        cryotheum.addInput(RESOURCES, fluid("water", 10_000));
        cryotheum.addOutput(RESOURCES, fluid("cryotheum", 1_000));
        recipes.add(build(cryotheum, "na_cyrotheum"));

        var infiniteCryotheum = recipe("na_cyrotheumwxs", 10);
        infiniteCryotheum.addRequirement(presence("neutron_activator/infinite_water",
            new GenericStack(infiniteWater(), 1)));
        infiniteCryotheum.addRequirement(presence("neutron_activator/io_port", item(AEBlocks.IO_PORT.block(), 0, 1)));
        infiniteCryotheum.addOutput(RESOURCES, fluid("cryotheum", 1_000));
        infiniteCryotheum.addRequirement(TOOLTIP.requirement(id("neutron_activator/na_cyrotheumwxs/tooltip"),
            ObjectLists.singleton("jei.neutron_activator.recipe.0")));
        recipes.add(build(infiniteCryotheum, "na_cyrotheumwxs"));

        var tritium = recipe("na_tritium", 100);
        tritium.addInput(RESOURCES, gas("lithium", 150_000));
        tritium.addOutput(RESOURCES, gas("tritium", 150_000));
        recipes.add(build(tritium, "na_tritium"));

        register(event, new DefaultRecipePool(NeutronActivatorMachine.POOL_ID,
            "tile.novaeng_core.neutron_activator.name", recipes));
    }

    private static RecipeBuilder recipe(String name, int duration) {
        return new RecipeBuilder(id("neutron_activator/" + name), duration)
            .energy(ENERGY, 0, 128_000, 0, 0);
    }

    private static MachineRecipe build(RecipeBuilder builder, String name) {
        @SuppressWarnings("unchecked")
        var resources = (RecipeRequirement<ResourceRequirement>) builder.requirement(RESOURCES);
        var modifiers = new ObjectArrayList<SelectiveModifierDescriptor>(3);
        modifiers.add(gasModifier(name, resources, 6, 0.95));
        modifiers.add(gasModifier(name, resources, 7, 0.90));
        modifiers.add(gasModifier(name, resources, 8, 0.85));
        var trigger = RecipeRequirements.RESOURCES.requirement(id("neutron_activator/" + name + "/modifier_trigger"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList()));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(
            id("neutron_activator/" + name + "/structure_modifiers"),
            new SelectiveRequirement(ObjectLists.singleton(trigger), modifiers)));
        return builder.build();
    }

    private static SelectiveModifierDescriptor gasModifier(String recipe,
                                                           RecipeRequirement<ResourceRequirement> resources,
                                                           int tier, double factor) {
        return new SelectiveModifierDescriptor(id("neutron_activator/" + recipe + "/gas_tier_" + tier), CallbackThread.ASYNC, context -> {
            if (NeutronActivatorMachine.modifierTier(context.machine()) != tier) return;
            var current = RecipeOverlays.getOrCreate(context.process()).resolve(resources).payload();
            var scaled = new ObjectArrayList<GenericStack>(current.inputs().size());
            for (var stack : current.inputs()) {
                scaled.add(stack.what() instanceof AEGasKey
                    ? new GenericStack(stack.what(), Math.round(stack.amount() * factor)) : stack);
            }
            context.putRequirementOverlay(resources, "neutron_activator/" + recipe + "/gas_tier_" + tier,
                RecipeOverlayTypes.RESOURCE_IO, new ResourceRequirementPatch(scaled, null, null, null, -1));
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

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.SequenceCompartments;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MaterialSequenceProcessingMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.PositionedResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mustapelto.deepmoblearning.common.DMLRegistry;
import mustapelto.deepmoblearning.common.metadata.MetadataManager;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MaterialSequenceProcessingRecipes {
    private static final double CATALYST_OUTPUT_MULTIPLIER = 1.25;
    private static final int CATALYST_CONSUMPTION_CHANCE = 1;
    private static final LivingMatter[] LIVING_MATTER = {
        new LivingMatter("overworldian", 200),
        new LivingMatter("hellish", 280),
        new LivingMatter("extraterrestrial", 400),
        new LivingMatter("legend", 1_000)
    };

    private MaterialSequenceProcessingRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        for (var model : MetadataManager.getDataModelMetadataList()) {
            if (!model.isEnabled()) continue;
            var input = model.getPristineMatter();
            var loot = model.getLootItems();
            if (loot.isEmpty()) continue;
            var identity = input.getItem().getRegistryName();
            var matter = stack(input);
            String family = "pristine/" + identity.getNamespace() + "/" + identity.getPath() + "/";
            for (int index = 0; index < Math.min(loot.size(), 6); index++) {
                String chamber = index < 3 ? "left" + (index + 1) : "right" + (index - 2);
                String name = family + index;
                var builder = base(name, 204_800);
                positioned(builder, name, chamber, matter);
                RecipeInformation.add(builder, chamberInfo(chamber),
                    line("novaeng.material_sequence_processing.jei.catalyst",
                        Math.round((CATALYST_OUTPUT_MULTIPLIER - 1) * 100), CATALYST_CONSUMPTION_CHANCE));
                var output = RecipeRequirements.RESOURCES.requirement(id("material_sequence_processing/" + name + "/output"),
                    new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.singleton(stack(loot.get(index)))));
                catalyst(builder, name, output);
                builder.addRequirement(output);
                add(event, recipes, builder);
            }
        }
        for (var matter : LIVING_MATTER) {
            String name = "living_" + matter.name();
            var builder = base(name, 20_480);
            var material = stack(DMLRegistry.getLivingMatter(matter.name()));
            if (matter.name().equals("legend")) {
                positioned(builder, name, "left1", material);
                RecipeInformation.add(builder, chamberInfo("left1"));
            } else {
                builder.addInput(id("material_sequence_processing/" + name + "/input"), material);
            }
            builder.addOutput(id("material_sequence_processing/" + name + "/output"), fluid("xpjuice", matter.experience()));
            add(event, recipes, builder);
        }
        for (int index = 0; index < 2; index++) {
            String name = "core_element_" + index;
            var builder = base(name, 1_024_000);
            positioned(builder, name, "right1", index == 0
                ? item(DMLRegistry.getPristineMatter("chaosguardian").getItem(), 0, 8)
                : item(DMLRegistry.getLivingMatter("legend").getItem(), 0, 64));
            RecipeInformation.add(builder, chamberInfo("right1"));
            builder.addOutput(id("material_sequence_processing/" + name + "/output"), RegistryPackItems.HXS.genericStack(1));
            add(event, recipes, builder);
        }
        register(event, new DefaultRecipePool(MaterialSequenceProcessingMachine.POOL_ID,
            "tile.novaeng_core.material_sequence_processing.name", recipes));
    }

    private static RecipeBuilder base(String name, long energy) {
        return new RecipeBuilder(id("material_sequence_processing/" + name), 20)
            .energy(id("material_sequence_processing/energy"), 0, energy, 0, 0);
    }

    private static GenericStack stack(ItemStack item) {
        return new GenericStack(AEItemKey.of(item), item.getCount());
    }

    private static void positioned(RecipeBuilder builder, String name, String chamber, GenericStack material) {
        builder.addRequirement(PositionedResourceRequirement.input(id("material_sequence_processing/" + name + "/input"),
            machine -> SequenceCompartments.port(machine, chamber), ObjectLists.singleton(material.what()), material.amount()));
    }

    private static RecipeInformation.Line chamberInfo(String chamber) {
        boolean left = chamber.startsWith("left");
        return line(left ? "novaeng.material_sequence_processing.jei.left" : "novaeng.material_sequence_processing.jei.right",
            chamber.substring(left ? 4 : 5));
    }

    private static void catalyst(RecipeBuilder builder, String name, RecipeRequirement<ResourceRequirement> output) {
        var material = RegistryPackItems.HXS.genericStack(1);
        var candidate = RecipeRequirements.RESOURCES.requirement(id("material_sequence_processing/" + name + "/catalyst_input"),
            new ResourceRequirement(ObjectLists.singleton(material), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.emptyList(), false, new ResourceChance(CATALYST_CONSUMPTION_CHANCE, null), null));
        var stack = output.payload().outputs().getFirst();
        var scaled = ObjectLists.singleton(new GenericStack(stack.what(), (long) Math.floor(stack.amount() * CATALYST_OUTPUT_MULTIPLIER)));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("material_sequence_processing/" + name + "/catalyst"),
            new SelectiveRequirement(ObjectLists.singleton(candidate),
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("material_sequence_processing/core_element"), CallbackThread.ASYNC,
                    context -> context.putRequirementOverlay(output, "core_element", RecipeOverlayTypes.RESOURCE_IO,
                        new ResourceRequirementPatch(null, null, null, scaled, -1)))))));
    }

    private static void add(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes, RecipeBuilder builder) {
        var recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "pristine");
    }

    private record LivingMatter(String name, int experience) {
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.matching.ResourceMatchers;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlayTypes;
import com.circulation.prototype_eng.api.recipe.overlay.RecipeOverlays;
import com.circulation.prototype_eng.api.recipe.overlay.ResourceRequirementPatch;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.DynamicInputGroup;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourcePresenceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.SelectiveRequirement;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.PelotrioRitualMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerCommons;
import thundr.redstonerepository.init.RedstoneRepositoryItems;

import java.util.List;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PelotrioRitualRecipes {

    private PelotrioRitualRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        {
            var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_overworld"), 800);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            var inputChances = new ObjectArrayList<ResourceChance>();
            catalysts(builder, "pelotrio_overworld", outputs, inputChances);
            input(builder, "pelotrio_overworld/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 1, inputChances);
            input(builder, "pelotrio_overworld/input_1", item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1), 0, inputChances);
            input(builder, "pelotrio_overworld/input_2", item(DMLRegistry.getLivingMatter("overworldian").getItem(), 0, 8), 80, inputChances);
            input(builder, "pelotrio_overworld/input_3", fluid("lifeessence", 2000), 100, inputChances);
            output(builder, "pelotrio_overworld/output_0", item(Items.ROTTEN_FLESH, 0, 64), 67, outputs);
            output(builder, "pelotrio_overworld/output_1", item(Items.BONE, 0, 64), 76, outputs);
            output(builder, "pelotrio_overworld/output_2", item(Items.SLIME_BALL, 0, 32), 32, outputs);
            output(builder, "pelotrio_overworld/output_3", item(Items.GUNPOWDER, 0, 64), 44, outputs);
            output(builder, "pelotrio_overworld/output_4", item(Items.STRING, 0, 64), 85, outputs);
            output(builder, "pelotrio_overworld/output_5", item(Items.SPIDER_EYE, 0, 16), 19, outputs);
            output(builder, "pelotrio_overworld/output_6", item(Items.REDSTONE, 0, 8), 65, outputs);
            output(builder, "pelotrio_overworld/output_7", item(Items.SUGAR, 0, 16), 57, outputs);
            output(builder, "pelotrio_overworld/output_8", item(Blocks.GLOWSTONE, 0, 32), 49, outputs);
            var recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "pelotrio_ritual");
        }
        {
            var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_overworld_un"), 800);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            var inputChances = new ObjectArrayList<ResourceChance>();
            catalysts(builder, "pelotrio_overworld_un", outputs, inputChances);
            input(builder, "pelotrio_overworld_un/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 0, inputChances);
            input(builder, "pelotrio_overworld_un/input_1", item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1), 0, inputChances);
            input(builder, "pelotrio_overworld_un/input_2", item(DMLRegistry.getLivingMatter("overworldian").getItem(), 0, 8), 80, inputChances);
            input(builder, "pelotrio_overworld_un/input_3", RegistryExtended.CRYSTAL_LIFE_ESSENCE.genericStack(1), 100, inputChances);
            input(builder, "pelotrio_overworld_un/input_4", fluid("astralsorcery.liquidstarlight", 2000), 100, inputChances);
            output(builder, "pelotrio_overworld_un/output_0", item(Items.ROTTEN_FLESH, 0, 64), 67, outputs);
            output(builder, "pelotrio_overworld_un/output_1", item(Items.BONE, 0, 64), 76, outputs);
            output(builder, "pelotrio_overworld_un/output_2", item(Items.SLIME_BALL, 0, 32), 32, outputs);
            output(builder, "pelotrio_overworld_un/output_3", item(Items.GUNPOWDER, 0, 64), 44, outputs);
            output(builder, "pelotrio_overworld_un/output_4", item(Items.STRING, 0, 64), 85, outputs);
            output(builder, "pelotrio_overworld_un/output_5", item(Items.SPIDER_EYE, 0, 16), 19, outputs);
            output(builder, "pelotrio_overworld_un/output_6", item(Items.REDSTONE, 0, 8), 65, outputs);
            output(builder, "pelotrio_overworld_un/output_7", item(Items.SUGAR, 0, 16), 57, outputs);
            output(builder, "pelotrio_overworld_un/output_8", item(Blocks.GLOWSTONE, 0, 32), 49, outputs);
            var recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "pelotrio_ritual");
        }
        {
            var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_nether"), 1200);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            var inputChances = new ObjectArrayList<ResourceChance>();
            catalysts(builder, "pelotrio_nether", outputs, inputChances);
            input(builder, "pelotrio_nether/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 1, inputChances);
            input(builder, "pelotrio_nether/input_1", item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1), 0, inputChances);
            input(builder, "pelotrio_nether/input_2", item(DMLRegistry.getLivingMatter("hellish").getItem(), 0, 8), 80, inputChances);
            input(builder, "pelotrio_nether/input_3", fluid("lifeessence", 4000), 100, inputChances);
            output(builder, "pelotrio_nether/output_0", item(Items.GOLD_NUGGET, 0, 32), 79, outputs);
            output(builder, "pelotrio_nether/output_1", item(Items.GOLD_INGOT, 0, 8), 21, outputs);
            output(builder, "pelotrio_nether/output_2", item(Items.MAGMA_CREAM, 0, 64), 53, outputs);
            output(builder, "pelotrio_nether/output_3", item(Items.GHAST_TEAR, 0, 4), 33, outputs);
            output(builder, "pelotrio_nether/output_4", item(Items.BLAZE_ROD, 0, 16), 67, outputs);
            output(builder, "pelotrio_nether/output_5", item(TinkerCommons.materials, 17, 8), 49, outputs);
            output(builder, "pelotrio_nether/output_6", item(Items.SKULL, 1, 2), 11, outputs);
            output(builder, "pelotrio_nether/output_7", item(Items.NETHER_STAR, 0, 1), 0.5, outputs);
            var recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "pelotrio_ritual");
        }
        {
            var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_nether_un"), 1200);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            var inputChances = new ObjectArrayList<ResourceChance>();
            catalysts(builder, "pelotrio_nether_un", outputs, inputChances);
            input(builder, "pelotrio_nether_un/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 0, inputChances);
            input(builder, "pelotrio_nether_un/input_1", item(RegistrarBloodMagicItems.ACTIVATION_CRYSTAL, 1, 1), 0, inputChances);
            input(builder, "pelotrio_nether_un/input_2", item(DMLRegistry.getLivingMatter("hellish").getItem(), 0, 8), 80, inputChances);
            input(builder, "pelotrio_nether_un/input_3", RegistryExtended.CRYSTAL_LIFE_ESSENCE.genericStack(4), 100, inputChances);
            input(builder, "pelotrio_nether_un/input_4", fluid("astralsorcery.liquidstarlight", 4000), 100, inputChances);
            output(builder, "pelotrio_nether_un/output_0", item(Items.GOLD_NUGGET, 0, 32), 79, outputs);
            output(builder, "pelotrio_nether_un/output_1", item(Items.GOLD_INGOT, 0, 8), 21, outputs);
            output(builder, "pelotrio_nether_un/output_2", item(Items.MAGMA_CREAM, 0, 64), 53, outputs);
            output(builder, "pelotrio_nether_un/output_3", item(Items.GHAST_TEAR, 0, 4), 33, outputs);
            output(builder, "pelotrio_nether_un/output_4", item(Items.BLAZE_ROD, 0, 16), 67, outputs);
            output(builder, "pelotrio_nether_un/output_5", item(TinkerCommons.materials, 17, 8), 49, outputs);
            output(builder, "pelotrio_nether_un/output_6", item(Items.SKULL, 1, 2), 11, outputs);
            output(builder, "pelotrio_nether_un/output_7", item(Items.NETHER_STAR, 0, 1), 0.5, outputs);
            var recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "pelotrio_ritual");
        }
        {
            var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_end"), 1800);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            var inputChances = new ObjectArrayList<ResourceChance>();
            catalysts(builder, "pelotrio_end", outputs, inputChances);
            input(builder, "pelotrio_end/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 1, inputChances);
            input(builder, "pelotrio_end/input_1", item(DAFeatures.chaoticEnergyCore, 0, 2), 0, inputChances);
            input(builder, "pelotrio_end/input_2", item(DMLRegistry.getLivingMatter("extraterrestrial").getItem(), 0, 8), 80, inputChances);
            input(builder, "pelotrio_end/input_3", fluid("gelid_enderium", 2880), 100, inputChances);
            output(builder, "pelotrio_end/output_0", item(Items.ENDER_PEARL, 0, 32), 100, outputs);
            output(builder, "pelotrio_end/output_1", item(Items.ENDER_EYE, 0, 8), 71, outputs);
            output(builder, "pelotrio_end/output_2", item(Items.SHULKER_SHELL, 0, 16), 63, outputs);
            output(builder, "pelotrio_end/output_3", item(DEFeatures.dragonHeart, 0, 1), 5, outputs);
            output(builder, "pelotrio_end/output_4", item(DEFeatures.draconiumDust, 0, 64), 72, outputs);
            var recipe = builder.build();
            recipes.add(recipe);
            research(event, recipe, "pelotrio_ritual");
        }
        var builder = new RecipeBuilder(id("pelotrio_ritual/pelotrio_end_un"), 1800);
        var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
        var inputChances = new ObjectArrayList<ResourceChance>();
        catalysts(builder, "pelotrio_end_un", outputs, inputChances);
        input(builder, "pelotrio_end_un/input_0", RegistryExtended.MEDAL_RADIANT_VIVID.genericStack(1), 0, inputChances);
        input(builder, "pelotrio_end_un/input_1", item(DAFeatures.chaoticEnergyCore, 0, 2), 0, inputChances);
        input(builder, "pelotrio_end_un/input_2", item(DMLRegistry.getLivingMatter("extraterrestrial").getItem(), 0, 8), 80, inputChances);
        input(builder, "pelotrio_end_un/input_3", item(RedstoneRepositoryItems.itemMaterial, 1, 20), 100, inputChances);
        input(builder, "pelotrio_end_un/input_4", fluid("astralsorcery.liquidstarlight", 2880), 100, inputChances);
        output(builder, "pelotrio_end_un/output_0", item(Items.ENDER_PEARL, 0, 32), 100, outputs);
        output(builder, "pelotrio_end_un/output_1", item(Items.ENDER_EYE, 0, 8), 71, outputs);
        output(builder, "pelotrio_end_un/output_2", item(Items.SHULKER_SHELL, 0, 16), 63, outputs);
        output(builder, "pelotrio_end_un/output_3", item(DEFeatures.dragonHeart, 0, 1), 5, outputs);
        output(builder, "pelotrio_end_un/output_4", item(DEFeatures.draconiumDust, 0, 64), 72, outputs);
        var recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "pelotrio_ritual");
        register(event, new DefaultRecipePool(PelotrioRitualMachine.POOL_ID, "tile.novaeng_core.pelotrio_ritual.name", recipes));
    }

    private static ResourceRequirement material(GenericStack stack, ResourceChance chance) {
        boolean item = stack.what() instanceof AEItemKey;
        return new ResourceRequirement(item ? ObjectLists.emptyList() : ObjectLists.singleton(stack),
            ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), false, chance, null,
            ObjectLists.emptyList(), item ? ObjectLists.singleton(new DynamicInputGroup(
            ResourceMatchers.ITEM_ONLY, stack.what(), stack.amount(), ObjectLists.singleton(stack.what()), Integer.MAX_VALUE))
            : ObjectLists.emptyList());
    }

    private static void input(RecipeBuilder builder, String name, GenericStack stack, double percent, List<ResourceChance> inputChances) {
        if (percent == 0) {
            builder.addRequirement(RecipeRequirements.RESOURCE_PRESENCE.requirement(id("pelotrio_ritual/" + name),
                new ResourcePresenceRequirement(material(stack, ResourceChance.ALWAYS))));
        } else {
            var chance = new ResourceChance(percent,
                stack.what() instanceof AEItemKey && percent < 100 ? id("pelotrio_ritual/" + name + "/chance") : null);
            if (chance.attribute() != null) inputChances.add(chance);
            builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("pelotrio_ritual/" + name), material(stack, chance)));
        }
    }

    private static void output(RecipeBuilder builder, String name, GenericStack stack, double percent,
                               List<RecipeRequirement<ResourceRequirement>> outputs) {
        var requirement = RecipeRequirements.RESOURCES.requirement(id("pelotrio_ritual/" + name),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(stack), false, new ResourceChance(percent, null), null));
        outputs.add(requirement);
        builder.addRequirement(requirement);
    }

    private static void catalysts(RecipeBuilder builder, String name, List<RecipeRequirement<ResourceRequirement>> outputs, List<ResourceChance> inputChances) {
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("pelotrio_ritual/" + name + "/vorux"),
            new SelectiveRequirement(ObjectLists.singleton(presence("pelotrio_ritual/" + name + "/vorux_medal",
                RegistryExtended.MEDAL_CHAOTIC_DEVOUR.genericStack(1))),
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("pelotrio_ritual/vorux"), CallbackThread.ASYNC, context -> {
                    // This modifier changes the probability of consuming the ingredient.
                    for (var chance : inputChances) {
                        // The old probability saturates at 100%; PE also supports values above 100.
                        double factor = Math.min(2, 100 / chance.percent());
                        context.putProcessAttributeModifier(chance.attribute(),
                            new NumericAttributeModifier("vorux_consumption", factor - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
                    }
                    multiplyOutputs(context, outputs, "vorux", 2);
                })))));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("pelotrio_ritual/" + name + "/alcara"),
            new SelectiveRequirement(ObjectLists.singleton(presence("pelotrio_ritual/" + name + "/alcara_medal",
                RegistryExtended.MEDAL_CHAOTIC_INVERT.genericStack(1))),
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("pelotrio_ritual/alcara"), CallbackThread.ASYNC, context -> {
                    context.mulProcessSpeed("alcara_speed", 2);
                    multiplyOutputs(context, outputs, "alcara", 0.75);
                })))));
    }

    private static void multiplyOutputs(SelectiveContext context, List<RecipeRequirement<ResourceRequirement>> outputs,
                                        String layer, double factor) {
        var overlays = RecipeOverlays.getOrCreate(context.process());
        for (var requirement : outputs) {
            var scaled = new ObjectArrayList<GenericStack>();
            for (var stack : overlays.resolve(requirement).payload().outputs()) {
                scaled.add(new GenericStack(stack.what(), Math.round(stack.amount() * factor)));
            }
            context.putRequirementOverlay(requirement, layer, RecipeOverlayTypes.RESOURCE_IO,
                new ResourceRequirementPatch(null, null, null, scaled, -1));
        }
    }
}

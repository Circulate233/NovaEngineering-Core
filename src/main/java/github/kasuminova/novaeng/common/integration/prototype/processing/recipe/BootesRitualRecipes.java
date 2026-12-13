package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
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
import com.pam.harvestcraft.item.ItemRegistry;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BootesRitualMachine;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import morph.avaritia.init.ModItems;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerCommons;
import vazkii.botania.common.block.ModBlocks;
import xy177.farmersfuturedelight.common.registry.FFDItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.itemInput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BootesRitualRecipes {
    private BootesRitualRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        {
            String name = "bootes_omniseed";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 300);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.MEDAL_RADIANT_BOOTES.genericStack(1), 0);
            ore(builder, id("bootes_ritual/" + name + "/input_1"), "seedWheat", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_2"), "seedPumpkin", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_3"), "seedMelon", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_4"), "seedBeetroot", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_5"), "seedSweetBerry", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_6"), "cropCarrot", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_7"), "cropPotato", 64);
            ore(builder, id("bootes_ritual/" + name + "/input_8"), "cropApple", 64);
            input(builder, name + "/input_9", fluid("astralsorcery.liquidstarlight", 32_000), 100);
            output(builder, name + "/output_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(1), 100, outputs);
            addRecipe(event, recipes, builder);
        }
        {
            String name = "bootes_overworld";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 400);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(1), 0);
            input(builder, name + "/input_1", item(DMLRegistry.getLivingMatter("overworldian").getItem(), 0, 1), 1);
            input(builder, name + "/input_2", RegistryPackItems.BOOTES_STAR_MAP.genericStack(1), 0);
            input(builder, name + "/input_3", item(Items.DIAMOND_SWORD, 0, 1), 0);
            input(builder, name + "/input_4", fluid("astralsorcery.liquidstarlight", 300), 100);
            output(builder, name + "/output_0", item(Blocks.PUMPKIN, 0, 4), 95, outputs);
            output(builder, name + "/output_1", item(Items.MELON, 0, 4), 83, outputs);
            output(builder, name + "/output_2", item(Items.WHEAT, 0, 8), 79, outputs);
            output(builder, name + "/output_3", item(Items.CARROT, 0, 8), 74, outputs);
            output(builder, name + "/output_4", item(Items.POTATO, 0, 8), 82, outputs);
            output(builder, name + "/output_5", item(Blocks.RED_MUSHROOM, 0, 6), 69, outputs);
            output(builder, name + "/output_6", item(Blocks.BROWN_MUSHROOM, 0, 6), 69, outputs);
            output(builder, name + "/output_7", item(Blocks.CACTUS, 0, 4), 57, outputs);
            output(builder, name + "/output_8", item(Items.APPLE, 0, 16), 86, outputs);
            output(builder, name + "/output_9", item(Items.BEETROOT, 0, 12), 77, outputs);
            output(builder, name + "/output_10", item(FFDItems.SWEET_BERRIES, 0, 24), 49, outputs);
            output(builder, name + "/output_11", item(FFDItems.BAMBOO, 0, 16), 97, outputs);
            chamaeleon(builder, name, outputs);
            horologium(builder, name, 0.5);
            addRecipe(event, recipes, builder);
        }
        {
            String name = "bootes_weide";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 1_000);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(1), 0);
            input(builder, name + "/input_1", item(DMLRegistry.getLivingMatter("overworldian").getItem(), 0, 16), 5);
            input(builder, name + "/input_2", RegistryPackItems.BOOTES_STAR_MAP.genericStack(1), 0);
            input(builder, name + "/input_3", fluid("astralsorcery.liquidstarlight", 600), 80);
            output(builder, name + "/output_0", item(Items.RABBIT, 0, 16), 45, outputs);
            output(builder, name + "/output_1", item(Items.MUTTON, 0, 16), 50, outputs);
            output(builder, name + "/output_2", item(ItemRegistry.venisonrawItem, 0, 16), 37, outputs);
            output(builder, name + "/output_3", item(ItemRegistry.turkeyrawItem, 0, 16), 65, outputs);
            output(builder, name + "/output_4", item(Items.FISH, 0, 32), 57, outputs);
            output(builder, name + "/output_5", item(ItemRegistry.duckrawItem, 0, 16), 42, outputs);
            output(builder, name + "/output_6", item(Items.CHICKEN, 0, 16), 82, outputs);
            output(builder, name + "/output_7", item(ModItems.cosmic_meatballs, 0, 2), 0.1, outputs);
            chamaeleon(builder, name, outputs);
            horologium(builder, name, 0.66);
            addRecipe(event, recipes, builder);
        }
        {
            String name = "bootes_nether";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 600);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(1), 0);
            input(builder, name + "/input_1", item(DMLRegistry.getLivingMatter("hellish").getItem(), 0, 1), 1);
            input(builder, name + "/input_2", RegistryPackItems.BOOTES_STAR_MAP.genericStack(1), 0);
            input(builder, name + "/input_3", fluid("astralsorcery.liquidstarlight", 350), 100);
            output(builder, name + "/output_0", item(Blocks.RED_MUSHROOM, 0, 16), 79, outputs);
            output(builder, name + "/output_1", item(Blocks.BROWN_MUSHROOM, 0, 16), 79, outputs);
            output(builder, name + "/output_2", item(Blocks.NETHER_WART, 0, 24), 63, outputs);
            output(builder, name + "/output_3", item(TinkerCommons.edibles, 3, 16), 80, outputs);
            output(builder, name + "/output_4", item(FFDItems.WITHER_ROSE, 0, 8), 45, outputs);
            chamaeleon(builder, name, outputs);
            horologium(builder, name, 0.66);
            addRecipe(event, recipes, builder);
        }
        {
            String name = "bootes_end";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 800);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(1), 0);
            input(builder, name + "/input_1", item(DMLRegistry.getLivingMatter("extraterrestrial").getItem(), 0, 1), 2);
            input(builder, name + "/input_2", RegistryPackItems.BOOTES_STAR_MAP.genericStack(1), 0);
            input(builder, name + "/input_3", fluid("astralsorcery.liquidstarlight", 400), 100);
            output(builder, name + "/output_0", item(Items.CHORUS_FRUIT, 0, 32), 61, outputs);
            output(builder, name + "/output_1", item(Blocks.CHORUS_FLOWER, 0, 8), 42, outputs);
            chamaeleon(builder, name, outputs);
            horologium(builder, name, 0.75);
            addRecipe(event, recipes, builder);
        }
        {
            String name = "bootes_avaritia";
            var builder = new RecipeBuilder(id("bootes_ritual/" + name), 1_200);
            var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
            input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(64), 0);
            input(builder, name + "/input_1", RegistryExtended.MEDAL_RADIANT_BOOTES.genericStack(16), 0);
            taggedPresence(builder, name + "/input_2",
                taggedItem(ModBlocks.specialFlower, 0, 4, tag -> tag.setString("type", "asgardandelion")));
            input(builder, name + "/input_3", RegistryPackItems.LIFE_REGENERATION_CORE.genericStack(4), 0);
            input(builder, name + "/input_4", item(ModItems.resource, 4, 8), 80);
            input(builder, name + "/input_5", fluid("astralsorcery.liquidstarlight", 16_000), 100);
            output(builder, name + "/output_0", item(ModItems.cosmic_meatballs, 0, 32), 84, outputs);
            output(builder, name + "/output_1", item(ModItems.ultimate_stew, 0, 6), 42, outputs);
            addRecipe(event, recipes, builder);
        }
        String name = "bootes_pietime";
        var builder = new RecipeBuilder(id("bootes_ritual/" + name), 12_000);
        var outputs = new ObjectArrayList<RecipeRequirement<ResourceRequirement>>();
        input(builder, name + "/input_0", RegistryExtended.SEED_OMNIPOTENT.genericStack(4), 0);
        input(builder, name + "/input_1", RegistryExtended.MEDAL_RADIANT_BOOTES.genericStack(1), 0);
        input(builder, name + "/input_2", RegistryPackItems.LIFE_REGENERATION_CORE.genericStack(1), 0);
        input(builder, name + "/input_3", fluid("milk", 8_000), 100);
        output(builder, name + "/output_0", item(Items.PUMPKIN_PIE, 0, 64), 100, outputs);
        output(builder, name + "/output_1", RegistryExtended.PIE_CHOCOLATE.genericStack(64), 100, outputs);
        output(builder, name + "/output_2", RegistryExtended.PIE_APPLE.genericStack(64), 100, outputs);
        output(builder, name + "/output_3", RegistryExtended.PIE_SHEPHERDS.genericStack(64), 100, outputs);
        output(builder, name + "/output_4", RegistryExtended.PIE_SWEET_BERRY_CHEESECAKE.genericStack(64), 100, outputs);
        output(builder, name + "/output_5", item(ItemRegistry.patreonpieItem, 0, 64), 100, outputs);
        output(builder, name + "/output_6", item(ItemRegistry.meatfeastpizzaItem, 0, 4), 10, outputs);
        addRecipe(event, recipes, builder);
        register(event, new DefaultRecipePool(BootesRitualMachine.POOL_ID,
            "tile.novaeng_core.bootes_ritual.name", recipes));
    }

    private static void addRecipe(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes, RecipeBuilder builder) {
        var recipe = builder.build();
        recipes.add(recipe);
        research(event, recipe, "bootes_ritual");
    }

    private static ResourceRequirement material(GenericStack stack, ResourceChance chance) {
        boolean item = stack.what() instanceof AEItemKey;
        return new ResourceRequirement(item ? ObjectLists.emptyList() : ObjectLists.singleton(stack),
            ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), false, chance, null,
            ObjectLists.emptyList(), item ? ObjectLists.singleton(new DynamicInputGroup(
            ResourceMatchers.ITEM_ONLY, stack.what(), stack.amount(), ObjectLists.singleton(stack.what()), Integer.MAX_VALUE))
            : ObjectLists.emptyList());
    }

    private static void input(RecipeBuilder builder, String name, GenericStack stack, double chance) {
        var requirementId = id("bootes_ritual/" + name);
        if (chance == 0) {
            builder.addRequirement(RecipeRequirements.RESOURCE_PRESENCE.requirement(requirementId,
                new ResourcePresenceRequirement(material(stack, ResourceChance.ALWAYS))));
            return;
        }
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(requirementId,
            material(stack, new ResourceChance(chance, null))));
    }

    private static void taggedPresence(RecipeBuilder builder, String name, GenericStack stack) {
        var requirementId = id("bootes_ritual/" + name);
        var matchingBuilder = new RecipeBuilder(requirementId, 0);
        itemInput(matchingBuilder, requirementId, stack);
        builder.addRequirement(RecipeRequirements.RESOURCE_PRESENCE.requirement(requirementId,
            new ResourcePresenceRequirement(matchingBuilder.resources(requirementId))));
    }

    private static void output(RecipeBuilder builder, String name, GenericStack stack, double chance,
                               ObjectArrayList<RecipeRequirement<ResourceRequirement>> outputs) {
        var requirement = RecipeRequirements.RESOURCES.requirement(id("bootes_ritual/" + name),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(stack), false, new ResourceChance(chance, null), null));
        builder.addRequirement(requirement);
        outputs.add(requirement);
    }

    private static void chamaeleon(RecipeBuilder builder, String name,
                                   ObjectArrayList<RecipeRequirement<ResourceRequirement>> outputs) {
        var candidate = presence("bootes_ritual/" + name + "/chamaeleon_presence",
            RegistryExtended.MEDAL_RADIANT_CHAMAELEON.genericStack(1));
        var modifier = new SelectiveModifierDescriptor(id("bootes_ritual/chamaeleon"), CallbackThread.ASYNC,
            context -> multiplyOutputs(context, outputs));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("bootes_ritual/" + name + "/chamaeleon"),
            new SelectiveRequirement(ObjectLists.singleton(candidate), ObjectLists.singleton(modifier))));
    }

    private static void horologium(RecipeBuilder builder, String name, double durationModifier) {
        var candidate = presence("bootes_ritual/" + name + "/horologium_presence",
            RegistryExtended.MEDAL_RADIANT_HOROLOGIUM.genericStack(1));
        var modifier = new SelectiveModifierDescriptor(id("bootes_ritual/horologium"), CallbackThread.ASYNC,
            context -> context.mulProcessSpeed("horologium_speed", 1D / durationModifier));
        builder.addRequirement(RecipeRequirements.SELECTIVE.requirement(id("bootes_ritual/" + name + "/horologium"),
            new SelectiveRequirement(ObjectLists.singleton(candidate), ObjectLists.singleton(modifier))));
    }

    private static void multiplyOutputs(SelectiveContext context,
                                        ObjectArrayList<RecipeRequirement<ResourceRequirement>> outputs) {
        var overlays = RecipeOverlays.getOrCreate(context.process());
        for (var requirement : outputs) {
            var scaled = new ObjectArrayList<GenericStack>();
            for (var stack : overlays.resolve(requirement).payload().outputs()) {
                scaled.add(new GenericStack(stack.what(), Math.round(stack.amount() * 2)));
            }
            context.putRequirementOverlay(requirement, "chamaeleon", RecipeOverlayTypes.RESOURCE_IO,
                new ResourceRequirementPatch(null, null, null, scaled, -1));
        }
    }
}

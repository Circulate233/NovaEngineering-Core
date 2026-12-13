package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.machine.attribute.AttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.NumericAttributeModifier;
import com.circulation.prototype_eng.api.machine.attribute.StandardMachineAttributes;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeOutputEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.CatalystRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveContext;
import com.circulation.prototype_eng.api.recipe.selective.SelectiveModifierDescriptor;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.AlfheimPortalMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class AlfheimPortalRecipes {
    private static final ResourceLocation RESOURCES = id("alfheim_portal/resources");
    private static final ResourceLocation INPUT_CHANCE = id("alfheim_portal/input_chance");
    private static final ResourceLocation OUTPUT_CHANCE = id("alfheim_portal/output_chance");
    private static final ResourceLocation OUTPUT_AMOUNT = id("alfheim_portal/output_amount");

    private AlfheimPortalRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        recipes.add(add(charge("charge", false).addInput(RESOURCES, mana(100_000))
                                               .parallelismSelection(process -> process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_PARALLELISM,
                                                   Math.max(1, AlfheimPortalMachine.chargeParallelism(process.owner())))), line("novaeng.alfheim_portal.jei.charge")).build());
        recipes.add(add(charge("eternal_pool", true).addRequirement(presence("alfheim_portal/eternal_pool", item(ModBlocks.pool, 1, 1))),
            line("novaeng.alfheim_portal.jei.fill")).build());
        recipes.add(add(charge("asgard", true).addRequirement(presence("alfheim_portal/asgard",
                taggedItem(ModBlocks.specialFlower, 0, 1, tag -> tag.setString("type", "asgardandelion")))),
            line("novaeng.alfheim_portal.jei.fill")).build());

        recipes.add(trade("dreamwood", 500, item(ModBlocks.livingwood, 0, 1), item(ModBlocks.dreamwood, 0, 1)));
        recipes.add(trade("elementium_block", 4_500, item(ModBlocks.storage, 0, 2), item(ModBlocks.storage, 2, 1)));
        recipes.add(trade("dragonstone_block", 9_000, item(ModBlocks.storage, 3, 1), item(ModBlocks.storage, 4, 1)));
        recipes.add(trade("elementium", 500, item(ModItems.manaResource, 0, 2), item(ModItems.manaResource, 7, 1)));
        recipes.add(trade("dragonstone", 500, item(ModItems.manaResource, 1, 1), item(ModItems.manaResource, 8, 1)));
        recipes.add(trade("pixie_dust", 1_000, item(ModItems.manaResource, 2, 1), item(ModItems.manaResource, 9, 1)));
        recipes.add(trade("quartz", 500, item(Items.QUARTZ, 0, 1), item(ModItems.quartz, 5, 1)));
        recipes.add(trade("elfglass", 500, item(ModBlocks.manaGlass, 0, 1), item(ModBlocks.elfGlass, 0, 1)));
        recipes.add(trade("lens", 5_000_000, item(com.meteor.extrabotany.common.item.ModItems.rewardbags, 0, 25), lens()));
        var eternity = taggedItem(com.meteor.extrabotany.common.item.ModItems.silenteternity, 0, 1, _ -> {
        });
        recipes.add(trade("eternity_from_bags", 10_000_000, item(com.meteor.extrabotany.common.item.ModItems.rewardbags, 0, 50), eternity));
        recipes.add(trade("eternity_from_orichalcos", 10_000_000, item(com.meteor.extrabotany.common.block.ModBlocks.orichalcosblock, 0, 1), eternity));

        recipes.add(rite("gaia", 600_000, item(ModItems.manaResource, 4, 1),
            product(item(ModItems.manaResource, 5, 8), 100), product(item(ModItems.manaResource, 14, 1), 25)));
        recipes.add(rite("gaia_ii", 1_000_000, item(ModItems.manaResource, 14, 1),
            product(item(ModItems.manaResource, 5, 12), 100), product(item(ModItems.dice, 0, 1), 100),
            product(item(com.meteor.extrabotany.common.item.ModItems.material, 6, 1), 25)));
        recipes.add(rite("extrabotany_gaia", 1_600_000, item(com.meteor.extrabotany.common.item.ModItems.material, 6, 1),
            product(item(com.meteor.extrabotany.common.item.ModItems.material, 3, 1), 100), product(item(com.meteor.extrabotany.common.item.ModItems.material, 3, 1), 50)));
        recipes.add(rite("extrabotany_gaia_ii", 2_200_000, item(com.meteor.extrabotany.common.item.ModItems.material, 9, 1),
            product(item(com.meteor.extrabotany.common.item.ModItems.material, 3, 2), 100), product(item(com.meteor.extrabotany.common.item.ModItems.rewardbags, 0, 3), 100),
            product(lens(), 2), product(item(com.meteor.extrabotany.common.item.ModItems.godcore, 2, 1), 1)));
        register(event, new DefaultRecipePool(AlfheimPortalMachine.POOL_ID, AlfheimPortalMachine.TITLE, recipes));
    }

    private static RecipeBuilder charge(String name, boolean infinite) {
        return new RecipeBuilder(id("alfheim_portal/" + name), 20).recipeGroups(ObjectLists.singleton(AlfheimPortalMachine.CHARGE))
                                                                  .parallelismSelection(RecipeParallelismSelection.fixed(1))
                                                                  .onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, start -> AlfheimPortalMachine.charge(start, infinite));
    }

    private static RecipeBuilder purchase(String name, int duration, long cost) {
        return add(new RecipeBuilder(id("alfheim_portal/" + name), duration).recipeGroups(ObjectLists.singleton(AlfheimPortalMachine.TRADE))
                                                                            .maxConcurrentThreads(1).onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, start -> AlfheimPortalMachine.buy(start, cost)),
            line("novaeng.alfheim_portal.jei.cost", cost), line("novaeng.alfheim_portal.jei.link_required"));
    }

    private static MachineRecipe trade(String name, long cost, GenericStack material, GenericStack result) {
        return purchase(name, 20, cost).addInput(RESOURCES, material).addOutput(RESOURCES, result)
                                       .parallelismSelection(process -> process.attributes().setResolvedBase(StandardMachineAttributes.PROCESS_PARALLELISM,
                                           Math.min(Math.max(1, process.attributes().value(StandardMachineAttributes.PROCESS_PARALLELISM)),
                                               Math.max(1, AlfheimPortalMachine.tradeParallelism(process.owner(), cost)))))
                                       .build();
    }

    private static MachineRecipe rite(String name, long cost, GenericStack material, Product... products) {
        var builder = purchase(name, 1600, cost).parallelismSelection(RecipeParallelismSelection.fixed(1))
                                                .addRequirement(RecipeRequirements.RESOURCES.requirement(RESOURCES, new ResourceRequirement(
                                                    ObjectLists.singleton(material), ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                                                    false, new ResourceChance(100, INPUT_CHANCE), null)));
        for (int index = 0; index < products.length; index++) {
            var product = products[index];
            builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("alfheim_portal/" + name + "/output_" + index),
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                    ObjectLists.singleton(product.stack), false, new ResourceChance(product.chance, OUTPUT_CHANCE), null)));
        }
        return builder
            .addRequirement(CatalystRequirement.of(id("alfheim_portal/crystal_catalyst"), RegistryPackItems.MANA_CRYSTAL_3.genericStack(1), 5,
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("alfheim_portal/crystal"), CallbackThread.ASYNC, context -> {
                    scale(context, INPUT_CHANCE, 0.8);
                    scale(context, OUTPUT_CHANCE, 1.3);
                    scale(context, OUTPUT_AMOUNT, 1.3);
                }))))
            .addRequirement(CatalystRequirement.of(id("alfheim_portal/orichalcos_catalyst"), RegistryPackItems.DATA_MODEL_ORICHALCOS.genericStack(1), 0,
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("alfheim_portal/orichalcos"), CallbackThread.ASYNC, context -> {
                    context.mulProcessSpeed("alfheim_portal/orichalcos", 2);
                    scale(context, INPUT_CHANCE, 0.2);
                }))))
            .addRequirement(CatalystRequirement.of(id("alfheim_portal/life_catalyst"), RegistryPackItems.LIFE_REGENERATION_CORE.genericStack(1), 0,
                ObjectLists.singleton(new SelectiveModifierDescriptor(id("alfheim_portal/life"), CallbackThread.ASYNC, context -> {
                    context.mulProcessSpeed("alfheim_portal/life", 1 / 0.66);
                    scale(context, OUTPUT_AMOUNT, 2);
                }))))
            .onEvent(RecipeOutputEvent.class, CallbackThread.ASYNC, output -> {
                double factor = output.process().attributes().value(OUTPUT_AMOUNT, 1);
                if (factor == 1) return;
                var outputs = output.outputs();
                for (int index = 0; index < outputs.size(); index++) {
                    var stack = outputs.get(index);
                    outputs.set(index, new GenericStack(stack.what(), Math.round(stack.amount() * factor)));
                }
            }).build();
    }

    private static void scale(SelectiveContext context, ResourceLocation attribute, double factor) {
        context.putProcessAttributeModifier(attribute, new NumericAttributeModifier(context.modifierId().toString(),
            factor - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static GenericStack lens() {
        return taggedItem(com.meteor.extrabotany.common.item.ModItems.lens, 6, 1, _ -> {
        });
    }

    private static Product product(GenericStack stack, int chance) {
        return new Product(stack, chance);
    }

    private record Product(GenericStack stack, int chance) {
    }
}

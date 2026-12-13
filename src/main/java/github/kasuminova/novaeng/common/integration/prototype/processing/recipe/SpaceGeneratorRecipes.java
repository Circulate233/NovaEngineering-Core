package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.core.definitions.AEItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import com.circulation.prototype_eng.api.recipe.event.RecipeCheckEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeFinishEvent;
import com.circulation.prototype_eng.api.recipe.event.RecipeStartEvent;
import com.circulation.prototype_eng.api.recipe.process.ProcessResult;
import com.circulation.prototype_eng.api.recipe.scanning.RecipeParallelismSelection;
import com.circulation.prototype_eng.api.scheduler.CallbackThread;
import github.kasuminova.novaeng.common.handler.OreHandler;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.SpaceGeneratorState;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SpaceGeneratorMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import morph.avaritia.recipe.AvaritiaRecipeManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class SpaceGeneratorRecipes {
    private static final String[] PRODUCT_PREFIXES = {"ingot", "gem", "dust"};
    private static final ResourceLocation RESOURCES = id("space_generator/resources");
    private static final ResourceLocation ENERGY = id("space_generator/energy");

    private SpaceGeneratorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        var products = new ObjectArrayList<SpaceGeneratorState.Product>();
        for (var name : OreDictionary.getOreNames()) {
            if (!name.startsWith("ore") || !nonempty(name)) continue;
            String type = name.substring(3);
            if (type.equals("Aluminum")) continue;
            String output = product(type);
            if (output == null) continue;
            var singularity = singularity(type);
            long cost = 0;
            if (singularity != null) {
                var source = AvaritiaRecipeManager.getCompressorRecipeFromResult(((AEItemKey) singularity.what()).toStack(1));
                if (source != null) cost = (long) source.getCost() * (type.equals("Quartz") ? 4 : 9);
            }
            products.add(new SpaceGeneratorState.Product("Ore" + type, preferred(output), singularity, cost));
            SpaceGeneratorState.registerOre(name, type, 1, 1);
            if (nonempty("rawOre" + type)) SpaceGeneratorState.registerOre("rawOre" + type, type, 3, 2);
            if (nonempty("rawOreGem" + type)) SpaceGeneratorState.registerOre("rawOreGem" + type, type, 1, 1);
        }
        for (var name : OreDictionary.getOreNames()) {
            if (!name.startsWith("singularity") || name.equals("singularity") || !nonempty(name)) continue;
            String type = name.substring(11);
            var stack = preferred(name);
            var source = AvaritiaRecipeManager.getCompressorRecipeFromResult(((AEItemKey) stack.what()).toStack(1));
            String product = product(type);
            if (source == null || product == null) continue;
            int cost = source.getCost(), factor = type.equals("Quartz") ? 4 : 9;
            for (int alternate = 1; alternate <= 3; alternate++) {
                String material = switch (alternate) {
                    case 1 -> "block" + type;
                    case 2 -> product;
                    default -> "nugget" + type;
                };
                if (!nonempty(material)) continue;
                long amount = switch (alternate) {
                    case 1 -> cost;
                    case 2 -> (long) factor * cost;
                    default -> 9L * factor * cost;
                };
                var builder = ordinary("singularity/compress/" + type + "/" + alternate, 20, 2);
                ore(builder, RESOURCES, material, amount).energy(ENERGY, 0, 100_000_000, 0, 0).addOutput(RESOURCES, stack);
                recipes.add(builder.build());
            }
            recipes.add(ordinary("singularity/decompress/" + type, 20, 2)
                .energy(ENERGY, 0, 100_000_000, 0, 0).addInput(RESOURCES, stack)
                .addOutput(RESOURCES, new GenericStack(preferred(product).what(), factor * Math.round(.7 * cost))).build());
        }
        SpaceGeneratorState.products(products);
        var finalize = ordinary("hxzk3", 1, 3)
            .recipeGroups(ObjectLists.singleton(SpaceGeneratorMachine.CORE))
            .parallelismSelection(RecipeParallelismSelection.fixed(1))
            .onResults(CallbackThread.ASYNC, (process, _, outputs) -> {
                outputs.clear();
                SpaceGeneratorState.get(process.owner()).appendOutputs(outputs);
            }).onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, finish -> {
                SpaceGeneratorState.change(finish, SpaceGeneratorState::clearOutputs);
                return ProcessResult.SUCCESS;
            });
        recipes.addFirst(RecipeInformation.add(finalize, line("novaeng.space_generator.jei.finalize")).build());
        var oreCore = ordinary("hxzk1", 2_000, 0).recipeGroups(ObjectLists.singleton(SpaceGeneratorMachine.CORE))
                                                 .parallelismSelection(RecipeParallelismSelection.fixed(1));
        ore(oreCore, RESOURCES, "singularity", 1).addInput(RESOURCES, item(AEItems.SINGULARITY.item(), 0, 1));
        oreCore.onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, start -> {
            SpaceGeneratorState.change(start, state -> state.mode(1));
            return ProcessResult.SUCCESS;
        }).onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, finish -> {
            SpaceGeneratorState.change(finish, SpaceGeneratorState::finishOre);
            return ProcessResult.SUCCESS;
        });
        var oreRecipe = RecipeInformation.add(oreCore, line("novaeng.space_generator.jei.ore_core"),
            line("novaeng.space_generator.jei.ore_ratio"), line("novaeng.space_generator.jei.ore_yield")).build();
        recipes.add(oreRecipe);
        compute(event, oreRecipe, 1_500);
        var singularityCore = ordinary("hxzk2", 2_000, 0).recipeGroups(ObjectLists.singleton(SpaceGeneratorMachine.CORE))
                                                         .parallelismSelection(RecipeParallelismSelection.fixed(1)).addInput(RESOURCES, item(DEFeatures.energyStorageCore, 0, 1));
        singularityCore.onEvent(RecipeStartEvent.class, CallbackThread.ASYNC, start -> {
            SpaceGeneratorState.change(start, state -> state.mode(2));
            return ProcessResult.SUCCESS;
        }).onEvent(RecipeFinishEvent.class, CallbackThread.ASYNC, finish -> {
            SpaceGeneratorState.change(finish, state -> state.mode(0));
            return ProcessResult.SUCCESS;
        });
        var singularityRecipe = RecipeInformation.add(singularityCore, line("novaeng.space_generator.jei.energy_core")).build();
        recipes.add(singularityRecipe);
        compute(event, singularityRecipe, 500);
        var sky = ordinary("space_singularity2_skyBlock", 20, 2).energy(ENERGY, 0, 100_000_000, 0, 0);
        ore(sky, RESOURCES, "blockSkyStone", 3_000).addOutput(RESOURCES, RegistryPackItems.YUNSHI.genericStack(1));
        recipes.add(sky.build());
        var coreRecipes = new ObjectArrayList<MachineRecipe>();
        var singularityRecipes = new ObjectArrayList<MachineRecipe>();
        for (var recipe : recipes) {
            if (recipe.recipeGroups().contains(SpaceGeneratorMachine.CORE)) coreRecipes.add(recipe);
            else singularityRecipes.add(recipe);
        }
        String title = "tile.novaeng_core.space_generator.name";
        register(event, new CompositeRecipePool(SpaceGeneratorMachine.POOL_ID, title, ObjectArrayList.of(
            new DefaultRecipePool(id("space_generator/core_recipes"), title, coreRecipes),
            SimpleRecipePool.forRecipes(id("space_generator/singularity_recipes"), title, singularityRecipes))));
    }

    private static RecipeBuilder ordinary(String name, int duration, int mode) {
        return new RecipeBuilder(id("space_generator/" + name), duration)
            .recipeGroups(ObjectLists.singleton(SpaceGeneratorMachine.SINGULARITY)).maxConcurrentThreads(1)
            .onEvent(RecipeCheckEvent.class, CallbackThread.ASYNC, check -> {
                if (check.phase() == RecipeEvent.Phase.PRE && SpaceGeneratorState.get(check.machine()).mode() != mode)
                    return new ProcessResult.Blocked(mode == 0 ? "novaeng.machine.failed.work"
                        : mode == 1 ? "novaeng.space_generator.failed.item.input"
                        : mode == 2 ? "novaeng.space_generator.failed.singularity" : "novaeng.space_generator.failed.no_output");
                return ProcessResult.SUCCESS;
            });
    }

    private static boolean nonempty(String ore) {
        return !OreDictionary.getOres(ore, false).isEmpty();
    }

    private static String product(String type) {
        for (var prefix : PRODUCT_PREFIXES) {
            String name = prefix + type;
            if (nonempty(name)) return name;
        }
        return null;
    }

    private static GenericStack preferred(String ore) {
        var stack = OreHandler.OreDictHelper.getPriorityItemFromOreDict(ore);
        return new GenericStack(AEItemKey.of(stack), 1);
    }

    private static GenericStack singularity(String type) {
        return nonempty("singularity" + type) ? preferred("singularity" + type) : null;
    }
}

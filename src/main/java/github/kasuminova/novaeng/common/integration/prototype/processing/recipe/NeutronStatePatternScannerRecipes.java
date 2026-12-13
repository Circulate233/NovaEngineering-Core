package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import ae2.core.definitions.ItemDefinition;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import com.meteor.extrabotany.common.block.ModBlocks;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.NeutronStatePatternScannerMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NeutronStatePatternScannerRecipes {
    private static final ObjectList<Model> MATERIALS = ObjectList.of(
        new Model("Copper", RegistryPackItems.DATA_MODEL_COPPER),
        new Model("CrystalFlux", RegistryPackItems.DATA_MODEL_CRYSTAL_FLUX),
        new Model("Diamond", RegistryPackItems.DATA_MODEL_DIAMOND),
        new Model("ElectrumFlux", RegistryPackItems.DATA_MODEL_ELECTRUM_FLUX),
        new Model("Emerald", RegistryPackItems.DATA_MODEL_EMERALD),
        new Model("GelidEnderium", RegistryPackItems.DATA_MODEL_GELID_ENDERIUM),
        new Model("Gold", RegistryPackItems.DATA_MODEL_GOLD),
        new Model("Iridium", RegistryPackItems.DATA_MODEL_IRIDIUM),
        new Model("Iron", RegistryPackItems.DATA_MODEL_IRON),
        new Model("Lapis", RegistryPackItems.DATA_MODEL_LAPIS),
        new Model("Lead", RegistryPackItems.DATA_MODEL_LEAD),
        new Model("Nickel", RegistryPackItems.DATA_MODEL_NICKEL),
        new Model("Platinum", RegistryPackItems.DATA_MODEL_PLATINUM),
        new Model("Quartz", RegistryPackItems.DATA_MODEL_QUARTZ),
        new Model("Redstone", RegistryPackItems.DATA_MODEL_REDSTONE),
        new Model("Silver", RegistryPackItems.DATA_MODEL_SILVER),
        new Model("Tin", RegistryPackItems.DATA_MODEL_TIN));

    private NeutronStatePatternScannerRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        for (var model : MATERIALS) {
            var material = model.material();
            var path = material.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
            var output = model.output().genericStack(1);
            var block = base("block/" + path, 1200);
            ore(block, id("nsemc/resources"), "block" + material, 64);
            chance(block, output);
            add(event, recipes, block);
            if (!OreDictionary.getOres("singularity" + material, false).isEmpty()) {
                var singularity = base("singularity/" + path, 6000);
                ore(singularity, id("nsemc/resources"), "singularity" + material, 1);
                singularity.addOutput(id("nsemc/resources"), output);
                add(event, recipes, singularity);
            }
        }
        var gelid = base("gelid_gem", 1200);
        ore(gelid, id("nsemc/resources"), "blockGelidCrystal", 64);
        chance(gelid, RegistryPackItems.DATA_MODEL_GELID_GEM.genericStack(1));
        add(event, recipes, gelid);
        var orichalcos = base("orichalcos", 1200)
            .addInput(id("nsemc/resources"), item(ModBlocks.orichalcosblock, 0, 1));
        chance(orichalcos, RegistryPackItems.DATA_MODEL_ORICHALCOS.genericStack(1));
        add(event, recipes, orichalcos);
        register(event, new DefaultRecipePool(NeutronStatePatternScannerMachine.POOL_ID, "tile.novaeng_core.nsemc.name", recipes));
    }

    private static RecipeBuilder base(String path, int duration) {
        return new RecipeBuilder(id("nsemc/" + path), duration)
            .energy(id("nsemc/energy"), 0, 51_200_000, 0, 0)
            .addInput(id("nsemc/resources"), RegistryPackItems.DATA_MODEL_CARD.genericStack(1));
    }

    private static void chance(RecipeBuilder recipe, GenericStack output) {
        recipe.addRequirement(RecipeRequirements.RESOURCES.requirement(id("nsemc/model"),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(output), false, new ResourceChance(10, null), null)));
    }

    private static void add(RecipeRegistrationEvent event, ObjectArrayList<MachineRecipe> recipes, RecipeBuilder builder) {
        var recipe = builder.build();
        recipes.add(recipe);
        compute(event, recipe, 500);
    }

    private record Model(String material, ItemDefinition<?> output) {
    }
}

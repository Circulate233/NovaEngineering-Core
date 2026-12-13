package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.AEKey;
import ae2.core.definitions.AEBlocks;
import ae2.core.definitions.ItemDefinition;
import biomesoplenty.api.item.BOPItems;
import cofh.thermalfoundation.init.TFBlocks;
import cofh.thermalfoundation.init.TFItems;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.requirement.BloodMagicRequirements;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.FallingStarMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.PositionedResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation;
import github.kasuminova.novaeng.common.integration.recipes.PackMachineItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mekanism.common.MekanismBlocks;
import nc.init.NCBlocks;
import net.lrsoft.mets.manager.ItemManager;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import xy177.farmersfuturedelight.common.registry.FFDItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.research;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class FallingStarRecipes {
    private FallingStarRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>(22);
        add(event, recipes, "os", 40, 400, 8, RegistryPackItems.HUANXING1, ObjectLists.singleton(item(MekanismBlocks.BasicBlock, 0, 1).what()), 32);
        add(event, recipes, "lt", 20, 200, 4, RegistryPackItems.HUANXING2, ObjectLists.singleton(item(TFBlocks.blockStorage, 0, 1).what()), 32);
        add(event, recipes, "sts", 40, 400, 8, RegistryPackItems.HUANXING3, ObjectLists.singleton(item(AEBlocks.QUARTZ_BLOCK.item(), 0, 1).what()), 32);
        add(event, recipes, "xjsy", 5, 50, 1, RegistryPackItems.HUANXING4, ObjectLists.singleton(item(net.minecraft.init.Blocks.QUARTZ_BLOCK, 0, 1).what()), 32);
        add(event, recipes, "chk", 100, 1000, 50, RegistryPackItems.HUANXING5, ObjectLists.singleton(item(FFDItems.ANCIENT_DEBRIS, 0, 1).what()), 16);
        add(event, recipes, "mylk", 50, 500, 10, RegistryPackItems.HUANXING6, oreCandidates("blockManyullyn"), 32);
        add(event, recipes, "xz", 5, 50, 1, RegistryPackItems.HUANXING7, ObjectLists.singleton(item(TFItems.itemMaterial, 895, 1).what()), 32);
        add(event, recipes, "ct", 20, 200, 4, RegistryPackItems.HUANXING8, ObjectLists.singleton(item(net.minecraft.init.Blocks.IRON_BLOCK, 0, 1).what()), 32);
        add(event, recipes, "mt", 40, 400, 8, RegistryPackItems.HUANXING9, oreCandidates("blockCoal"), 32);
        add(event, recipes, "xc", 15, 150, 3, RegistryPackItems.HUANXING10, oreCandidates("blockEmerald"), 32);
        add(event, recipes, "qy", 30, 300, 6, RegistryPackItems.HUANXING11, ObjectLists.singleton(item("jaopca:block_blockwillowalloy", 0, 1).what()), 32);
        add(event, recipes, "met", 50, 500, 10, RegistryPackItems.HUANXING12, ObjectLists.singleton(item(ItemManager.superLapotronCrystal, 0, 1).what()), 4);
        add(event, recipes, "pl", 30, 300, 6, RegistryPackItems.HUANXING13, oreCandidates("blockPlatinum"), 32);
        add(event, recipes, "sn", 20, 200, 4, RegistryPackItems.HUANXING14, oreCandidates("blockTin"), 32);
        add(event, recipes, "nc", 20, 200, 4, RegistryPackItems.HUANXING15, ObjectLists.singleton(item(NCBlocks.quantum_computer_controller, 0, 1).what()), 8);
        add(event, recipes, "u238", 25, 250, 5, RegistryPackItems.HUANXING16, oreCandidates("blockUranium"), 32);
        add(event, recipes, "al", 50, 500, 10, RegistryPackItems.HUANXING17, ObjectLists.singleton(item(TFBlocks.blockStorage, 4, 1).what()), 32);
        add(event, recipes, "taiga", 50, 500, 10, RegistryPackItems.HUANXING18, ObjectLists.singleton(item(com.sosnitzka.taiga.Blocks.vibraniumBlock, 0, 1).what()), 16);
        add(event, recipes, "bs", 10, 100, 2, RegistryPackItems.HUANXING19, ObjectLists.singleton(item(BOPItems.biome_essence, 0, 1).what()), 4);
        add(event, recipes, "yixing", 300, 1000, 70, RegistryPackItems.HUANXING20, ObjectLists.singleton(item(PackMachineItems.PHASE_PLANET_TRACTION_TOWER_CONTROLLER, 0, 1).what()), 1);
        add(event, recipes, "kjh", 50, 500, 10, RegistryPackItems.HUANXING21, ObjectLists.singleton(item(Items.PRISMARINE_CRYSTALS, 0, 1).what()), 32);
        add(event, recipes, "yg", 10, 100, 2, RegistryPackItems.HUANXING22, ObjectLists.singleton(item(net.minecraft.init.Blocks.GLOWSTONE, 0, 1).what()), 32);
        register(event, new DefaultRecipePool(FallingStarMachine.POOL_ID, FallingStarMachine.TITLE, recipes));
    }

    private static void add(RecipeRegistrationEvent event, ObjectList<MachineRecipe> recipes,
                            String name, int duration, int computation, int chance, ItemDefinition<?> output,
                            ObjectList<AEKey> materials, long amount) {
        var builder = new RecipeBuilder(id("falling_star/" + name), duration)
            .addRequirement(BloodMagicRequirements.lifeEssence(id("falling_star/life_essence"), 0, 100_000, 0, 0))
            .addRequirement(PositionedResourceRequirement.input(id("falling_star/material"),
                FallingStarMachine::material, materials, amount))
            .addRequirement(PositionedResourceRequirement.triggerInput(id("falling_star/catalyst"),
                FallingStarMachine::catalyst, RegistryPackItems.CXYUNSHI.genericStack(1).what(), chance))
            .addOutput(id("falling_star/output"), output.genericStack(1));
        var recipe = RecipeInformation.add(builder, line("novaeng.falling_star.jei.ports"), line("novaeng.falling_star.jei.total_lp", 100_000L * duration),
            line("novaeng.falling_star.jei.cluster")).build();
        recipes.add(recipe);
        compute(event, recipe, computation);
        research(event, recipe, "zhuixing");
    }

    private static ObjectList<AEKey> oreCandidates(String name) {
        var result = new ObjectArrayList<AEKey>();
        for (var stack : OreDictionary.getOres(name, false)) {
            if (!stack.isEmpty()) result.add(AEItemKey.of(stack));
        }
        return result;
    }
}

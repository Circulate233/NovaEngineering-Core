package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirement;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ManaCollectorMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.block.ModBlocks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.mana;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ManaCollectorRecipes {
    private static final ResourceLocation ITEM_INPUT = id("mana_collector/item_input");
    private static final ResourceLocation RESOURCES = id("mana_collector/resources");
    private static final ResourceLocation ENERGY = id("mana_collector/energy");
    private static RecipePool pool;

    private ManaCollectorRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, pool());
    }

    public static RecipePool pool() {
        if (pool != null) return pool;
        var recipes = new ObjectArrayList<MachineRecipe>();

        recipes.add(new RecipeBuilder(id("mana_collector/eternal"), 20)
            .addRequirement(presence("mana_collector/eternal_pool", item(ModBlocks.pool, 1, 1)))
            .addOutputPerTick(RESOURCES, mana(10_000_000))
            .build());

        addCrystalRecipe(recipes, "mana_crystal_1", "novaeng_core:mana_crystal_1", 10,
            2_592_000, 2_400, 256_000);
        addCrystalRecipe(recipes, "mana_crystal_2", "novaeng_core:mana_crystal_2", 20,
            9_216_000, 4_800, 512_000);
        addCrystalRecipe(recipes, "mana_crystal_3", "novaeng_core:mana_crystal_3", 35,
            36_864_000, 9_600, 1_024_000);
        addCrystalRecipe(recipes, "magic_crystal", "ebwizardry:magic_crystal", 100,
            20_000, 20, 256_000);
        addCrystalRecipe(recipes, "grand_crystal", "ebwizardry:grand_crystal", 100,
            80_000, 40, 512_000);

        return pool = new DefaultRecipePool(ManaCollectorMachine.POOL_ID,
            "tile.novaeng_core.mana_collector.name", recipes);
    }

    private static void addCrystalRecipe(ObjectArrayList<MachineRecipe> recipes, String recipeName,
                                         String itemName, double consumptionChance,
                                         long totalMana, int duration, long energyPerTick) {
        recipes.add(new RecipeBuilder(id("mana_collector/" + recipeName + "/mana"), duration)
            .energy(ENERGY, 0, energyPerTick, 0, 0)
            .addRequirement(probabilisticInput(itemName, consumptionChance))
            .addOutputPerTick(RESOURCES, mana(totalMana / duration))
            .build());
    }

    private static RecipeRequirement<ResourceRequirement> probabilisticInput(String itemName, double chancePercent) {
        return RecipeRequirements.RESOURCES.requirement(ITEM_INPUT,
            new ResourceRequirement(ObjectLists.singleton(item(itemName, 0, 1)),
                ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(), false,
                new ResourceChance(chancePercent, null), null));
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.BlackDragonLotusMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class BlackDragonLotusRecipes {
    private static final ResourceLocation RESOURCES = id("black_dragon_lotus/resources");

    private BlackDragonLotusRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;
        builder = new RecipeBuilder(id("black_dragon_lotus/lotus_1"), 900);
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(1));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_1.genericStack(1));
        builder.addInput(RESOURCES, item(Blocks.CHORUS_FLOWER, 0, 8));
        builder.addOutput(RESOURCES, item(ModItems.blackLotus, 1, 16));
        bonus(builder, "lotus_1_0", 8, 50);
        bonus(builder, "lotus_1_1", 4, 25);
        recipes.add(builder.build());

        builder = new RecipeBuilder(id("black_dragon_lotus/lotus_2"), 1800);
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(3));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_2.genericStack(1));
        builder.addInput(RESOURCES, item(Blocks.CHORUS_FLOWER, 0, 20));
        builder.addOutput(RESOURCES, item(ModItems.blackLotus, 1, 32));
        bonus(builder, "lotus_2_0", 16, 50);
        bonus(builder, "lotus_2_1", 16, 25);
        recipes.add(builder.build());

        builder = new RecipeBuilder(id("black_dragon_lotus/lotus_3"), 2400);
        builder.addInput(RESOURCES, RegistryPackItems.CHARGING_CRYSTAL.genericStack(9));
        builder.addInput(RESOURCES, RegistryPackItems.MANA_CRYSTAL_3.genericStack(1));
        builder.addInput(RESOURCES, item(Blocks.CHORUS_FLOWER, 0, 64));
        builder.addOutput(RESOURCES, item(ModItems.blackLotus, 1, 64));
        bonus(builder, "lotus_3_0", 64, 75);
        bonus(builder, "lotus_3_1", 64, 50);
        bonus(builder, "lotus_3_2", 64, 25);
        recipes.add(builder.build());
        register(event, new DefaultRecipePool(BlackDragonLotusMachine.POOL_ID, "tile.novaeng_core.black_dragon_lotus.name", recipes));
    }

    private static void bonus(RecipeBuilder builder, String name, long amount, double percent) {
        builder.addRequirement(RecipeRequirements.RESOURCES.requirement(id("black_dragon_lotus/" + name),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(item(ModItems.blackLotus, 1, amount)), false, new ResourceChance(percent, null), null)));
    }
}

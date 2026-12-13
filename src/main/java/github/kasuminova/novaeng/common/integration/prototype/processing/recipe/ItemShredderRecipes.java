package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.ItemShredderMachine;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.pool.ShredderRecipePool;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import vazkii.botania.common.item.ModItems;

import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.preferredOreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.add;
import static github.kasuminova.novaeng.common.integration.prototype.processing.recipe.requirement.RecipeInformation.line;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ItemShredderRecipes {
    private static final ResourceLocation RESOURCES = id("item_shredder/resources");
    private static final ResourceLocation ENERGY = id("item_shredder/energy");

    private ItemShredderRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        register(event, new ShredderRecipePool(id("item_shredder/imported"), "tile.novaeng_core.item_shredder.name"));
        var recipes = new ObjectArrayList<MachineRecipe>();
        var cobblestone = new RecipeBuilder(id("item_shredder/cobblestone"), 20)
            .energy(ENERGY, 0, 12_800, 0, 0)
            .addRequirement(presence("item_shredder/circuit", RegistryPackItems.PROGRAMMING_CIRCUIT_A.genericStack(1)))
            .addInput(RESOURCES, item(Blocks.COBBLESTONE, 0, 18))
            .addOutput(RESOURCES, item(ItemName.crafting.getInstance(), 23, 6));
        chance(cobblestone, "dust_75", item(ItemName.crafting.getInstance(), 23, 1), 75);
        chance(cobblestone, "dust_50", item(ItemName.crafting.getInstance(), 23, 1), 50);
        chance(cobblestone, "dust_25", item(ItemName.crafting.getInstance(), 23, 1), 25);
        recipes.add(cobblestone.build());
        recipes.add(aquamarine(true));
        recipes.add(aquamarine(false));
        register(event, new DefaultRecipePool(ItemShredderMachine.POOL_ID, "tile.novaeng_core.item_shredder.name", recipes));
        var single = new ObjectArrayList<MachineRecipe>();
        single.add(new RecipeBuilder(id("item_shredder/glitch_heart"), 200)
            .energy(ENERGY, 0, 32_000, 0, 0)
            .addInput(RESOURCES, item(DMLRegistry.ITEM_GLITCH_HEART, 0, 1))
            .addOutput(RESOURCES, item(DMLRegistry.ITEM_GLITCH_FRAGMENT, 0, 4)).build());
        for (int color = 0; color < 16; color++) {
            single.add(new RecipeBuilder(id("item_shredder/petal_dye_" + color), 2)
                .energy(ENERGY, 0, 10_000, 0, 0)
                .addInput(RESOURCES, item(ModItems.petal, color, 1))
                .addOutput(RESOURCES, item(ModItems.dye, color, 2)).build());
        }
        for (var name : OreDictionary.getOreNames()) {
            if (!name.startsWith("rawOre") || name.startsWith("rawOreGem")) continue;
            var material = name.substring("rawOre".length());
            if (material.equals("Aluminum") || OreDictionary.getOres("dust" + material, false).isEmpty()
                || OreDictionary.getOres("nugget" + material, false).isEmpty()
                || OreDictionary.getOres("ore" + material, false).isEmpty()) continue;
            var dust = preferredOreOutput("dust" + material, 1).what();
            var suffix = material.toLowerCase(Locale.ROOT);
            var raw = new RecipeBuilder(id("item_shredder/raw_ore_" + suffix), 10)
                .energy(ENERGY, 0, 10_000, 0, 0)
                .addOutput(RESOURCES, new GenericStack(dust, 4));
            ore(raw, RESOURCES, name, 3);
            single.add(raw.build());
            if (OreDictionary.getOres("rawBlock" + material, false).isEmpty()) continue;
            var block = new RecipeBuilder(id("item_shredder/raw_block_" + suffix), 10)
                .energy(ENERGY, 0, 10_000, 0, 0)
                .addOutput(RESOURCES, new GenericStack(dust, 12));
            ore(block, RESOURCES, "rawBlock" + material, 1);
            single.add(block.build());
        }
        register(event, SimpleRecipePool.forRecipes(id("item_shredder/single_inputs"), "tile.novaeng_core.item_shredder.name", single));
    }

    private static MachineRecipe aquamarine(boolean sand) {
        var builder = new RecipeBuilder(id("item_shredder/aquamarine" + (sand ? "_sand" : "")), 20)
            .energy(ENERGY, 0, sand ? 25_600 : 51_200, 0, 0)
            .addRequirement(presence("item_shredder/materials",
                item(sand ? RegistryPackItems.PROGRAMMING_CIRCUIT_B : RegistryPackItems.PROGRAMMING_CIRCUIT_C, 0, 1),
                fluid("astralsorcery.liquidstarlight", 16_000), fluid("lava", 16_000)));
        if (sand) builder.addOutput(RESOURCES, item(Blocks.SAND, 0, 64));
        chance(builder, "aquamarine_75", item(ItemsAS.craftingComponent, 0, 2), 75);
        chance(builder, "aquamarine_50", item(ItemsAS.craftingComponent, 0, 2), 50);
        chance(builder, "aquamarine_25", item(ItemsAS.craftingComponent, 0, 1), 25);
        return add(builder, line("novaeng.item_shredder.jei.liquid_presence")).build();
    }

    private static void chance(RecipeBuilder recipe, String name, GenericStack output, double percent) {
        recipe.addRequirement(RecipeRequirements.RESOURCES.requirement(id("item_shredder/" + name),
            new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                ObjectLists.singleton(output), false, new ResourceChance(percent, null), null)));
    }
}

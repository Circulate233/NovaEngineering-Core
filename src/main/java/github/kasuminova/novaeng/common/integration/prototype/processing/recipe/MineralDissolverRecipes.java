package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MineralDissolverMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.preferredOreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MineralDissolverRecipes {
    private static final ResourceLocation RESOURCES = id("mineral_dissolver/resources");
    private static final ResourceLocation ENERGY = id("mineral_dissolver/energy");

    private MineralDissolverRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        for (var name : OreDictionary.getOreNames()) {
            if (!name.startsWith("rawOre") || OreDictionary.getOres(name, false).isEmpty()) continue;
            boolean gem = name.startsWith("rawOreGem");
            var material = name.substring((gem ? "rawOreGem" : "rawOre").length());
            if (material.equals("Aluminum") || OreDictionary.getOres("ore" + material, false).isEmpty()) continue;
            if (gem) {
                if (OreDictionary.getOres("gem" + material, false).isEmpty()) continue;
                switch (material) {
                    case "Lapis" -> pair(recipes, name, material, 6, oreOutput("gem" + material, 160));
                    case "Aquamarine" -> pair(recipes, name, material, 6, oreOutput("gem" + material, 96));
                    default -> pair(recipes, name, material, 5, preferredOreOutput("gem" + material, 30));
                }
            } else if (material.equals("Redstone")) {
                pair(recipes, name, material, 6, oreOutput("dustRedstone", 192));
            } else if (!OreDictionary.getOres("dust" + material, false).isEmpty()
                && !OreDictionary.getOres("nugget" + material, false).isEmpty()) {
                pair(recipes, name, material, 6, preferredOreOutput("dust" + material, 32));
            }
        }
        register(event, new DefaultRecipePool(MineralDissolverMachine.POOL_ID,
            "tile.novaeng_core.mineral_dissolver.name", recipes));
    }

    private static void pair(List<MachineRecipe> recipes, String rawOre, String material, int rawAmount, GenericStack output) {
        var suffix = material.toLowerCase(Locale.ROOT);
        var ore = base("minecraft_ore_" + suffix, output);
        ore(ore, RESOURCES, "ore" + material, 4);
        recipes.add(ore.build());
        recipes.add(base("raw_ore_" + suffix, output).addInput(RESOURCES, oreOutput(rawOre, rawAmount)).build());
    }

    private static RecipeBuilder base(String name, GenericStack output) {
        return new RecipeBuilder(id("mineral_dissolver/" + name), 10)
            .maxConcurrentThreads(1)
            .energy(ENERGY, 0, 256_000, 0, 0)
            .addInput(RESOURCES, fluid("sulfuric_acid", 100))
            .addOutput(RESOURCES, output);
    }
}

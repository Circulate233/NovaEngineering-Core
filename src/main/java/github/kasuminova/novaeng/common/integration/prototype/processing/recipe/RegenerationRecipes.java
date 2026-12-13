package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.probability.ResourceChance;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import com.circulation.prototype_eng.api.recipe.requirement.ResourceRequirement;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.RegenerationMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import singulariteam.eternalsingularity.item.EternalSingularityItem;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.presence;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class RegenerationRecipes {
    private static final String[] SINGULARITY_MATERIALS = {"Iron", "Gold", "Lapis", "Redstone", "Quartz", "Copper", "Tin",
        "Lead", "Silver", "Nickel", "Diamond", "ElectrumFlux", "Platinum", "Iridium"};
    private static final ResourceLocation RESOURCES = id("regeneration_machine/resources");
    private static final ResourceLocation ENERGY = id("regeneration_machine/energy");

    private RegenerationRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        var core = new RecipeBuilder(id("regeneration_machine/life_regeneration_core"), 720)
            .energy(ENERGY, 0, 250_000_000, 0, 0)
            .addInput(RESOURCES, item(EternalSingularityItem.instance, 0, 64))
            .addOutput(RESOURCES, RegistryPackItems.LIFE_REGENERATION_CORE.genericStack(1));
        for (var material : SINGULARITY_MATERIALS) {
            ore(core, RESOURCES, "singularity" + material, 64);
        }
        ore(core, RESOURCES, "gemCrystalRGP", 1);
        recipes.add(core.build());

        var orichalcos = base("orichalcos", 300, 15_000_000)
            .addInput(RESOURCES, item(com.meteor.extrabotany.common.item.ModItems.material, 3, 1))
            .addOutput(RESOURCES, oreOutput("ingotOrichalcos", 2));
        ore(orichalcos, RESOURCES, "eternalLifeEssence", 4);
        recipes.add(orichalcos.build());

        var awakenedDraconium = base("awakened_draconium", 200, 25_000_000)
            .addInput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1))
            .addOutput(RESOURCES, oreOutput("blockDraconiumAwakened", 8));
        ore(awakenedDraconium, RESOURCES, "blockDraconium", 8);
        recipes.add(awakenedDraconium.build());

        recipes.add(base("nether_star", 200, 125_000_000)
            .addInput(RESOURCES, item(Items.SKULL, 1, 32))
            .addOutput(RESOURCES, item(Items.NETHER_STAR, 0, 32))
            .addRequirement(RecipeRequirements.RESOURCES.requirement(id("regeneration_machine/extra_nether_stars"),
                new ResourceRequirement(ObjectLists.emptyList(), ObjectLists.emptyList(), ObjectLists.emptyList(),
                    ObjectLists.singleton(item(Items.NETHER_STAR, 0, 16)), false, new ResourceChance(50, null), null)))
            .build());

        var singularities = base("singularities", 12_000, 250_000_000)
            .addRequirement(presence("regeneration_machine/purple_crystals", RegistryPackItems.CRYSTALPURPLE.genericStack(16)));
        for (int meta = 0; meta < 15; meta++) {
            singularities.addOutput(RESOURCES, item(morph.avaritia.init.ModItems.singularity, meta, 4));
        }
        recipes.add(singularities.build());
        register(event, new DefaultRecipePool(RegenerationMachine.POOL_ID,
            "tile.novaeng_core.regeneration_machine.name", recipes));
    }

    private static RecipeBuilder base(String name, int duration, long energy) {
        return new RecipeBuilder(id("regeneration_machine/" + name), duration)
            .energy(ENERGY, 0, energy, 0, 0)
            .addRequirement(presence("regeneration_machine/core", RegistryPackItems.LIFE_REGENERATION_CORE.genericStack(1)));
    }
}

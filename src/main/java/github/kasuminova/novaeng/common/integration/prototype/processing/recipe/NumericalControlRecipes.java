package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.recipe.CompositeRecipePool;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.importing.RecipePoolType;
import com.circulation.prototype_eng.api.recipe.importing.nuclearcraft.PressurizerRecipePool;
import com.circulation.prototype_eng.api.recipe.requirement.RecipeRequirements;
import de.ellpeck.actuallyadditions.mod.items.InitItems;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.NumericalControlMachine;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import ic2.core.ref.ItemName;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mekanism.common.MekanismItems;
import net.lrsoft.mets.item.crafting.ItemCraftingManager;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import zmaster587.advancedRocketry.api.AdvancedRocketryItems;
import zmaster587.libVulpes.api.material.MaterialRegistry;
import zmaster587.libVulpes.api.material.AllowedProducts;

import java.util.List;
import java.util.function.Consumer;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.compute;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.oreOutput;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.taggedItem;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NumericalControlRecipes {
    private static final ResourceLocation RESOURCES = id("numerical_control_machine/resources");
    private static final ResourceLocation ENERGY = id("numerical_control_machine/energy");
    private static final String TITLE = "tile.novaeng_core.numerical_control_machine.name";

    private NumericalControlRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var recipes = new ObjectArrayList<MachineRecipe>();
        cooledPair(recipes, "coil_v3", 60, 128_000, 64_000,
            builder -> ore(builder, RESOURCES, "plateDraconicMetal", 1), RegistryPackItems.COIL_V3.genericStack(6));
        cooledPair(recipes, "coil_v4", 120, 1_024_000, 512_000,
            builder -> ore(builder, RESOURCES, "ingotFallenStarAlloy", 1), RegistryPackItems.COIL_V4.genericStack(3));
        cooledPair(recipes, "coil_v5", 240, 16_384_000, 8_192_000,
            builder -> ore(builder, RESOURCES, "ingotArk", 1), RegistryPackItems.COIL_V5.genericStack(3));
        cooledPair(recipes, "wafer", 60, 128_000, 64_000,
            builder -> builder.addInput(RESOURCES, new GenericStack(AEItemKey.of(MaterialRegistry.getItemStackFromMaterialAndType("Silicon", AllowedProducts.getProductByName("BOULE"))), 1)), item(AdvancedRocketryItems.itemWafer, 0, 32));

        MachineRecipe neutronShard = null;
        if (Loader.isModLoaded("super_solar_panels")) {
            neutronShard = new RecipeBuilder(id("numerical_control_machine/neutron_shard"), 10)
                .energy(ENERGY, 0, 128_000, 0, 0)
                .addInput(RESOURCES, fluid("neutron", 1000))
                .addOutput(RESOURCES, item("super_solar_panels:crafting", 28, 1)).build();
            recipes.add(neutronShard);
        }
        recipes.add(new RecipeBuilder(id("numerical_control_machine/refined_obsidian"), 6)
            .energy(ENERGY, 0, 128_000, 0, 0)
            .addInput(RESOURCES, fluid("osmium", 72))
            .addInput(RESOURCES, item(MekanismItems.OtherDust, 5, 1))
            .addOutput(RESOURCES, item(MekanismItems.Ingot, 0, 1)).build());
        recipes.add(new RecipeBuilder(id("numerical_control_machine/refined_glowstone"), 6)
            .energy(ENERGY, 0, 128_000, 0, 0)
            .addInput(RESOURCES, fluid("osmium", 72))
            .addInput(RESOURCES, item(Items.GLOWSTONE_DUST, 0, 1))
            .addOutput(RESOURCES, item(MekanismItems.Ingot, 3, 1)).build());

        orePlate(recipes, "emeradic", "crystalEmeraldic", "plateEmeradic");
        orePlate(recipes, "diamatine", "crystalDiamantine", "plateDiamatine");
        orePlate(recipes, "palis", "crystalPalis", "platePalis");
        orePlate(recipes, "restonia", "crystalRestonia", "plateRestonia");
        plate(recipes, "empowered_emeradic", item(InitItems.itemCrystalEmpowered, 4, 1), oreOutput("plateEmeradicEmpowered", 1));
        plate(recipes, "empowered_diamatine", item(InitItems.itemCrystalEmpowered, 2, 1), oreOutput("plateDiamatineEmpowered", 1));
        plate(recipes, "empowered_palis", item(InitItems.itemCrystalEmpowered, 1, 1), oreOutput("platePalisEmpowered", 1));
        plate(recipes, "empowered_restonia", item(InitItems.itemCrystalEmpowered, 0, 1), oreOutput("plateRestoniaEmpowered", 1));
        plate(recipes, "neutron_plate", item(ItemCraftingManager.nano_living_metal, 0, 1), item(ItemCraftingManager.neutron_plate, 0, 1));
        plate(recipes, "niobium_titanium", item(ItemCraftingManager.niobium_titanium_ingot, 0, 1), item(ItemCraftingManager.niobium_titanium_plate, 0, 1));
        plate(recipes, "advanced_alloy", item(ItemName.ingot.getInstance(), 0, 1), item(ItemName.crafting.getInstance(), 3, 1));
        if (Loader.isModLoaded("super_solar_panels")) {
            cooledPair(recipes, "dense_iridium", 12, 128_000, 128_000,
                builder -> ore(builder, RESOURCES, "plateDenseIridium", 9), item("super_solar_panels:crafting", 43, 1));
        }
        plate(recipes, "energy_crystal", item(ItemName.dust.getInstance(), 6, 9), taggedItem(ItemName.energy_crystal.getInstance(), 27, 1, _ -> {
        }));
        plate(recipes, "super_iridium", item(ItemCraftingManager.super_iridium_alloy, 0, 3), item(ItemCraftingManager.super_iridium_compress_plate, 0, 1));

        var pools = new ObjectArrayList<RecipePool>();
        pools.add(new DefaultRecipePool(id("numerical_control_machine/custom"), TITLE, recipes));
        pools.add(inherited(false));
        pools.add(inherited(true));
        var pool = new CompositeRecipePool(NumericalControlMachine.POOL_ID, TITLE, pools);
        for (var recipe : pool.recipes()) compute(event, recipe, recipe == neutronShard ? 25 : 0.25);
        register(event, pool);
    }

    private static RecipePool inherited(boolean coolant) {
        return new PressurizerRecipePool(id("numerical_control_machine/" + (coolant ? "coolant" : "water")), TITLE,
            (builder, _, _, _, extras) -> {
                // The old adapter applied the speed factor to its 600-tick base before the source recipe multiplier.
                builder.durationTicks((int) ((coolant ? 8 : 15) * ((Number) extras.getFirst()).doubleValue()));
                builder.requirements().removeIf(requirement -> requirement.type() == RecipeRequirements.ENERGY);
                builder.energy(ENERGY, 0, coolant ? 5000 : 10_000, 0, 0);
                cooling(builder, coolant);
                return true;
            }).poolType(RecipePoolType.GENERAL);
    }

    private static void cooledPair(List<MachineRecipe> recipes, String name, int duration, long waterEnergy, long coolantEnergy,
                                   Consumer<RecipeBuilder> input, GenericStack output) {
        for (int variant = 0; variant < 2; variant++) {
            boolean coolant = variant == 1;
            var builder = new RecipeBuilder(id("numerical_control_machine/" + name + (coolant ? "_coolant" : "_water")),
                coolant ? duration / 2 : duration).energy(ENERGY, 0, coolant ? coolantEnergy : waterEnergy, 0, 0);
            input.accept(builder);
            builder.addOutput(RESOURCES, output);
            recipes.add(cooling(builder, coolant).build());
        }
    }

    private static void orePlate(List<MachineRecipe> recipes, String name, String input, String output) {
        cooledPair(recipes, name, 12, 128_000, 128_000, builder -> ore(builder, RESOURCES, input, 1), oreOutput(output, 1));
    }

    private static void plate(List<MachineRecipe> recipes, String name, GenericStack input, GenericStack output) {
        cooledPair(recipes, name, 12, 128_000, 128_000, builder -> builder.addInput(RESOURCES, input), output);
    }

    private static RecipeBuilder cooling(RecipeBuilder builder, boolean coolant) {
        return builder.addInputPerTick(RESOURCES, fluid(coolant ? "ic2coolant" : "water", coolant ? 3 : 30))
                      .addOutputPerTick(RESOURCES, fluid(coolant ? "ic2hot_coolant" : "steam", coolant ? 3 : 30));
    }
}

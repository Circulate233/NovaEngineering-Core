package github.kasuminova.novaeng.common.integration.prototype.processing.recipe;

import cofh.thermalfoundation.init.TFItems;
import com.brandon3055.draconicevolution.DEFeatures;
import com.circulation.prototype_eng.api.recipe.DefaultRecipePool;
import com.circulation.prototype_eng.api.recipe.MachineRecipe;
import com.circulation.prototype_eng.api.recipe.RecipeBuilder;
import com.circulation.prototype_eng.api.recipe.RecipePool;
import com.circulation.prototype_eng.api.recipe.RecipeRegistrationEvent;
import com.circulation.prototype_eng.api.recipe.SimpleRecipePool;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.MaterialEntropyConverterMachine;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.foxmcloud.draconicadditions.DAFeatures;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import vazkii.botania.common.item.ModItems;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.fluid;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.item;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.ore;
import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.register;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class MaterialEntropyConverterRecipes {
    private static final ResourceLocation RESOURCES = id("material_entropy_converter/resources");
    private static final ResourceLocation ENERGY = id("material_entropy_converter/energy");
    private static SourcePools cachedPools;

    private MaterialEntropyConverterRecipes() {
    }

    @SubscribeEvent
    public static void recipes(RecipeRegistrationEvent event) {
        var pools = sourcePools();
        register(event, pools.simple());
        register(event, pools.multipleInputs());
    }

    public static RecipePool simpleSourcePool() {
        return sourcePools().simple();
    }

    public static RecipePool multipleInputsSourcePool() {
        return sourcePools().multipleInputs();
    }

    private static synchronized SourcePools sourcePools() {
        if (cachedPools == null) cachedPools = createSourcePools();
        return cachedPools;
    }

    private static SourcePools createSourcePools() {
        var simpleRecipes = new ObjectArrayList<MachineRecipe>();
        RecipeBuilder builder;

        builder = new RecipeBuilder(id("material_entropy_converter/dragon_heart"), 6400);
        builder.energy(ENERGY, 0, 128000, 0, 0);
        builder.addInput(RESOURCES, item(DAFeatures.chaosHeart, 0, 1));
        builder.addOutput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        builder.addOutput(RESOURCES, item(DEFeatures.chaosShard, 0, 10));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/blizz_rod"), 5);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        ore(builder, RESOURCES, "rodBlaze", 1);
        builder.addOutput(RESOURCES, item(TFItems.itemMaterial, 2048, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/blaze_rod"), 5);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        ore(builder, RESOURCES, "rodBasalz", 1);
        builder.addOutput(RESOURCES, item(Items.BLAZE_ROD, 0, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/basalz_rod"), 5);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        ore(builder, RESOURCES, "rodBlizz", 1);
        builder.addOutput(RESOURCES, item(TFItems.itemMaterial, 2052, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/redstone"), 2);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        ore(builder, RESOURCES, "dustGlowstone", 1);
        builder.addOutput(RESOURCES, item(Items.REDSTONE, 0, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/glowstone"), 2);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        builder.addInput(RESOURCES, item(Items.GUNPOWDER, 0, 1));
        builder.addOutput(RESOURCES, item(Items.GLOWSTONE_DUST, 0, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/gunpowder"), 2);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        builder.addInput(RESOURCES, item(Items.REDSTONE, 0, 1));
        builder.addOutput(RESOURCES, item(Items.GUNPOWDER, 0, 1));
        simpleRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/heart_from_shards"), 2400);
        builder.energy(ENERGY, 0, 800000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.chaosShard, 0, 10));
        builder.addOutput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        simpleRecipes.add(builder.build());

        var multipleInputRecipes = new ObjectArrayList<MachineRecipe>();
        builder = new RecipeBuilder(id("material_entropy_converter/melon"), 20);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        builder.addInput(RESOURCES, item(Blocks.PUMPKIN, 0, 1));
        builder.addInput(RESOURCES, item(ModItems.manaResource, 23, 2));
        builder.addOutput(RESOURCES, item(Blocks.MELON_BLOCK, 0, 1));
        multipleInputRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/pumpkin"), 20);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        builder.addInput(RESOURCES, item(Blocks.MELON_BLOCK, 0, 1));
        builder.addInput(RESOURCES, item(ModItems.manaResource, 23, 2));
        builder.addOutput(RESOURCES, item(Blocks.PUMPKIN, 0, 1));
        multipleInputRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/overgrowth_seed"), 200);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        ore(builder, RESOURCES, "listAllseed", 1);
        builder.addInput(RESOURCES, item(ModItems.manaResource, 23, 32));
        builder.addOutput(RESOURCES, item(ModItems.overgrowthSeed, 0, 1));
        multipleInputRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/golden_apple"), 600);
        builder.energy(ENERGY, 0, 500000, 0, 0);
        builder.addInput(RESOURCES, fluid("ic2uu_matter", 16000));
        ore(builder, RESOURCES, "cropApple", 1);
        builder.addInput(RESOURCES, item(ModItems.manaResource, 23, 24));
        builder.addOutput(RESOURCES, item(Items.GOLDEN_APPLE, 1, 1));
        multipleInputRecipes.add(builder.build());

        builder = new RecipeBuilder(id("material_entropy_converter/chaos_shard"), 7200);
        builder.energy(ENERGY, 0, 512000, 0, 0);
        builder.addInput(RESOURCES, item(DEFeatures.dragonHeart, 0, 1));
        builder.addInput(RESOURCES, item(Items.SKULL, 5, 1));
        ore(builder, RESOURCES, "netherStar", 10);
        builder.addOutput(RESOURCES, item(DEFeatures.chaosShard, 0, 5));
        multipleInputRecipes.add(builder.build());

        return new SourcePools(
            SimpleRecipePool.forRecipes(MaterialEntropyConverterMachine.POOL_ID,
                "tile.novaeng_core.material_entropy_converter.name", simpleRecipes),
            new DefaultRecipePool(id("material_entropy_converter/multiple_inputs"),
                "tile.novaeng_core.material_entropy_converter.name", multipleInputRecipes));
    }

    private record SourcePools(RecipePool simple, RecipePool multipleInputs) {
    }
}

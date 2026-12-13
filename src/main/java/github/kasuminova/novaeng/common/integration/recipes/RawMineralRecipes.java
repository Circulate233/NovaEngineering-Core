package github.kasuminova.novaeng.common.integration.recipes;

import cofh.thermalexpansion.util.managers.machine.CrucibleManager;
import cofh.thermalexpansion.util.managers.machine.PulverizerManager;
import com.enderio.core.common.util.stackable.Things;
import crazypants.enderio.base.recipe.Recipe;
import crazypants.enderio.base.recipe.RecipeBonusType;
import crazypants.enderio.base.recipe.RecipeLevel;
import crazypants.enderio.base.recipe.RecipeOutput;
import crazypants.enderio.base.recipe.ThingsRecipeInput;
import crazypants.enderio.base.recipe.sagmill.SagMillRecipeManager;
import github.kasuminova.novaeng.common.handler.OreHandler.OreDictHelper;
import github.kasuminova.novaeng.common.item.ItemRawOre;
import github.kasuminova.novaeng.common.util.StringUtils;
import github.kasuminova.novaeng.novaeng_core.Tags;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import ic2.api.recipe.Recipes;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import mekanism.api.gas.GasRegistry;
import mekanism.api.infuse.InfuseObject;
import mekanism.api.infuse.InfuseRegistry;
import mekanism.common.recipe.RecipeHandler;
import nc.recipe.NCRecipes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreIngredient;
import net.minecraftforge.oredict.ShapelessOreRecipe;
import net.minecraftforge.registries.IForgeRegistry;
import slimeknights.mantle.util.RecipeMatch;
import slimeknights.tconstruct.library.smeltery.MeltingRecipe;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class RawMineralRecipes {
    private static final ObjectSet<String> TINKER_METALS = ObjectSet.of("GelidEnderium", "ElvenElementium",
        "RefinedGlowstone", "RefinedObsidian", "CosmicNeutronium", "CrystalMatrix", "Infinity", "ElectrumFlux", "FluixSteel");
    private static final Reference2ObjectOpenHashMap<Item, ItemStack> GRINDABLE_GEMS = new Reference2ObjectOpenHashMap<>();

    private RawMineralRecipes() {
    }

    public static boolean canGrind(Item item) {
        return GRINDABLE_GEMS.containsKey(item);
    }

    @SubscribeEvent
    public static void crafting(RegistryEvent.Register<IRecipe> event) {
        for (var raw : ItemRawOre.getRawOres()) {
            if ("aluminum".equals(raw.getName())) continue;
            var block = ItemRawOre.getRawItemBlock(raw.getName());
            var pack = new ItemStack(block);
            registerPacking(event.getRegistry(), "raw_minerals/" + raw.getName(), raw.getRawOD(), pack);
            registerPacking(event.getRegistry(), "raw_minerals/unpack_" + raw.getName(), "rawBlock" + raw.getOreOD().substring(3),
                new ItemStack(raw, 9), 1);
        }
    }

    static void registerPacking(IForgeRegistry<IRecipe> registry, String name, String material, ItemStack output) {
        registerPacking(registry, name, material, output, 9);
    }

    private static void registerPacking(IForgeRegistry<IRecipe> registry, String name, String material, ItemStack output, int count) {
        var ingredients = NonNullList.withSize(count, (Ingredient) new OreIngredient(material));
        registry.register(new ShapelessOreRecipe(null, ingredients, output).setRegistryName(new ResourceLocation(Tags.MOD_ID, name)));
    }

    static void registerProcessing(IForgeRegistry<IRecipe> registry) {
        for (var raw : ItemRawOre.getRawOres()) {
            var name = raw.getOreOD().substring(3);
            var item = new ItemStack(raw);
            if (raw.getType() == ItemRawOre.Type.GEM) {
                gem(raw, name, item);
            } else if ("Redstone".equals(name)) {
                var dust = preferred("dustRedstone");
                if (dust.isEmpty()) continue;
                crush(item, dust, 12, 8000);
                smelt(item, dust, 6);
                sag(raw.getRawOD(), dust, 6, 4000, RecipeBonusType.MULTIPLY_OUTPUT);
            } else if (!"Aluminum".equals(name)) {
                metal(raw, name, item, new ItemStack(ItemRawOre.getRawItemBlock(raw.getName())));
            }
        }
        var carbon = InfuseRegistry.get("CARBON");
        for (var coal : OreDictionary.getOres("rawOreGemCoal", false)) {
            InfuseRegistry.registerInfuseObject(coal, new InfuseObject(carbon, 10));
        }
        for (var coal : OreDictionary.getOres("rawBlockCoal", false)) {
            InfuseRegistry.registerInfuseObject(coal, new InfuseObject(carbon, 90));
        }
        registerIngotRecipes(registry);
    }

    private static void gem(ItemRawOre raw, String name, ItemStack item) {
        var gem = preferred("gem" + name);
        if (gem.isEmpty()) return;
        int output = switch (name) {
            case "Lapis" -> 10;
            case "Aquamarine" -> 6;
            default -> 1;
        };
        if (output == 1) {
            GRINDABLE_GEMS.put(raw, gem);
            pulverize(item, gem, 1, 500);
            macerate(item, gem, 1);
            enrich(count(item, 2), gem, 3);
            sag(raw.getRawOD(), gem, 1, 2000, RecipeBonusType.MULTIPLY_OUTPUT);
        } else {
            crush(item, gem, output, 8000);
            smelt(item, gem, output / 2);
            sag(raw.getRawOD(), gem, output / 2, 2000, RecipeBonusType.MULTIPLY_OUTPUT);
        }
    }

    private static void metal(ItemRawOre raw, String name, ItemStack item, ItemStack block) {
        var ore = preferred("ore" + name);
        var dust = preferred("dust" + name);
        var nugget = preferred("nugget" + name);
        if (ore.isEmpty() || dust.isEmpty() || nugget.isEmpty()) return;
        var triple = count(item, 3);
        pulverize(triple, dust, 4, 8000);
        pulverize(block, dust, 12, 24_000);
        enrich(triple, dust, 4);
        enrich(block, dust, 12);
        smelt(item, nugget, 6);
        sag("rawBlock" + name, dust, 10, 10_000, RecipeBonusType.MULTIPLY_OUTPUT);

        var crushed = preferred("crushed" + name);
        var shard = preferred("shard" + name);
        var clump = preferred("clump" + name);
        if (!crushed.isEmpty()) {
            macerate(triple, crushed, 4);
            macerate("rawBlock" + name, crushed, 12);
        }
        boolean hasMekanismProducts = !shard.isEmpty() && !clump.isEmpty();
        if (hasMekanismProducts) {
            gas(triple, shard, 8, item, clump, 2);
            gas(block, shard, 24, block, clump, 18);
        }

        if (belongsTo(ore, "taiga")) {
            var fluid = FluidRegistry.getFluid(raw.getName() + "_fluid");
            if (fluid != null) {
                melt(raw, item, block, fluid);
                nuclearMelt("ore" + name, fluid, 288, 1.25);
            }
            var ingot = preferred("ingot" + name);
            for (var variant : OreDictionary.getOres("ore" + name, false)) {
                enrich(variant, dust, 2);
                if (!ingot.isEmpty()) smelt(variant, ingot, 1);
                if (hasMekanismProducts) gas(variant, shard, 4, variant, clump, 3);
            }
            sag("ore" + name, dust, 2, 3000, RecipeBonusType.MULTIPLY_OUTPUT);
            if (!crushed.isEmpty()) macerate("ore" + name, crushed, 2);
        } else {
            var fluid = FluidRegistry.getFluid(raw.getName());
            if (fluid != null) melt(raw, item, block, fluid);
        }
    }

    private static void registerIngotRecipes(IForgeRegistry<IRecipe> registry) {
        var unsmeltable = new Reference2ObjectOpenHashMap<Item, IntOpenHashSet>();
        for (var dictionary : OreDictionary.getOreNames()) {
            if (!dictionary.startsWith("ingot")) continue;
            var ingot = preferred(dictionary);
            if (ingot.isEmpty()) continue;
            var name = dictionary.substring(5);
            boolean taiga = belongsTo(ingot, "taiga");
            if (!taiga && !belongsTo(ingot, "tconevo") && !TINKER_METALS.contains(name)) continue;
            var snake = StringUtils.camelToSnake(name);
            var fluid = taiga ? FluidRegistry.getFluid(snake + "_fluid") : metalFluid(name, snake);
            var dust = preferred("dust" + name);
            var block = preferred("block" + name);
            if (taiga && !block.isEmpty() && !OreDictionary.getOres("nugget" + name, false).isEmpty()) {
                registerPacking(registry, "taiga/" + snake + "_ingot", "nugget" + name, ingot);
                registerPacking(registry, "taiga/" + snake + "_block", dictionary, block);
                if (!dust.isEmpty()) {
                    for (var variant : OreDictionary.getOres("dust" + name, false)) smelt(variant, ingot, 1);
                    sag(dictionary, dust, 1, 3000, RecipeBonusType.CHANCE_ONLY);
                    if (fluid != null) nuclearMelt("dust" + name, fluid, 144, 1.25);
                }
            } else if (!taiga && !dust.isEmpty()) {
                unsmeltable.computeIfAbsent(ingot.getItem(), _ -> new IntOpenHashSet()).add(ingot.getMetadata());
            }
            if (fluid == null) continue;
            if (!block.isEmpty()) nuclearMelt("block" + name, fluid, 1296, taiga ? 10.0 : 9.0);
            nuclearMelt(ingot, fluid, 144, taiga ? 1.25 : 1.0);
            if (!taiga) NCRecipes.ingot_former.addRecipe(new FluidStack(fluid, 144), ingot, 1.0, 1.0);
        }
        FurnaceRecipes.instance().getSmeltingList().values().removeIf(output -> {
            var metas = unsmeltable.get(output.getItem());
            return metas != null && metas.contains(output.getMetadata());
        });
    }

    private static Fluid metalFluid(String name, String snake) {
        var fluid = FluidRegistry.getFluid(snake);
        if (fluid != null) return fluid;
        fluid = FluidRegistry.getFluid(snake + "_metal");
        if (fluid != null) return fluid;
        return switch (name) {
            case "Energium" -> FluidRegistry.getFluid("energetic_metal");
            case "UUMatter" -> FluidRegistry.getFluid("universal_metal");
            case "CosmicNeutronium" -> FluidRegistry.getFluid("neutronium");
            case "ElectrumFlux" -> FluidRegistry.getFluid("fluxed_electrum");
            case "ElvenElementium" -> FluidRegistry.getFluid("elementium");
            default -> null;
        };
    }

    private static void melt(ItemRawOre raw, ItemStack item, ItemStack block, Fluid fluid) {
        new MeltingRecipe(RecipeMatch.of(item), new FluidStack(fluid, 192), 800).register();
        new MeltingRecipe(RecipeMatch.of("rawBlock" + raw.getOreOD().substring(3)), new FluidStack(fluid, 1728), 2300).register();
        CrucibleManager.addRecipe(5000, item, new FluidStack(fluid, 192));
        CrucibleManager.addRecipe(40_000, block, new FluidStack(fluid, 1728));
        nuclearMelt(item, fluid, 192, 1.25);
        nuclearMelt("rawBlock" + raw.getOreOD().substring(3), fluid, 1728, 10.0);
    }

    private static void nuclearMelt(Object input, Fluid fluid, int amount, double duration) {
        NCRecipes.melter.addRecipe(input, new FluidStack(fluid, amount), duration, 1.5);
    }

    private static void gas(ItemStack injected, ItemStack shard, int shards, ItemStack purified, ItemStack clump, int clumps) {
        var gas = GasRegistry.getGas("unstabledimensional");
        if (gas != null) RecipeHandler.addChemicalInjectionChamberRecipe(injected, gas, count(shard, shards));
        RecipeHandler.addPurificationChamberRecipe(purified, count(clump, clumps));
    }

    private static void crush(ItemStack input, ItemStack output, int amount, int energy) {
        pulverize(input, output, amount, energy);
        macerate(input, output, amount);
        enrich(input, output, amount);
    }

    private static void pulverize(ItemStack input, ItemStack output, int amount, int energy) {
        PulverizerManager.addRecipe(energy, input, count(output, amount));
    }

    private static void macerate(ItemStack input, ItemStack output, int amount) {
        Recipes.macerator.addRecipe(Recipes.inputFactory.forStack(input), null, true, count(output, amount));
    }

    private static void macerate(String input, ItemStack output, int amount) {
        Recipes.macerator.addRecipe(Recipes.inputFactory.forOreDict(input), null, true, count(output, amount));
    }

    private static void enrich(ItemStack input, ItemStack output, int amount) {
        RecipeHandler.addEnrichmentChamberRecipe(input, count(output, amount));
    }

    private static void smelt(ItemStack input, ItemStack output, int amount) {
        FurnaceRecipes.instance().addSmeltingRecipe(input, count(output, amount), 0);
    }

    private static void sag(String input, ItemStack output, int amount, int energy, RecipeBonusType bonus) {
        SagMillRecipeManager.getInstance().addRecipe(new Recipe(new ThingsRecipeInput(new Things().addOredict(input)),
            energy, bonus, RecipeLevel.IGNORE, new RecipeOutput(count(output, amount))));
    }

    private static boolean belongsTo(ItemStack item, String namespace) {
        return namespace.equals(item.getItem().getRegistryName().getNamespace());
    }

    private static ItemStack preferred(String ore) {
        return OreDictHelper.getPriorityItemFromOreDict(ore);
    }

    private static ItemStack count(ItemStack stack, int size) {
        var copy = stack.copy();
        copy.setCount(size);
        return copy;
    }

    @SubscribeEvent
    public static void fuel(FurnaceFuelBurnTimeEvent event) {
        var item = event.getItemStack().getItem();
        if (item == ItemRawOre.getRawOre("coal")) event.setBurnTime(1600);
        else if (item == ItemRawOre.getRawItemBlock("coal")) event.setBurnTime(16_000);
    }

    @SubscribeEvent
    public static void grind(PlayerInteractEvent.RightClickBlock event) {
        var world = event.getWorld();
        var state = world.getBlockState(event.getPos());
        var block = state.getBlock();
        if (block != BlocksAS.blockMachine || block.getMetaFromState(state) != 1) return;
        var held = event.getItemStack();
        var output = GRINDABLE_GEMS.get(held.getItem());
        var player = event.getEntityPlayer();
        if (output == null || player instanceof FakePlayer) return;
        if (!world.isRemote) {
            int amount = Math.min(held.getCount(), 4);
            held.shrink(amount);
            player.inventory.placeItemBackInInventory(world, count(output, amount));
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }
}

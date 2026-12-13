package github.kasuminova.novaeng.common.integration.recipes;

import com.brandon3055.draconicevolution.DEFeatures;
import com.meteor.extrabotany.common.item.ModItems;
import com.pam.harvestcraft.blocks.FruitRegistry;
import github.kasuminova.novaeng.common.registry.RegistryExtended;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import hellfirepvp.astralsorcery.common.base.WellLiquefaction;
import hellfirepvp.astralsorcery.common.constellation.ConstellationRegistry;
import hellfirepvp.astralsorcery.common.crafting.ItemHandle;
import hellfirepvp.astralsorcery.common.crafting.altar.AltarRecipeRegistry;
import hellfirepvp.astralsorcery.common.crafting.altar.recipes.AttunementRecipe.AttunementAltarSlot;
import hellfirepvp.astralsorcery.common.crafting.altar.recipes.ConstellationRecipe.ConstellationAtlarSlot;
import hellfirepvp.astralsorcery.common.crafting.altar.recipes.TraitRecipe;
import hellfirepvp.astralsorcery.common.crafting.altar.recipes.TraitRecipe.TraitRecipeSlot;
import hellfirepvp.astralsorcery.common.crafting.helper.AccessibleRecipe;
import hellfirepvp.astralsorcery.common.crafting.helper.ShapedRecipe;
import hellfirepvp.astralsorcery.common.crafting.helper.ShapedRecipeSlot;
import hellfirepvp.astralsorcery.common.lib.BlocksAS;
import hellfirepvp.astralsorcery.common.lib.ItemsAS;
import hellfirepvp.astralsorcery.common.tile.TileAltar;
import mcjty.rftools.blocks.logic.LogicBlockSetup;
import mustapelto.deepmoblearning.common.DMLRegistry;
import nc.init.NCTools;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import vazkii.botania.common.block.ModBlocks;
import xy177.farmersfuturedelight.common.registry.FFDItems;

import java.awt.Color;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class AstralPackRecipes {
    private static final ShapedRecipeSlot[] CENTER = ShapedRecipeSlot.values();
    private static final AttunementAltarSlot[] ATTUNEMENT = AttunementAltarSlot.values();
    private static final ConstellationAtlarSlot[] CONSTELLATION = ConstellationAtlarSlot.values();
    private static final TraitRecipeSlot[] TRAIT = TraitRecipeSlot.values();
    private AstralPackRecipes() {
    }

    public static void register() {
        var starlight = FluidRegistry.getFluid("astralsorcery.liquidstarlight");
        var energy = FluidRegistry.getFluid("liquid_energy");
        WellLiquefaction.registerLiquefaction(stack(RegistryPackItems.CRYSTALGREEN), energy, 0.2F, 15F,
            new Color(energy.getColor()));

        trait("medal_radiant", stack(RegistryExtended.MEDAL_RADIANT), 5000, 200, null,
            null, stack(ItemsAS.craftingComponent, 4), null,
            stack(ItemsAS.craftingComponent, 4), stack(ModItems.material, 3),
            stack(ItemsAS.craftingComponent, 4), null,
            stack(ItemsAS.craftingComponent, 4), null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), "ingotTerraAlloy", "ingotWillowalloy", "ingotWillowalloy",
            stack(ModItems.material, 3));

        trait("medal_radiant_auriga", stack(RegistryExtended.MEDAL_RADIANT_AURIGA), 6000, 200, "astralsorcery.constellation.mineralis",
            null, null, null, null, stack(RegistryExtended.MEDAL_RADIANT), null, null, null, null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), null, null, null, null, null, null, null,
            null, new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000), "oreGold", "oreIron",
            "oreDiamond", "oreEmerald");

        trait("medal_radiant_horologium", stack(RegistryExtended.MEDAL_RADIANT_HOROLOGIUM), 6000, 200, "astralsorcery.constellation.horologium",
            null, null, null, null, stack(RegistryExtended.MEDAL_RADIANT), null, null, null, null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), null, null, null, null, null, null, null,
            null, new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000), stack(Items.CLOCK),
            "dustRedstone", "glowstone", stack(LogicBlockSetup.timerBlock));

        trait("medal_radiant_chamaeleon", stack(RegistryExtended.MEDAL_RADIANT_CHAMAELEON), 6000, 200, null,
            null, null, null, stack(morph.avaritia.init.ModItems.resource, 5), stack(RegistryExtended.MEDAL_RADIANT),
            stack(morph.avaritia.init.ModItems.resource, 5), null, null, null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), null, null, null, null, null, null, null,
            null, new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000), "blockDiamond",
            "blockLapis", stack(ModItems.material, 3), "blockWillowalloy", "ingotInfinity");

        trait("medal_radiant_bootes", stack(RegistryExtended.MEDAL_RADIANT_BOOTES), 6000, 200, "astralsorcery.constellation.bootes",
            null, null, null, null, stack(RegistryExtended.MEDAL_RADIANT), null, null, null, null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), null, null, null, null, null, null, null,
            null, new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000), "cropPumpkin",
            "cropMelon", stack(Blocks.HAY_BLOCK), "blockWool");

        trait("medal_radiant_vivid", stack(RegistryExtended.MEDAL_RADIANT_VIVID), 6000, 200, "astralsorcery.constellation.pelotrio",
            null, null, null, null, stack(RegistryExtended.MEDAL_RADIANT), null, null, null, null,
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4),
            stack(ItemsAS.craftingComponent, 4), null, null, null, null, null, null, null,
            null, new FluidStack(starlight, 1000), new FluidStack(starlight, 1000),
            new FluidStack(starlight, 1000), new FluidStack(starlight, 1000), "bone", "netherStar",
            "enderpearl", stack(DMLRegistry.ITEM_GLITCH_HEART));

        trait("mineralis_ritual_controller", stack(PackMachineItems.MINERALIS_RITUAL_CONTROLLER), 6500, 600, "astralsorcery.constellation.mineralis",
            "ingotTerraAlloy", stack(ModBlocks.bifrostPerm), "ingotPsiAlloy", null,
            stack(RegistryExtended.MEDAL_RADIANT_AURIGA), null, "ingotPsiAlloy",
            stack(FFDItems.NETHERITE_PICKAXE), "ingotTerraAlloy", null, null,
            stack(PackMachineItems.BLOCK_CASING), stack(PackMachineItems.BLOCK_CASING),
            stack(BlocksAS.ritualLink), stack(BlocksAS.ritualLink),
            stack(PackMachineItems.BLOCK_CASING), stack(PackMachineItems.BLOCK_CASING),
            stack(BlocksAS.blockMarble, 2), stack(BlocksAS.blockMarble, 2),
            stack(PackMachineItems.BLOCK_CASING), stack(PackMachineItems.BLOCK_CASING),
            stack(PackMachineItems.BLOCK_CASING), stack(BlocksAS.blockMarble, 2),
            stack(BlocksAS.blockMarble, 2), stack(BlocksAS.ritualPedestal),
            "oreIron", "oreGold", "oreCoal", "oreLapis", "oreDiamond", "oreEmerald", "oreRedstone",
            "oreAncientDebris");

        trait("bootes_ritual_controller", stack(PackMachineItems.BOOTES_RITUAL_CONTROLLER), 5800, 800, "astralsorcery.constellation.bootes",
            stack(ItemsAS.craftingComponent, 4), stack(BlocksAS.treeBeacon),
            stack(ModItems.material, 1), "dirt", stack(RegistryExtended.MEDAL_RADIANT_BOOTES),
            "dirt", stack(ModItems.material, 1), stack(NCTools.spaxelhoe_boron_nitride),
            stack(ItemsAS.craftingComponent, 4), stack(FFDItems.LANTERN),
            stack(FFDItems.LANTERN), stack(PackMachineItems.BLOCK_CASING),
            stack(PackMachineItems.BLOCK_CASING), stack(BlocksAS.ritualLink),
            stack(BlocksAS.ritualLink), stack(BlocksAS.blockInfusedWood, 2),
            stack(BlocksAS.blockInfusedWood, 2), stack(BlocksAS.blockMarble, 2),
            stack(BlocksAS.blockMarble, 2), null, null, null,
            stack(BlocksAS.blockMarble, 2), stack(BlocksAS.blockMarble, 2),
            stack(BlocksAS.ritualPedestal), "seedWheat", "cropPotato", "cropCarrot",
            "blockWool", "leather", stack(Blocks.SAPLING), stack(FruitRegistry.getSapling(FruitRegistry.APPLE)),
            "blockCactus");

        trait("pelotrio_ritual_controller", stack(PackMachineItems.PELOTRIO_RITUAL_CONTROLLER), 7100, 800, "astralsorcery.constellation.pelotrio",
            DMLRegistry.getLivingMatter("overworldian"),
            stack(RegistryExtended.MEDAL_RADIANT_VIVID), DMLRegistry.getLivingMatter("hellish"),
            stack(DMLRegistry.ITEM_POLYMER_CLAY), stack(BlocksAS.blockBlackMarble, 5),
            stack(DMLRegistry.ITEM_POLYMER_CLAY), stack(ItemsAS.craftingComponent, 4),
            DMLRegistry.getLivingMatter("extraterrestrial"),
            stack(ItemsAS.craftingComponent), null, null,
            stack(BlocksAS.blockMarble, 6), stack(BlocksAS.blockMarble, 6),
            stack(RegistryExtended.MEDAL_CHAOTIC_INVERT), stack(RegistryExtended.MEDAL_CHAOTIC_INVERT),
            stack(BlocksAS.ritualLink), stack(BlocksAS.ritualLink),
            stack(BlocksAS.blockBlackMarble, 2), stack(BlocksAS.blockBlackMarble, 2),
            stack(BlocksAS.blockBlackMarble, 6), stack(BlocksAS.blockBlackMarble, 6),
            stack(DMLRegistry.ITEM_GLITCH_HEART), stack(FFDItems.SOUL_LANTERN),
            stack(FFDItems.SOUL_LANTERN), stack(BlocksAS.ritualPedestal),
            DMLRegistry.getPristineMatter("creeper"),
            DMLRegistry.getPristineMatter("slime"),
            DMLRegistry.getPristineMatter("wither_skeleton"),
            DMLRegistry.getPristineMatter("blaze"),
            DMLRegistry.getPristineMatter("wither"),
            DMLRegistry.getPristineMatter("enderman"),
            DMLRegistry.getPristineMatter("shulker"),
            DMLRegistry.getPristineMatter("dragon"), stack(DEFeatures.dragonHeart));
    }

    static void trait(String id, ItemStack output, int starlight, int ticks, String focus, Object... inputs) {
        var constellation = focus == null ? null : ConstellationRegistry.getConstellationByName(focus);
        if (focus != null && constellation == null) return;
        var shape = ShapedRecipe.Builder.newShapedRecipe("novaeng_core:altar/" + id, output);
        for (int i = 0; i < CENTER.length; i++) {
            if (inputs[i] != null) shape.addPart(handle(inputs[i]), CENTER[i]);
        }
        int fluidSlots = 0;
        int altarSlots = CENTER.length + ATTUNEMENT.length + CONSTELLATION.length + TRAIT.length;
        for (int i = 0; i < Math.min(inputs.length, altarSlots); i++) {
            if (inputs[i] instanceof FluidStack) fluidSlots |= 1 << i;
        }
        var recipe = new PackTraitRecipe(shape.unregisteredAccessibleShapedRecipe(), ticks, fluidSlots);
        recipe.setPassiveStarlightRequirement(Math.min(starlight, TileAltar.AltarLevel.TRAIT_CRAFT.getStarlightMaxStorage()));
        for (var slot : ATTUNEMENT) {
            var input = inputAt(inputs, slot.getSlotId());
            if (input != null) recipe.setAttItem(handle(input), slot);
        }
        for (var slot : CONSTELLATION) {
            var input = inputAt(inputs, slot.getSlotId());
            if (input != null) recipe.setCstItem(handle(input), slot);
        }
        for (var slot : TRAIT) {
            var input = inputAt(inputs, slot.getSlotId());
            if (input != null) recipe.setInnerTraitItem(handle(input), slot);
        }
        for (int i = altarSlots; i < inputs.length; i++) {
            if (inputs[i] != null) recipe.addOuterTraitItem(handle(inputs[i]));
        }
        recipe.setRequiredConstellation(constellation);
        AltarRecipeRegistry.registerAltarRecipe(recipe);
    }

    private static Object inputAt(Object[] inputs, int slot) {
        return slot < inputs.length ? inputs[slot] : null;
    }

    private static ItemHandle handle(Object input) {
        return switch (input) {
            case ItemStack stack -> new ItemHandle(stack);
            case String ore -> new ItemHandle(ore);
            case FluidStack fluid -> new ItemHandle(fluid);
            default -> throw new IllegalArgumentException("Unknown altar ingredient: " + input);
        };
    }

    private static final class PackTraitRecipe extends TraitRecipe {
        private final int ticks;
        private final int fluidSlots;

        private PackTraitRecipe(AccessibleRecipe recipe, int ticks, int fluidSlots) {
            super(recipe);
            this.ticks = ticks;
            this.fluidSlots = fluidSlots;
        }

        @Override
        public int craftingTickTime() {
            return ticks;
        }

        @Override
        public boolean mayDecrement(TileAltar altar, ShapedRecipeSlot slot) {
            return (fluidSlots & (1 << slot.getSlotID())) == 0;
        }

        @Override
        public boolean mayDecrement(TileAltar altar, AttunementAltarSlot slot) {
            return (fluidSlots & (1 << slot.getSlotId())) == 0;
        }

        @Override
        public boolean mayDecrement(TileAltar altar, ConstellationAtlarSlot slot) {
            return (fluidSlots & (1 << slot.getSlotId())) == 0;
        }

        @Override
        public boolean mayDecrement(TileAltar altar, TraitRecipeSlot slot) {
            return (fluidSlots & (1 << slot.getSlotId())) == 0;
        }
    }
}

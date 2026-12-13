package github.kasuminova.novaeng.common.integration.recipes;

import WayofTime.bloodmagic.core.RegistrarBloodMagicItems;
import cofh.redstonearsenal.init.RAEquipment;
import com.brandon3055.draconicevolution.DEFeatures;
import com.meteor.extrabotany.common.item.ModItems;
import crazypants.enderio.base.init.ModObject;
import electroblob.wizardry.registry.WizardryItems;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import hellfirepvp.astralsorcery.common.base.WellLiquefaction;
import hellfirepvp.astralsorcery.common.crafting.helper.CraftingAccessManager;
import mustapelto.deepmoblearning.common.DMLRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import thundr.redstonerepository.init.RedstoneRepositoryEquipment;

import java.awt.Color;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

public final class AdditionalAstralRecipes {
    private AdditionalAstralRecipes() {
    }

    public static void register() {
        CraftingAccessManager.tryRemoveAltarRecipe(new ResourceLocation("astralsorcery", "shaped/internal/altar/illuminator"));
        var starlight = FluidRegistry.getFluid("astralsorcery.liquidstarlight");
        liquefy(stack(WizardryItems.astral_diamond), starlight, 1F, 1500F);
        liquefy(stack(vazkii.botania.common.item.ModItems.manaResource, 2), starlight, 1F, 50F);
        liquefy(stack(ModItems.material, 3), starlight, 2F, 1250F);
        liquefy(stack(mcjty.rftools.items.ModItems.dimensionalShardItem), starlight, 1F, 20F);

        AstralPackRecipes.trait("wyvern_sword", stack(DEFeatures.wyvernSword), 6000, 200, "astralsorcery.constellation.discidia",
            null, "ingotDraconium", "ingotRefinedObsidian",
            "ingotDraconium", stack(RedstoneRepositoryEquipment.ToolSet.GELID.itemSword), "ingotDraconium",
            stack(DEFeatures.wyvernCore), "ingotDraconium", null,
            null, "ingotRefinedObsidian", "itemInfinityRod", null,
            null, "ingotDraconium", null, "ingotDraconium", null, null, null, null,
            null, "ingotMelodicAlloy", null, "ingotMelodicAlloy",
            stack(ModItems.material, 3), stack(DMLRegistry.ITEM_GLITCH_FRAGMENT),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_pick", stack(DEFeatures.wyvernPick), 6000, 200, "astralsorcery.constellation.evorsio",
            null, null, stack(RedstoneRepositoryEquipment.ToolSet.GELID.itemPickaxe),
            null, "itemInfinityRod", null,
            "itemInfinityRod", null, null,
            null, null, stack(DEFeatures.wyvernCore), null,
            null, "ingotDraconium", null, "ingotDraconium", null, "ingotRefinedObsidian", null,
            null,
            "ingotRefinedObsidian", null, stack(DEFeatures.wyvernCore), null,
            stack(ModItems.material, 3), stack(DMLRegistry.ITEM_GLITCH_FRAGMENT),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_bow", stack(DEFeatures.wyvernBow), 6000, 200, "astralsorcery.constellation.discidia",
            stack(ModObject.itemEndSteelBow.getItem()), null, null,
            null, null, "manaString",
            null, "manaString", null,
            null, stack(DEFeatures.wyvernCore), stack(DEFeatures.wyvernCore),
            null,
            null, "ingotDraconium", null, "manaString", "ingotDraconium", null, "manaString", null,
            "ingotRefinedObsidian", "ingotRefinedObsidian", null, null,
            stack(ModItems.material, 3), stack(DMLRegistry.ITEM_GLITCH_FRAGMENT),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_axe", stack(DEFeatures.wyvernAxe), 6000, 200, "astralsorcery.constellation.evorsio",
            null, "ingotDraconium", stack(RedstoneRepositoryEquipment.ToolSet.GELID.itemAxe),
            null, "itemInfinityRod", null,
            "itemInfinityRod", null, null,
            null, null, stack(DEFeatures.wyvernCore), null,
            null, "ingotDraconium", null, "ingotMelodicAlloy", null, null, null, null,
            "ingotRefinedObsidian", null, null, null,
            stack(ModItems.material, 3), stack(DMLRegistry.ITEM_GLITCH_FRAGMENT),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_shovel", stack(DEFeatures.wyvernShovel), 6000, 200, "astralsorcery.constellation.evorsio",
            null, "ingotMelodicAlloy", stack(RAEquipment.ToolSet.FLUX.itemExcavator),
            null, "itemInfinityRod", "ingotMelodicAlloy",
            "itemInfinityRod", null, null,
            null, "ingotRefinedObsidian", stack(DEFeatures.wyvernCore), null,
            null, "ingotDraconium", null, "ingotDraconium", null, null, null, null,
            null, null, null, null,
            stack(ModItems.material, 3), stack(DMLRegistry.ITEM_GLITCH_FRAGMENT),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_helm", stack(DEFeatures.wyvernHelm), 6000, 200, "astralsorcery.constellation.armara",
            stack(DEFeatures.wyvernCore), "ingotDraconium",
            stack(DEFeatures.wyvernCore),
            "ingotDraconium", stack(RedstoneRepositoryEquipment.ArmorSet.GELID.itemHelmet), "ingotDraconium",
            "ingotMelodicAlloy", null, "ingotMelodicAlloy",
            null, null, null, null,
            "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotRefinedObsidian",
            "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotRefinedObsidian", null, null,
            "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotRefinedObsidian", null,
            stack(ModItems.material, 3), stack(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 4),
            stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_chest", stack(DEFeatures.wyvernChest), 6000, 200, "astralsorcery.constellation.armara",
            "ingotMelodicAlloy", "ingotMelodicAlloy", "ingotMelodicAlloy",
            "ingotDraconium", stack(RedstoneRepositoryEquipment.ArmorSet.GELID.itemChestplate), "ingotDraconium",
            stack(DEFeatures.wyvernCore), "ingotRefinedObsidian",
            stack(DEFeatures.wyvernCore),
            "ingotRefinedObsidian", "ingotRefinedObsidian", null, null,
            null, null, "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotDraconium",
            "ingotDraconium", "ingotDraconium", "ingotDraconium",
            null, "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotDraconium",
            stack(ModItems.material, 3), stack(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 4),
            stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_legs", stack(DEFeatures.wyvernLegs), 6000, 200, "astralsorcery.constellation.armara",
            "ingotMelodicAlloy", "ingotMelodicAlloy", "ingotMelodicAlloy",
            "ingotMelodicAlloy", null, "ingotMelodicAlloy",
            null, null, null,
            "ingotDraconium", "ingotDraconium", "ingotDraconium", "ingotDraconium",
            stack(DEFeatures.wyvernCore), stack(DEFeatures.wyvernCore),
            "ingotRefinedObsidian", "ingotRefinedObsidian", "ingotRefinedObsidian",
            "ingotRefinedObsidian", null, null,
            stack(RedstoneRepositoryEquipment.ArmorSet.GELID.itemLeggings), "ingotRefinedObsidian",
            "ingotRefinedObsidian", null,
            stack(ModItems.material, 3), stack(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 4),
            stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(DEFeatures.wyvernEnergyCore));

        AstralPackRecipes.trait("wyvern_boots", stack(DEFeatures.wyvernBoots), 6000, 200, "astralsorcery.constellation.armara",
            stack(DEFeatures.wyvernCore), stack(RedstoneRepositoryEquipment.ArmorSet.GELID.itemBoots),
            stack(DEFeatures.wyvernCore),
            "ingotRefinedObsidian", null, "ingotRefinedObsidian",
            "ingotRefinedObsidian", null, "ingotRefinedObsidian",
            null, null, "ingotSkySteel", "ingotSkySteel",
            null, null, null, null, null, null, "ingotMelodicAlloy", "ingotMelodicAlloy",
            null, null, null, null,
            stack(ModItems.material, 3), stack(RegistrarBloodMagicItems.ITEM_DEMON_CRYSTAL, 4),
            stack(RegistryPackItems.FIELD_GENERATOR_V1),
            stack(DEFeatures.wyvernEnergyCore));
    }

    private static void liquefy(ItemStack input, Fluid fluid, float production, float destruction) {
        WellLiquefaction.registerLiquefaction(input, fluid, production, destruction, Color.BLACK);
    }
}

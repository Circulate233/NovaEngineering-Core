package github.kasuminova.novaeng.common.integration.recipes;

import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import github.kasuminova.novaeng.novaeng_core.Tags;
import morph.avaritia.compat.bloodmagic.BloodMagic;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import static github.kasuminova.novaeng.common.integration.recipes.PackRecipeItems.stack;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class ArmokOrbConversion extends ShapelessOreRecipe {
    private ArmokOrbConversion(ItemStack input, ItemStack result) {
        super(null, NonNullList.from(Ingredient.EMPTY, Ingredient.fromStacks(input)), result);
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        var armok = stack(BloodMagic.armok_orb);
        var infinity = stack(RegistryPackItems.LEVEL_INFINITY_ORB);
        event.getRegistry().register(new ArmokOrbConversion(armok, infinity)
            .setRegistryName(new ResourceLocation(Tags.MOD_ID, "level_infinity_orb_from_armok")));
        event.getRegistry().register(new ArmokOrbConversion(infinity, armok)
            .setRegistryName(new ResourceLocation(Tags.MOD_ID, "armok_orb_from_infinity")));
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        var result = getRecipeOutput().copy();
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            var input = inventory.getStackInSlot(i);
            if (!input.isEmpty()) {
                if (input.hasTagCompound()) result.setTagCompound(input.getTagCompound().copy());
                break;
            }
        }
        return result;
    }
}

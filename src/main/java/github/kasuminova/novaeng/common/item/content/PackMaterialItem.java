package github.kasuminova.novaeng.common.item.content;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Material properties formerly declared during the ContentTweaker registration stage.
 */
public class PackMaterialItem extends Item {
    private final EnumRarity rarity;
    private final boolean glowing;

    public PackMaterialItem(int maxStackSize, EnumRarity rarity, boolean glowing) {
        this.rarity = rarity;
        this.glowing = glowing;

        setCreativeTab(CreativeTabs.MISC);
        setMaxStackSize(maxStackSize);
    }

    @Override
    @SuppressWarnings("deprecation") // Preserve rarity for callers of the original Item API as well as Forge.
    public @NotNull EnumRarity getRarity(@NotNull ItemStack stack) {
        return rarity;
    }

    @Override
    public boolean hasEffect(@NotNull ItemStack stack) {
        return glowing || super.hasEffect(stack);
    }
}

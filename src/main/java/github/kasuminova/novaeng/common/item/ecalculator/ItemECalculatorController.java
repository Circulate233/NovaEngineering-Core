package github.kasuminova.novaeng.common.item.ecalculator;

import ae2.block.AEBaseBlockItem;
import github.kasuminova.novaeng.common.block.ecotech.ecalculator.BlockECalculatorController;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.List;

public class ItemECalculatorController extends AEBaseBlockItem {

    public ItemECalculatorController(final BlockECalculatorController ctrlBlock) {
        super(ctrlBlock);
    }

    @Override
    public void addCheckedInformation(final @NotNull ItemStack stack, @Nullable final World worldIn, final List<String> tooltip, final @NotNull ITooltipFlag flagIn) {
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.0"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.1"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.2"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.3"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.4"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.5"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.6"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.7"));
        tooltip.add(I18n.format("novaeng.extendable_calculate_subsystem.info.8"));
        super.addCheckedInformation(stack, worldIn, tooltip, flagIn);
    }

    @Nonnull
    @Override
    public String getItemStackDisplayName(@Nonnull final ItemStack stack) {
        return net.minecraft.util.text.translation.I18n.translateToLocal(this.getUnlocalizedNameInefficiently(stack) + ".name").trim();
    }

}

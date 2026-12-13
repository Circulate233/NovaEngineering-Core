package github.kasuminova.novaeng.common.item.content;

import com.brandon3055.draconicevolution.api.fusioncrafting.ICraftingInjector;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class DraconicUpgradeDevice extends PackMaterialItem {
    private static final ResourceLocation INJECTOR = new ResourceLocation("draconicevolution", "crafting_injector");
    private static final String TOOLTIP = "new.item.draconic_conversion_device";

    private final int tier;
    private final boolean conversion;

    public DraconicUpgradeDevice(int tier, EnumRarity rarity, boolean glowing, boolean conversion) {
        super(64, rarity, glowing);
        this.tier = tier;
        this.conversion = conversion;
    }

    private static ResourceLocation markedInjector(int tier) {
        return new ResourceLocation("packageddraconic", "marked_" + switch (tier) {
            case 0 -> "basic";
            case 1 -> "wyvern";
            case 2 -> "draconic";
            case 3 -> "chaotic";
            default -> throw new IllegalArgumentException("Invalid fusion injector tier " + tier);
        } + "_injector");
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        var stack = player.getHeldItem(hand);
        if (!player.isSneaking() || player.getCooldownTracker().hasCooldown(this)
            || !Loader.isModLoaded("draconicevolution")
            || !world.isBlockModifiable(player, pos) || !player.canPlayerEdit(pos, side, stack)) {
            return EnumActionResult.PASS;
        }
        TileEntity source = world.getTileEntity(pos);
        if (!(source instanceof ICraftingInjector injector)) return EnumActionResult.PASS;
        int current = injector.getPedestalTier();
        if (current < 0 || current >= tier || (!conversion && current + 1 != tier)) return EnumActionResult.PASS;

        var state = world.getBlockState(pos);
        var replacement = replacement(state, current, injector.getDirection());
        if (replacement == null) return EnumActionResult.PASS;
        if (world.isRemote) return EnumActionResult.SUCCESS;

        var data = source.writeToNBT(new NBTTagCompound());
        var pedestal = injector.getStackInPedestal();
        if (state.getBlock() != replacement.getBlock()) injector.setStackInPedestal(ItemStack.EMPTY);
        if (!world.setBlockState(pos, replacement, 3)) {
            injector.setStackInPedestal(pedestal);
            return EnumActionResult.FAIL;
        }
        var target = world.getTileEntity(pos);
        if (target != null && target != source) {
            target.readFromNBT(data);
            target.markDirty();
            world.notifyBlockUpdate(pos, replacement, replacement, 3);
        }
        if (!player.capabilities.isCreativeMode) stack.shrink(1);
        player.getCooldownTracker().setCooldown(this, 10);
        player.sendStatusMessage(new TextComponentTranslation(TOOLTIP + ".0"), true);
        return EnumActionResult.SUCCESS;
    }

    @Nullable
    private IBlockState replacement(IBlockState state, int current, EnumFacing facing) {
        var block = state.getBlock();
        var id = block.getRegistryName();
        if (INJECTOR.equals(id)) return block.getStateFromMeta(tier);
        if (!markedInjector(current).equals(id)) return null;
        var targetId = markedInjector(tier);
        var target = ForgeRegistries.BLOCKS.getValue(targetId);
        return target == null || !targetId.equals(target.getRegistryName()) ? null : target.getStateFromMeta(facing.getIndex());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> lines, ITooltipFlag flag) {
        var key = "info.thermalfoundation.upgrade." + (conversion ? "full" : "incremental");
        lines.add(I18n.format(key + ".0"));
        lines.add(I18n.format(key + ".1"));
        lines.add(I18n.format(TOOLTIP));
    }
}

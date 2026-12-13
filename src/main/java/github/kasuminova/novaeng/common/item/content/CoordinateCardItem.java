package github.kasuminova.novaeng.common.item.content;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public final class CoordinateCardItem extends PackMaterialItem {
    public CoordinateCardItem() {
        super(1, EnumRarity.COMMON, false);
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing face,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        if (!world.isRemote) {
            var stack = player.getHeldItem(hand);
            var tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            int dimension = world.provider.getDimension();
            tag.setInteger("x", pos.getX());
            tag.setInteger("y", pos.getY());
            tag.setInteger("z", pos.getZ());
            tag.setInteger("dim", dimension);
            tag.setIntArray("pos", new int[]{pos.getX(), pos.getY(), pos.getZ(), dimension});
            tag.setString("binding", "yes!");
            var display = stack.getSubCompound("display");
            if (display != null) display.removeTag("Lore");
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> lines, ITooltipFlag flag) {
        lines.add(I18n.format("new.pack_materials.zbk.tooltips"));
        var tag = stack.getTagCompound();
        var display = stack.getSubCompound("display");
        if (tag == null || !tag.hasKey("binding") || (display != null && display.hasKey("Lore"))) return;
        int[] pos = tag.getIntArray("pos");
        if (pos.length != 4) return;
        lines.add(I18n.format("item.novaeng_core.zbk.dimension", pos[3]));
        lines.add(I18n.format("item.novaeng_core.zbk.coordinate", "x", pos[0]));
        lines.add(I18n.format("item.novaeng_core.zbk.coordinate", "y", pos[1]));
        lines.add(I18n.format("item.novaeng_core.zbk.coordinate", "z", pos[2]));
    }
}

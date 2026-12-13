package github.kasuminova.novaeng.common.item.content;

import github.kasuminova.novaeng.common.handler.OreHandler;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Sets the Immersive Engineering mineral override for the player's current chunk.
 */
public final class OreVeinItem extends PackMaterialItem {
    private final String mineral;

    public OreVeinItem(String mineral) {
        super(1, EnumRarity.COMMON, false);
        this.mineral = mineral;
        OreHandler.registerOreVein(mineral, this);
    }

    @Override
    public String getTranslationKey() {
        return "item.novaeng_core.huanxing";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> lines, ITooltipFlag flag) {
        var key = "desc.immersiveengineering.info.mineral." + mineral;
        lines.add(I18n.format("new.pack_materials.huanxing.tooltip1", I18n.hasKey(key) ? I18n.format(key) : mineral));
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && OreHandler.setOreVein(world, player.getPosition(), mineral)) {
            player.sendMessage(new TextComponentTranslation(
                "chat.immersiveengineering.command.mineral.set.sucess", mineral));
            player.sendMessage(new TextComponentTranslation(
                "chat.immersiveengineering.command.mineral.setDepletion.sucess", "0"));
            stack.shrink(1);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}

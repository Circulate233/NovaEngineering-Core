package github.kasuminova.novaeng.common.item.content;

import github.kasuminova.novaeng.common.handler.IEHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

/**
 * Creates the Immersive Engineering core sample at the player's current chunk.
 */
public final class MineralProbeItem extends PackMaterialItem {
    public MineralProbeItem() {
        super(64, EnumRarity.COMMON, false);
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            IEHandler.giveCoresample(world, player, stack, true);
            stack.shrink(1);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}

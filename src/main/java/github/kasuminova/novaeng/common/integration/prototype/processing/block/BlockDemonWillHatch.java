package github.kasuminova.novaeng.common.integration.prototype.processing.block;

import ae2.block.AEBaseBlockItem;
import com.circulation.prototype_eng.block.HatchBlock;
import github.kasuminova.novaeng.NovaEngineeringCore;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.core.CreativeTabNovaEng;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class BlockDemonWillHatch extends HatchBlock<DemonWillHatch> {
    public static final BlockDemonWillHatch INSTANCE = new BlockDemonWillHatch();

    private BlockDemonWillHatch() {
        super(id("demon_will_hatch"), DemonWillHatch.class, 5);
        setCreativeTab(CreativeTabNovaEng.INSTANCE);
    }

    @Override
    protected DemonWillHatch createHatch(World world, IBlockState state) {
        return new DemonWillHatch();
    }

    @Override
    public AEBaseBlockItem createItem() {
        var item = super.createItem();
        item.setMaxStackSize(1);
        return item;
    }

    @Override
    public boolean onBlockActivated(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state,
                                    EntityPlayer player, @NotNull EnumHand hand, @NotNull EnumFacing face,
                                    float hitX, float hitY, float hitZ) {
        if (player.isSneaking() || !world.isBlockModifiable(player, pos)) return false;
        if (!world.isRemote)
            player.openGui(NovaEngineeringCore.instance, CommonProxy.GuiType.DEMON_WILL_HATCH.ordinal(),
                world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }
}

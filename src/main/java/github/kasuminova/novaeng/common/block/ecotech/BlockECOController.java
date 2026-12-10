package github.kasuminova.novaeng.common.block.ecotech;

import ae2.api.orientation.BlockOrientation;
import ae2.api.orientation.IOrientationStrategy;
import ae2.api.orientation.OrientationStrategies;
import ae2.api.orientation.RelativeSide;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.block.MachineControllerBlock;
import github.kasuminova.novaeng.common.tile.ecotech.EPartController;
import github.kasuminova.novaeng.common.core.CreativeTabNovaEng;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class BlockECOController<T extends EPartController<?>> extends MachineControllerBlock<T> {
    protected BlockECOController(MachineType type, Class<T> tileClass) {
        super(type, type.id(), tileClass);
        setHardness(20.0F);
        setResistance(2000.0F);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(CreativeTabNovaEng.INSTANCE);
        fullBlock = false;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public String getTranslationKey() {
        return "tile.novaeng_core." + type().id().getPath();
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.horizontalFacing();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BlockHorizontal.FACING, FORMED);
    }

    @Override
    public IBlockState state(IBlockState state, BlockOrientation orientation) {
        return state.withProperty(BlockHorizontal.FACING, orientation.getSide(RelativeSide.FRONT));
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BlockHorizontal.FACING).getHorizontalIndex();
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float x, float y, float z,
                                            int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(BlockHorizontal.FACING, placer.getHorizontalFacing().getOpposite());
    }
}

package github.kasuminova.novaeng.common.block.ecotech.ecalculator;

import ae2.api.orientation.BlockOrientation;
import ae2.block.AEBaseBlockItem;
import com.circulation.prototype_eng.item.ControllerOrientationTool;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.block.ecotech.BlockECOController;
import github.kasuminova.novaeng.common.integration.prototype.ECOMachines;
import github.kasuminova.novaeng.common.item.ecalculator.ItemECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;

import javax.annotation.Nonnull;
import java.util.Map;

@SuppressWarnings("deprecation")
public class BlockECalculatorController extends BlockECOController<ECalculatorController> {
    public static final Map<ResourceLocation, BlockECalculatorController> REGISTRY = new Object2ObjectArrayMap<>();
    public static final BlockECalculatorController L4;
    public static final BlockECalculatorController L6;
    public static final BlockECalculatorController L9;

    static {
        L4 = new BlockECalculatorController("l4");
        REGISTRY.put(L4.getRegistryName(), L4);
        L6 = new BlockECalculatorController("l6");
        REGISTRY.put(L6.getRegistryName(), L6);
        L9 = new BlockECalculatorController("l9");
        REGISTRY.put(L9.getRegistryName(), L9);
    }

    public BlockECalculatorController(final String level) {
        super(ECOMachines.type("extendable_calculator_subsystem_" + level), ECalculatorController.class);
    }

    @Override
    public AEBaseBlockItem createItem() {
        return new ItemECalculatorController(this);
    }

    @Nonnull
    public IBlockState getActualState(@Nonnull IBlockState state, @Nonnull IBlockAccess worldIn, @Nonnull BlockPos pos) {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            return super.getActualState(state, worldIn, pos);
        }
        return state;
    }

    @Override
    public int getLightValue(@Nonnull final IBlockState state) {
        return state.getValue(FORMED) ? 12 : 4;
    }

    @Override
    public boolean onBlockActivated(final World worldIn, @Nonnull final BlockPos pos, @Nonnull final IBlockState state, @Nonnull final EntityPlayer playerIn, @Nonnull final EnumHand hand, @Nonnull final EnumFacing facing, final float hitX, final float hitY, final float hitZ) {
        if (playerIn.isSneaking() || playerIn.getHeldItem(hand).getItem() instanceof ControllerOrientationTool
            || ControllerOrientationTool.rotating(playerIn.getHeldItemOffhand()))
            return false;
        if (!worldIn.isRemote) {
            TileEntity te = worldIn.getTileEntity(pos);
            if (te instanceof ECalculatorController) {
                playerIn.openGui(Tags.MOD_ID, CommonProxy.GuiType.ECALCULATOR_CONTROLLER.ordinal(), worldIn, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return true;
    }

    @Override
    protected ECalculatorController createController(World world, IBlockState state) {
        return new ECalculatorController(type(), BlockOrientation.get(getOrientationStrategy(), state));
    }
}

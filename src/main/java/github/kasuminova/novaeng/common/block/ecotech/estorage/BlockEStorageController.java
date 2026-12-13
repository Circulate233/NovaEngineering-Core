package github.kasuminova.novaeng.common.block.ecotech.estorage;

import ae2.api.orientation.BlockOrientation;
import ae2.block.AEBaseBlockItem;
import com.circulation.prototype_eng.item.ControllerOrientationTool;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.block.ecotech.BlockECOController;
import github.kasuminova.novaeng.common.integration.prototype.ECOMachines;
import github.kasuminova.novaeng.common.item.estorage.ItemEStorageController;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import java.util.Map;

@SuppressWarnings("deprecation")
public class BlockEStorageController extends BlockECOController<EStorageController> {
    public static final Map<ResourceLocation, BlockEStorageController> REGISTRY = new Object2ObjectArrayMap<>();
    public static final BlockEStorageController L4;
    public static final BlockEStorageController L6;
    public static final BlockEStorageController L9;

    public static final AxisAlignedBB FORMED_AABB = new AxisAlignedBB(-1.0D, -1.0D, -1.0D, 1.0D, 2.0D, 1.0D);

    static {
        L4 = new BlockEStorageController("l4");
        REGISTRY.put(L4.getRegistryName(), L4);
        L6 = new BlockEStorageController("l6");
        REGISTRY.put(L6.getRegistryName(), L6);
        L9 = new BlockEStorageController("l9");
        REGISTRY.put(L9.getRegistryName(), L9);
    }

    public BlockEStorageController(final String level) {
        super(ECOMachines.type("extendable_digital_storage_subsystem_" + level), EStorageController.class);
    }

    @Override
    public AEBaseBlockItem createItem() {
        return new ItemEStorageController(this);
    }

    @Override
    public int getLightValue(@Nonnull final IBlockState state) {
        return state.getValue(FORMED) ? 10 : 0;
    }

    @Override
    public boolean onBlockActivated(final World worldIn, @Nonnull final BlockPos pos, @Nonnull final IBlockState state, @Nonnull final EntityPlayer playerIn, @Nonnull final EnumHand hand, @Nonnull final EnumFacing facing, final float hitX, final float hitY, final float hitZ) {
        if (playerIn.isSneaking() || playerIn.getHeldItem(hand).getItem() instanceof ControllerOrientationTool
            || ControllerOrientationTool.rotating(playerIn.getHeldItemOffhand()))
            return false;
        if (!worldIn.isRemote) {
            TileEntity te = worldIn.getTileEntity(pos);
            if (te instanceof EStorageController) {
                playerIn.openGui(Tags.MOD_ID, CommonProxy.GuiType.ESTORAGE_CONTROLLER.ordinal(), worldIn, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return true;
    }

    @Override
    protected EStorageController createController(World world, IBlockState state) {
        return new EStorageController(type(), BlockOrientation.get(getOrientationStrategy(), state));
    }
}

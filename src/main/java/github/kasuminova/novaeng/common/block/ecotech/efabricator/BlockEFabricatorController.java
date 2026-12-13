package github.kasuminova.novaeng.common.block.ecotech.efabricator;

import ae2.api.orientation.BlockOrientation;
import ae2.block.AEBaseBlockItem;
import com.circulation.prototype_eng.item.ControllerOrientationTool;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.common.block.ecotech.BlockECOController;
import github.kasuminova.novaeng.common.integration.prototype.ECOMachines;
import github.kasuminova.novaeng.common.item.efabriactor.ItemEFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import java.util.Map;

@SuppressWarnings("deprecation")
public class BlockEFabricatorController extends BlockECOController<EFabricatorController> {
    public static final Map<ResourceLocation, BlockEFabricatorController> REGISTRY = new Object2ObjectArrayMap<>();
    public static final BlockEFabricatorController L4;
    public static final BlockEFabricatorController L6;
    public static final BlockEFabricatorController L9;

    static {
        L4 = new BlockEFabricatorController("l4");
        REGISTRY.put(L4.getRegistryName(), L4);
        L6 = new BlockEFabricatorController("l6");
        REGISTRY.put(L6.getRegistryName(), L6);
        L9 = new BlockEFabricatorController("l9");
        REGISTRY.put(L9.getRegistryName(), L9);
    }

    public BlockEFabricatorController(final String level) {
        super(ECOMachines.type("extendable_fabricator_subsystem_" + level), EFabricatorController.class);
    }

    @Override
    public AEBaseBlockItem createItem() {
        return new ItemEFabricatorController(this);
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
            if (te instanceof EFabricatorController) {
                playerIn.openGui(Tags.MOD_ID, CommonProxy.GuiType.EFABRICATOR_CONTROLLER.ordinal(), worldIn, pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return true;
    }

    @Override
    protected EFabricatorController createController(World world, IBlockState state) {
        return new EFabricatorController(type(), BlockOrientation.get(getOrientationStrategy(), state));
    }
}

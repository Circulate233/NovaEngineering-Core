package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.block.MachineControllerBlock;
import com.circulation.prototype_eng.item.ControllerOrientationTool;
import github.kasuminova.novaeng.common.CommonProxy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public final class GeocentricDrillBlock extends MachineControllerBlock<GeocentricDrillBlockEntity> {
    public GeocentricDrillBlock(MachineType type) {
        super(type, new ResourceLocation(Tags.MOD_ID, "geocentric_drill_controller"), GeocentricDrillBlockEntity.class);
    }

    @Override
    protected GeocentricDrillBlockEntity createController(World world, IBlockState state) {
        return new GeocentricDrillBlockEntity(type(), getOrientation(state));
    }

    @Override
    public boolean onBlockActivated(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state,
                                    @NotNull EntityPlayer player, @NotNull EnumHand hand, @NotNull EnumFacing side,
                                    float hitX, float hitY, float hitZ) {
        if (player.isSneaking() || player.getHeldItem(hand).getItem() instanceof ControllerOrientationTool
            || ControllerOrientationTool.rotating(player.getHeldItemOffhand())) return false;
        if (!world.isRemote && world.getTileEntity(pos) instanceof GeocentricDrillBlockEntity) {
            player.openGui(Tags.MOD_ID, CommonProxy.GuiType.GEOCENTRIC_DRILL_CONTROLLER.ordinal(), world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}

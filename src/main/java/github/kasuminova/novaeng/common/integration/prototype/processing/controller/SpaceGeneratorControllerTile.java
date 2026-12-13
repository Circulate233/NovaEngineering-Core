package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import ae2.api.orientation.BlockOrientation;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.block.MachineControllerBlock;
import com.circulation.prototype_eng.machine.MachineControllerBlockEntity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

public final class SpaceGeneratorControllerTile extends MachineControllerBlockEntity {
    public static final int CORE_HEIGHT = 10;

    public SpaceGeneratorControllerTile() {
    }

    private SpaceGeneratorControllerTile(MachineType type, BlockOrientation orientation) {
        super(type, orientation);
    }

    public static MachineControllerBlock<SpaceGeneratorControllerTile> block(MachineType type) {
        return new MachineControllerBlock<>(type, id("space_generator_controller"), SpaceGeneratorControllerTile.class) {
            @Override
            protected SpaceGeneratorControllerTile createController(World world, IBlockState state) {
                return new SpaceGeneratorControllerTile(type(), getOrientation(state));
            }
        };
    }

    @Override
    @SideOnly(Side.CLIENT)
    public @NotNull AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(pos.up(CORE_HEIGHT)).grow(6);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }
}

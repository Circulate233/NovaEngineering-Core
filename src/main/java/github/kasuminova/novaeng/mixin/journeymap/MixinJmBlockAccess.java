package github.kasuminova.novaeng.mixin.journeymap;

import journeymap.client.world.JmBlockAccess;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = JmBlockAccess.class, remap = false)
public abstract class MixinJmBlockAccess {

    // Match Forge's render access: looking up a tile must not create or register it.
    @Redirect(method = "getTileEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/tileentity/TileEntity;",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getTileEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/tileentity/TileEntity;"),
        remap = true, require = 1)
    private TileEntity nova$checkTileEntity(final World world, final BlockPos pos) {
        return world.getChunk(pos).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
    }
}

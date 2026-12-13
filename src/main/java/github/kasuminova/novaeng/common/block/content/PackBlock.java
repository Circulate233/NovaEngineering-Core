package github.kasuminova.novaeng.common.block.content;

import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

/**
 * Native material block properties formerly supplied by ContentTweaker.
 */
@SuppressWarnings("deprecation")
public class PackBlock extends Block {
    public PackBlock(String name, boolean fullCube, boolean translucent, int lightOpacity, float lightValue,
                     float hardness, float resistance, int harvestLevel, CreativeTabs tab) {
        super(Material.IRON);
        setRegistryName(new ResourceLocation(Tags.MOD_ID, name));
        setTranslationKey(Tags.MOD_ID + "." + name);
        setCreativeTab(tab);
        setLightOpacity(lightOpacity);
        setLightLevel(lightValue);
        setHardness(hardness);
        setResistance(resistance);
        setHarvestLevel("pickaxe", harvestLevel);
        setSoundType(SoundType.METAL);
        this.fullBlock = fullCube;
        this.translucent = translucent;
    }

    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state) {
        return fullBlock;
    }

    @Override
    public boolean isFullCube(@NotNull IBlockState state) {
        return fullBlock;
    }

    @Override
    public boolean isNormalCube(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return fullBlock;
    }

    @Override
    public boolean isSideSolid(@NotNull IBlockState state, @NotNull IBlockAccess world,
                               @NotNull BlockPos pos, @NotNull EnumFacing side) {
        return fullBlock;
    }

    @Override
    public boolean canEntitySpawn(@NotNull IBlockState state, @NotNull Entity entity) {
        return true;
    }

    @Override
    public boolean canSilkHarvest(@NotNull World world, @NotNull BlockPos pos,
                                  @NotNull IBlockState state, @NotNull EntityPlayer player) {
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state,
                                                     @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return BlockFaceShape.SOLID;
    }
}

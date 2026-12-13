package github.kasuminova.novaeng.common.integration.ae2;

import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.AEItemKey;
import com.formlesslab.ae2additions.init.ModContent;
import github.kasuminova.novaeng.common.block.BlockAngel;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;

public final class PackInfinityCells {
    private PackInfinityCells() {
    }

    public static void register() {
        var air = FluidRegistry.getFluid("ic2air");
        if (air != null) ModContent.registerInfinityCell("novaeng_air", ObjectList.of(() -> AEFluidKey.of(air)), null);
        ModContent.registerInfinityCell("novaeng_lava", ObjectList.of(() -> AEFluidKey.of(FluidRegistry.LAVA)), null);
        var angelBlock = AEItemKey.of(new ItemStack(BlockAngel.INSTANCE));
        ModContent.registerInfinityCell("novaeng_angel_block", ObjectList.of(() -> angelBlock), null);
    }
}

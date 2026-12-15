package github.kasuminova.novaeng.mixin.geometry.actinium;

import com.dhj.actinium.render.FastLitItemDisplayListCache;
import com.llamalad7.mixinextras.sugar.Local;
import github.kasuminova.novaeng.client.geometry.CompactModel;
import github.kasuminova.novaeng.client.geometry.item.CompactItemModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.color.ItemColors;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

@Mixin(value = FastLitItemDisplayListCache.class, remap = false)
public abstract class MixinGeometryDisplayLists {
    @Unique
    private static final String GET_OR_COMPILE = "getOrCompile(Lnet/minecraft/client/renderer/RenderItem;"
        + "Lnet/minecraft/client/renderer/block/model/IBakedModel;Ljava/util/List;"
        + "Lcom/gtnewhorizons/angelica/rendering/items/ItemModelGeometry;ILnet/minecraft/item/ItemStack;)"
        + "Lcom/dhj/actinium/render/FastLitItemDisplayListCache$CachedDisplayList;";

    // Only the display-list path reads our private geometry. Dropped-item instancing uses public quads.
    @Redirect(method = GET_OR_COMPILE, at = @At(value = "INVOKE",
        target = "Lcom/dhj/actinium/render/FastLitItemDisplayListCache;isStableModel(Lnet/minecraft/client/renderer/block/model/IBakedModel;)Z"), require = 1)
    private static boolean novaeng$isStableModel(final IBakedModel model) {
        if (model instanceof CompactItemModel item)
            return item.novaeng$isItemFormat() && !item.novaeng$isGeometryExposed();
        if (model instanceof CompactModel compact && compact.novaeng$isGeometryExposed()) return false;
        return FastLitItemDisplayListCache.isStableModel(model);
    }

    @Shadow
    private static int getCacheability(final List<BakedQuad> quads) {
        throw new AssertionError();
    }

    @Redirect(method = GET_OR_COMPILE, at = @At(value = "INVOKE",
        target = "Lcom/dhj/actinium/render/FastLitItemDisplayListCache;getCacheability(Ljava/util/List;)I"), require = 1)
    private static int novaeng$format(final List<BakedQuad> quads,
                                      @Local(argsOnly = true) final IBakedModel model) {
        return model instanceof CompactItemModel item && item.novaeng$isItemFormat() && !item.novaeng$isGeometryExposed() ? 0 : getCacheability(quads);
    }

    @Redirect(method = GET_OR_COMPILE, at = @At(value = "INVOKE",
        target = "Lcom/dhj/actinium/render/FastLitItemDisplayListCache;getQuadColors(Lnet/minecraft/client/renderer/color/ItemColors;Ljava/util/List;ILnet/minecraft/item/ItemStack;)[I"), require = 1)
    private static int[] novaeng$colors(final ItemColors itemColors, final List<BakedQuad> quads,
                                        final int color, final ItemStack stack,
                                        @Local(argsOnly = true) final IBakedModel model) {
        // Arbitrary tint callbacks may vary per invocation: keep the original per-quad sampling for them.
        if (model instanceof CompactItemModel item && item.novaeng$isItemFormat() && !item.novaeng$isGeometryExposed() && (color != -1 || stack == null || stack.isEmpty() ||
            !((AccessorGeometryItemColors) itemColors).novaeng$colors().containsKey(stack.getItem().delegate)))
            return new int[]{color};
        return FastLitItemDisplayListCache.getQuadColors(itemColors, quads, color, stack);
    }
}

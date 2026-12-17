package github.kasuminova.novaeng.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import github.kasuminova.novaeng.client.texture.StitchSearch;
import net.minecraft.client.renderer.texture.Stitcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(Stitcher.class)
public abstract class MixinStitcher {
    @Shadow
    @Final
    private List<Stitcher.Slot> stitchSlots;

    @Shadow
    protected abstract boolean expandAndAllocateSlot(Stitcher.Holder holder);

    // Only the sorted, append-only loop owns a cursor. Cache hits, repairs and direct
    // allocateSlot calls never enter here. A replacement stitcher may omit the loop.
    @WrapOperation(method = "doStitch", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/texture/Stitcher;allocateSlot(Lnet/minecraft/client/renderer/texture/Stitcher$Holder;)Z"),
        require = 0)
    private boolean nova$place(final Stitcher stitcher, final Stitcher.Holder holder, final Operation<Boolean> original,
                               @Share("novaSearch") final LocalRef<StitchSearch> search) {
        if (search.get() == null) search.set(new StitchSearch());
        final StitchSearch cursor = search.get();
        if (!cursor.begin(stitchSlots, holder)) return original.call(stitcher, holder);
        return cursor.place(stitchSlots, holder) || expandAndAllocateSlot(holder);
    }
}

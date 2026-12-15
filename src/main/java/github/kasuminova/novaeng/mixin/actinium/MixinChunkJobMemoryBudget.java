package github.kasuminova.novaeng.mixin.actinium;

import dhj.embeddedt.embeddium.impl.render.chunk.compile.ChunkTaskOutput;
import dhj.embeddedt.embeddium.impl.render.chunk.compile.executor.ChunkJobResult;
import dhj.embeddedt.embeddium.impl.render.chunk.compile.executor.ChunkJobTyped;
import github.kasuminova.novaeng.client.memory.BudgetOutputAccess;
import github.kasuminova.novaeng.client.memory.BuildMemory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Uses fields on the existing job instead of allocating a lease or wrapping its consumer.
 */
@Mixin(value = ChunkJobTyped.class, remap = false)
public abstract class MixinChunkJobMemoryBudget {
    @Unique
    private long nova$reservedBytes;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void nova$reserveJob(final CallbackInfo ci) {
        nova$reservedBytes = BuildMemory.BUDGET.reserve();
    }

    @Redirect(method = "executeCaptured", at = @At(value = "INVOKE",
        target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"), require = 1)
    private void nova$transferOutput(final Consumer<Object> callback, final Object result) {
        if (!(result instanceof ChunkJobResult.Success<?> success && success.output() instanceof ChunkTaskOutput output)) {
            BuildMemory.BUDGET.complete(nova$reservedBytes, 0);
            callback.accept(result);
            return;
        }
        final long bytes = output.uploadBytes();
        BuildMemory.BUDGET.complete(nova$reservedBytes, bytes);
        if (bytes != 0) {
            ((BudgetOutputAccess) output).nova$attachOutputBudget(BuildMemory.BUDGET, bytes);
        }
        try {
            callback.accept(result);
        } catch (final Throwable failure) {
            ((BudgetOutputAccess) output).nova$releaseOutputBudget();
            throw failure;
        }
    }
}

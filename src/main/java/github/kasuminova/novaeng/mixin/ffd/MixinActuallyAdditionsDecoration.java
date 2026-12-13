package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import de.ellpeck.actuallyadditions.mod.gen.AAWorldGen;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import org.spongepowered.asm.mixin.Mixin;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = AAWorldGen.class, remap = false)
public abstract class MixinActuallyAdditionsDecoration {
    @WrapMethod(method = "onWorldDecoration", require = 1)
    private void nova$decorate(DecorateBiomeEvent.Decorate event, Operation<Void> original) {
        try (var scope = FFDHeightHooks.isExtended(event.getWorld()) ? FFDHeightHooks.enterExtendedWorldgenHeight() : null) {
            original.call(event);
        }
    }
}

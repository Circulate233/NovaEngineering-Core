package github.kasuminova.novaeng.mixin.ffd;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import org.spongepowered.asm.mixin.Mixin;
import vazkii.botania.common.core.handler.BiomeDecorationHandler;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

@Mixin(value = BiomeDecorationHandler.class, remap = false)
public abstract class MixinBotaniaDecoration {
    @WrapMethod(method = "onWorldDecoration", require = 1)
    private static void nova$decorate(DecorateBiomeEvent.Decorate event, Operation<Void> original) {
        try (var scope = FFDHeightHooks.isExtended(event.getWorld()) ? FFDHeightHooks.enterExtendedWorldgenHeight() : null) {
            original.call(event);
        }
    }
}

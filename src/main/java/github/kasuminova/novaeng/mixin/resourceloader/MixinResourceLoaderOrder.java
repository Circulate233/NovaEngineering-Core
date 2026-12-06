package github.kasuminova.novaeng.mixin.resourceloader;

import github.kasuminova.novaeng.client.resource.ResourceLoaderLayers;
import lumien.resourceloader.ResourceLoader;
import lumien.resourceloader.loader.NormalResourceLoader;
import lumien.resourceloader.loader.OverridingResourceLoader;
import net.minecraft.client.resources.IResourcePack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ResourceLoader.class, remap = false)
public abstract class MixinResourceLoaderOrder {
    @Shadow
    static NormalResourceLoader normalResourceLoader;
    @Shadow
    static OverridingResourceLoader overridingResourceLoader;

    @Inject(method = "insertForcedPack", at = @At("TAIL"), require = 1)
    private static void nova$placeBeforeSelectedPacks(final List<IResourcePack> resourcePackList, final CallbackInfo ci) {
        ResourceLoaderLayers.arrange(resourcePackList, normalResourceLoader, overridingResourceLoader);
    }
}

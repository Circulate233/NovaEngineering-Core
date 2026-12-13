package github.kasuminova.novaeng.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import github.kasuminova.novaeng.client.resource.ResourceLoaderLayers;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.Locale;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

@Mixin(Locale.class)
public abstract class MixinLocaleResourceLoaderOrder {
    @Unique
    private ResourceLoaderLayers.Reload nova$reload;

    @Inject(method = "loadLocaleDataFiles", at = @At("HEAD"), require = 1)
    private void nova$beginLayers(final IResourceManager manager, final List<String> languages, final CallbackInfo ci) {
        nova$reload = ResourceLoaderLayers.begin(manager, (InvokerLocale) this);
    }

    @WrapOperation(method = "loadLocaleDataFiles", at = @At(value = "INVOKE",
        target = "Ljava/util/Iterator;next()Ljava/lang/Object;", ordinal = 0), require = 1)
    private Object nova$advanceLanguage(final Iterator<?> iterator, final Operation<Object> original) {
        final Object language = original.call(iterator);
        nova$reload.nextLanguage((String) language);
        return language;
    }

    @WrapOperation(method = "loadLocaleDataFiles", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/resources/IResourceManager;getAllResources(Lnet/minecraft/util/ResourceLocation;)Ljava/util/List;"), require = 1)
    private List<IResource> nova$loadModsFirst(final IResourceManager manager, final ResourceLocation location,
                                               final Operation<List<IResource>> original) {
        try {
            return nova$reload.modResources(original.call(manager, location));
        } catch (final Exception failure) {
            // Operation.call propagates the target's checked exceptions without declaring them.
            if (failure instanceof IOException ioFailure && !(failure instanceof FileNotFoundException)) {
                throw ResourceLoaderLayers.languageFailure(location, "resource manager", ioFailure);
            }
            throw failure;
        }
    }

    @Inject(method = "loadLocaleDataFiles", at = @At("TAIL"), require = 1)
    private void nova$finishLayers(final IResourceManager manager, final List<String> languages, final CallbackInfo ci) {
        nova$reload.finishLanguage();
        ((InvokerLocale) this).nova$checkUnicode();
        nova$reload = null;
    }
}

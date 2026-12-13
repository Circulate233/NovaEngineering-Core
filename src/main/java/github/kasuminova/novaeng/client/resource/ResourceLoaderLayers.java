package github.kasuminova.novaeng.client.resource;

import github.kasuminova.novaeng.mixin.minecraft.InvokerLocale;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import java.util.List;
import java.util.Set;

/**
 * Keeps external resources below selected packs, including cross-namespace language keys.
 */
public final class ResourceLoaderLayers {
    private static final Logger LOGGER = LogManager.getLogger("NovaCore/ResourceLoader");
    // The initial vanilla reload can run before external resource packs have been attached.
    private static volatile Layers active = new Layers(ObjectLists.emptyList(), ObjectSets.emptySet());

    private ResourceLoaderLayers() {
    }

    public static void arrange(final List<IResourcePack> packs, final IResourcePack normal,
                               final IResourcePack overriding) {
        final int normalIndex = packs.indexOf(normal);
        final int overridingIndex = packs.lastIndexOf(overriding);
        if (normalIndex < 0 || overridingIndex < 0) {
            final String message = "Resource Loader did not attach both external resource packs";
            LOGGER.error(message);
            throw new IllegalStateException(message);
        }
        packs.remove(overridingIndex);
        final int insertionIndex = normalIndex - (overridingIndex < normalIndex ? 1 : 0);
        packs.add(insertionIndex + 1, overriding);

        // Minecraft may reuse or clear its mutable list after a failed reload.
        // This reload's language readers must retain a stable pack snapshot.
        final int count = packs.size() - insertionIndex;
        final List<IResourcePack> externalAndSelected = new ObjectArrayList<>(count);
        final Set<String> names = new ObjectOpenHashSet<>(count);
        for (int index = insertionIndex; index < packs.size(); index++) {
            final IResourcePack pack = packs.get(index);
            externalAndSelected.add(pack);
            names.add(pack.getPackName());
        }
        active = new Layers(externalAndSelected, names);
    }

    public static Reload begin(final IResourceManager manager, final InvokerLocale reader) {
        return new Reload(active, manager, reader);
    }

    public static UncheckedIOException languageFailure(final ResourceLocation location, final String pack,
                                                       final IOException failure) {
        LOGGER.error("Failed to load language resource {} from {}", location, pack, failure);
        return new UncheckedIOException("Failed to load " + location + " from " + pack, failure);
    }

    public static final class Reload {
        private final Layers layers;
        private final IResourceManager manager;
        private final InvokerLocale reader;
        private String language;

        private Reload(final Layers layers, final IResourceManager manager, final InvokerLocale reader) {
            this.layers = layers;
            this.manager = manager;
            this.reader = reader;
        }

        public void nextLanguage(final String next) {
            finishLanguage();
            language = next;
        }

        public List<IResource> modResources(final List<IResource> resources) {
            boolean hasLateResource = false;
            for (final IResource resource : resources) {
                if (layers.packNames().contains(resource.getResourcePackName())) {
                    hasLateResource = true;
                    break;
                }
            }
            if (!hasLateResource) {
                return resources;
            }
            final var mods = new ObjectArrayList<IResource>(resources.size());
            for (final IResource resource : resources) {
                if (layers.packNames().contains(resource.getResourcePackName())) {
                    try {
                        resource.close();
                    } catch (final IOException failure) {
                        throw languageFailure(resource.getResourceLocation(), resource.getResourcePackName(), failure);
                    }
                } else {
                    mods.add(resource);
                }
            }
            return ObjectLists.unmodifiable(mods);
        }

        public void finishLanguage() {
            if (language == null) {
                return;
            }
            final String path = "lang/" + language + ".lang";
            language = null;
            // Apply each whole pack as a layer, irrespective of namespace-set iteration order.
            for (final IResourcePack pack : layers.packs()) {
                for (final String namespace : manager.getResourceDomains()) {
                    final ResourceLocation location = new ResourceLocation(namespace, path);
                    if (pack.resourceExists(location)) {
                        try (InputStream stream = pack.getInputStream(location)) {
                            reader.nova$loadLocaleData(stream);
                        } catch (final IOException failure) {
                            throw languageFailure(location, pack.getPackName(), failure);
                        }
                    }
                }
            }
        }
    }

    private record Layers(List<IResourcePack> packs, Set<String> packNames) {
    }
}

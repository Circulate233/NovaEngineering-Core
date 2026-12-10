package github.kasuminova.novaeng.common.integration.prototype;

import ae2.core.localization.LocalizationEnum;
import com.circulation.prototype_eng.api.network.resource.NetworkResourceType;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;

public final class NovaNetworkResources {
    public static final NetworkResourceType COMPUTE = NetworkResourceType.network(id("compute"), text("resource.novaeng_core.compute"), "%.2f CP/t");
    public static final NetworkResourceType COOLING = NetworkResourceType.computer(id("cooling"), text("resource.novaeng_core.cooling"), "%.2f HU/t");
    public static final NetworkResourceType MEMORY = NetworkResourceType.computer(id("memory"), text("resource.novaeng_core.memory"), "%.2f CP");

    private NovaNetworkResources() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(Tags.MOD_ID, path);
    }

    public static LocalizationEnum text(String key) {
        return () -> key;
    }
}

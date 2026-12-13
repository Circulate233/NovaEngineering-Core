package github.kasuminova.novaeng.common.registry;

import ae2.core.definitions.ItemDefinition;
import github.kasuminova.novaeng.common.integration.prototype.NetworkComponentItem;

public final class RegistryNetworkItems {
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_CPU_T1 = RegistryItems.define("hypernet_cpu_t1",
        new NetworkComponentItem(false, 1, 20_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_CPU_T2 = RegistryItems.define("hypernet_cpu_t2",
        new NetworkComponentItem(false, 5, 90_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_CPU_T3 = RegistryItems.define("hypernet_cpu_t3",
        new NetworkComponentItem(false, 60, 200_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_CPU_T4 = RegistryItems.define("hypernet_cpu_t4",
        new NetworkComponentItem(false, 675, 7_000_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_GPU_T1 = RegistryItems.define("hypernet_gpu_t1",
        new NetworkComponentItem(false, 25, 300_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_GPU_T2 = RegistryItems.define("hypernet_gpu_t2",
        new NetworkComponentItem(false, 375, 1_000_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_GPU_T3 = RegistryItems.define("hypernet_gpu_t3",
        new NetworkComponentItem(false, 5_000, 70_000_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_GPU_MAX = RegistryItems.define("hypernet_gpu_max",
        new NetworkComponentItem(false, 800_000, 1_500_000_000, true));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_T1 = RegistryItems.define("hypernet_ram_t1",
        new NetworkComponentItem(true, 2, 2_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_T2 = RegistryItems.define("hypernet_ram_t2",
        new NetworkComponentItem(true, 10, 20_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_T3 = RegistryItems.define("hypernet_ram_t3",
        new NetworkComponentItem(true, 125, 150_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_T4 = RegistryItems.define("hypernet_ram_t4",
        new NetworkComponentItem(true, 1_250, 1_000_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_T5 = RegistryItems.define("hypernet_ram_t5",
        new NetworkComponentItem(true, 12_500, 15_000_000, false));
    public static final ItemDefinition<NetworkComponentItem> HYPERNET_RAM_MAX = RegistryItems.define("hypernet_ram_max",
        new NetworkComponentItem(true, 800_000, 15_000_000_000L, true));

    private RegistryNetworkItems() {
    }

    public static void init() {
    }
}

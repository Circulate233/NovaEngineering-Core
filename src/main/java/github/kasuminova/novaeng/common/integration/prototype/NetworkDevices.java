package github.kasuminova.novaeng.common.integration.prototype;

import ae2.api.stacks.AEFluidKey;
import ae2.api.stacks.GenericStack;
import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.ComputerController;
import com.circulation.prototype_eng.api.machine.DataCenterController;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.NetworkCenterController;
import com.circulation.prototype_eng.api.machine.ResearchStationController;
import com.circulation.prototype_eng.api.machine.identity.MachineOwnership;
import com.circulation.prototype_eng.api.machine.persistence.MachineAssembly;
import com.circulation.prototype_eng.api.network.DataCenter;
import com.circulation.prototype_eng.api.network.MachineDataCenterStorage;
import com.circulation.prototype_eng.api.network.NetworkCenter;
import com.circulation.prototype_eng.api.network.NetworkDeviceEvent;
import com.circulation.prototype_eng.api.network.resource.ComputerRecipe;
import com.circulation.prototype_eng.api.network.resource.NetworkComputerComponentRegistrationEvent;
import com.circulation.prototype_eng.api.research.ResearchRegistry;
import com.circulation.prototype_eng.api.research.station.ResearchStation;
import com.circulation.prototype_eng.api.structure.StructureMatch;
import crazypants.enderio.base.init.ModObject;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMaps;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;
import java.util.Locale;

import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COMPUTE;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.COOLING;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.id;
import static github.kasuminova.novaeng.common.integration.prototype.NovaNetworkResources.text;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class NetworkDevices {
    private static final long[] CENTER_ENERGY = {5_000, 100_000, 5_000_000};
    private static final int[] CENTER_CONNECTIONS = {30, 90, 180};
    private static final long[] COMPUTER_ENERGY = {1_000, 100_000, 1_000_000, 5_000_000};
    private static final double[] COMPUTE_LIMITS = {20, 2_000, 24_000, 80_000};
    private static final long[] STATION_ENERGY = {10_000, 2_000_000, 25_000_000};
    private static final ComponentType<MachineInstance, MachineDataCenterStorage> DATABASE =
        MachineDataCenterStorage.component(id("database_t1/storage"), 1, 30, ResearchRegistry.INSTANCE);
    private static List<ComputerRecipe> coolingRecipes;

    private NetworkDevices() {
    }

    @SubscribeEvent
    public static void components(NetworkComputerComponentRegistrationEvent event) {
        var definition = NetworkComponentItem.definition(false, 20, 50_000);
        event.registry().register(new ItemStack(ModObject.itemMaterial.getItem(), 1, 42), (_, _) -> definition);
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        for (int tier = 1; tier <= 3; tier++) {
            int index = tier - 1;
            String center = "computation_center_t" + tier;
            event.registry().register(builder(center)
                .instanceFactory(type -> new NetworkCenterController(type, index + 1, CENTER_CONNECTIONS[index], CENTER_ENERGY[index]))
                .recreated(NetworkCenter.DEVICE).build());
            String station = "research_station_t" + tier;
            event.registry().register(builder(station)
                .instanceFactory(type -> new ResearchStationController(type, index + 1,
                    ResearchProjects.stationRates(index + 1), STATION_ENERGY[index]))
                .recreated(ResearchStation.DEVICE).build());
        }
        for (int tier = 1; tier <= 4; tier++) {
            int index = tier - 1;
            double limit = computeLimit(index, tier == 4 ? 10 : 1);
            event.registry().register(builder("data_processor_t" + tier)
                .instanceFactory(type -> new NetworkComputerController(type, Reference2DoubleMaps.singleton(COMPUTE, limit), coolingRecipes()))
                .recreated(ComputerController.COMPONENTS).recreated(ComputerController.DEVICE)
                .networkEvent(value -> computerSupply(value, index)).build());
        }
        event.registry().register(builder("database_t1")
            .instanceFactory(type -> new DataCenterController(type, DATABASE))
            .component(DATABASE, MachineDataCenterStorage.CODEC).recreated(DataCenter.DEVICE).build());
    }

    private static MachineType.Builder builder(String name) {
        return MachineType.builder(id(name), text("machine.novaeng_core." + name), id(name + "/shape"))
                          .saveRevision("pe-network-v1").component(MachineOwnership.TYPE);
    }

    @SubscribeEvent
    public static void runtime(MachineRuntimeRegistrationEvent event) {
        List<ComputerRecipe> cooling = coolingRecipes();
        for (int tier = 1; tier <= 4; tier++) {
            var type = event.registry().get(id("data_processor_t" + tier));
            event.assembly(MachineAssembly.builder(type, type.saveRevision()).computerRecipes(cooling).build());
        }
    }

    static List<ComputerRecipe> coolingRecipes() {
        if (coolingRecipes == null) {
            coolingRecipes = new ObjectArrayList<>(3);
            addCooling("ice", 100);
            addCooling("liquid_nitrogen", 8);
            addCooling("cryotheum", 7);
        }
        return coolingRecipes;
    }

    private static void addCooling(String name, int amount) {
        Fluid fluid = FluidRegistry.getFluid(name);
        if (fluid != null) {
            coolingRecipes.add(new ComputerRecipe(id("computer_cooling/" + name),
                ObjectLists.singleton(new GenericStack(AEFluidKey.of(fluid), amount)),
                Reference2DoubleMaps.singleton(COOLING, 3_000)));
        }
    }

    static double computeLimit(int tier, int sections) {
        if (tier < 0 || tier >= COMPUTE_LIMITS.length || sections < 1 || sections > (tier == 3 ? 10 : 1)) {
            throw new IllegalArgumentException("Invalid computer tier or matrix size");
        }
        return COMPUTE_LIMITS[tier] * sections;
    }

    private static void computerSupply(NetworkDeviceEvent event, int tier) {
        var computer = (ComputerController) event.machine();
        var lifecycle = computer.lifecycle();
        int sections = tier == 3 ? matrixSize(lifecycle == null ? null : lifecycle.structureMatch()) : 1;
        var values = event.values();
        values.resources.computeDoubleIfPresent(COMPUTE, (_, amount) -> Math.min(amount, computeLimit(tier, sections)));
        long componentEnergy = computer.installedInventory().energyPerTick();
        if (componentEnergy > 0)
            values.energyMultiplier *= 1 + (double) COMPUTER_ENERGY[tier] * sections / componentEnergy;
    }

    private static int matrixSize(StructureMatch match) {
        if (match == null) {
            return 1;
        }
        for (var child : match.children()) {
            if (child.structure().id().getPath().endsWith("/matrix")) {
                return child.repetitions();
            }
        }
        throw new IllegalStateException("Matrix computer has no matched matrix sections");
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Client {
        private Client() {
        }

        @SubscribeEvent
        public static void tooltips(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            ResourceLocation key = stack.getItem().getRegistryName();
            if (key == null) {
                return;
            }
            List<String> lines = event.getToolTip();
            if (stack.getMetadata() == 42 && stack.getItem() == ModObject.itemMaterial.getItem()) {
                componentTooltip(lines, false, 20, 50_000);
                return;
            }
            if (!key.getNamespace().equals(Tags.MOD_ID)) {
                return;
            }
            String name = key.getPath();
            if (stack.getItem() instanceof NetworkComponentItem component) {
                componentTooltip(lines, component.memory(), component.capacity(), component.energy());
                return;
            }
            for (int tier = 1; tier <= 3; tier++) {
                if (name.equals("computation_center_t" + tier + "_controller")) {
                    line(lines, "level", tier);
                    line(lines, "energy", number(CENTER_ENERGY[tier - 1]));
                    line(lines, "concurrency", CENTER_CONNECTIONS[tier - 1]);
                    return;
                }
                if (name.equals("research_station_t" + tier + "_controller")) {
                    line(lines, "level", tier);
                    line(lines, "research_energy", number(STATION_ENERGY[tier - 1]));
                    return;
                }
            }
            if (name.equals("database_t1_controller")) {
                line(lines, "level", 1);
                line(lines, "database_capacity", 30);
                line(lines, "database_concurrency", 1);
                return;
            }
            for (int tier = 1; tier <= 4; tier++) {
                if (!name.equals("data_processor_t" + tier + "_controller")) {
                    continue;
                }
                line(lines, "level", 1);
                boolean matrix = tier == 4;
                line(lines, matrix ? "matrix_energy" : "energy", number(COMPUTER_ENERGY[tier - 1]));
                line(lines, matrix ? "matrix_compute" : "compute_limit", number(computeLimit(tier - 1, 1)));
                if (matrix) {
                    line(lines, "matrix_sections", number(computeLimit(tier - 1, 10)));
                }
                line(lines, "compute_rule");
                line(lines, "resource_cost");
                for (ComputerRecipe recipe : coolingRecipes()) {
                    GenericStack input = recipe.unitInputs().getFirst();
                    line(lines, "coolant", input.what().getDisplayName().getFormattedText(), number(input.amount()),
                        number(recipe.unitResources().getDouble(COOLING)));
                }
                line(lines, "cooling_rule");
                line(lines, "component_energy");
                return;
            }
        }

        private static void componentTooltip(List<String> lines, boolean memory, double capacity, long energy) {
            line(lines, "component");
            line(lines, memory ? "memory_capacity" : "compute_capacity", number(capacity));
            line(lines, "peak_energy", number(energy));
        }

        private static String number(double value) {
            return String.format(Locale.ROOT, "%,.0f", value);
        }

        private static void line(List<String> lines, String key, Object... values) {
            lines.add(I18n.format("tooltip.novaeng_core.network." + key, values));
        }

    }
}

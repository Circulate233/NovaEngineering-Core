package github.kasuminova.novaeng.common.integration.prototype.processing.machine;

import com.circulation.prototype_eng.api.component.ComponentType;
import com.circulation.prototype_eng.api.machine.MachineInstance;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MachineTypeRegistrationEvent;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.persistence.MachineComponentCodec;
import com.circulation.prototype_eng.api.network.MachineNetworkDevice;
import com.circulation.prototype_eng.api.network.recipe.NetworkRecipeWork;
import com.circulation.prototype_eng.api.network.recipe.NetworkWorkRequirements;
import com.circulation.prototype_eng.api.recipe.RecipeRegistry;
import com.circulation.prototype_eng.api.recipe.scanning.ScanLimits;
import com.circulation.prototype_eng.api.scheduler.ControllerExecutionPolicy;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static github.kasuminova.novaeng.common.integration.prototype.processing.ProcessingSupport.id;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class DysonCloudEnergyReceiverMachine {
    public static final String TITLE = "tile.novaeng_core.dyson_cloud_energy_receiver.name";
    public static final ResourceLocation POOL_ID = id("dyson_cloud_energy_receiver/recipes");
    public static final int MAX_CLOUDS = 5;
    public static final long ENERGY_PER_CLOUD = 20_000_000;
    private static final ComponentType<MachineInstance, CloudStorage> CLOUDS =
        new ComponentType<>(id("dyson_cloud_energy_receiver/clouds"), _ -> new CloudStorage(), ObjectLists.emptyList());
    private static final ComponentType<MachineInstance, NetworkRecipeWork> NETWORK =
        NetworkRecipeWork.component(id("dyson_cloud_energy_receiver/network_work"), MachineNetworkDevice.DEFAULT, NetworkWorkRequirements.EMPTY);
    private static final MachineComponentCodec<CloudStorage> CODEC = new MachineComponentCodec<>() {
        @Override
        public NBTTagCompound encode(MachineInstance owner, CloudStorage storage) {
            var tag = new NBTTagCompound();
            tag.setInteger("Clouds", storage.amount);
            return tag;
        }

        @Override
        public CloudStorage restore(MachineInstance owner, CloudStorage storage, NBTTagCompound saved) {
            storage.amount = Math.clamp(saved.getInteger("Clouds"), 0, MAX_CLOUDS);
            return storage;
        }
    };
    private static final MachineType TYPE = MachineType.builder(id("dyson_cloud_energy_receiver"), () -> TITLE, id("dyson_cloud_energy_receiver/structure"))
                                                       .saveRevision("dyson-cloud-energy-receiver-v1").recipePool(POOL_ID).recreated(NETWORK).component(CLOUDS, CODEC)
                                                       .executionPolicy(ControllerExecutionPolicy.FULL_ASYNC).processing(RecipeRegistry.INSTANCE, new ScanLimits(16, 16))
                                                       .onEvent(MachineGuiInfoEvent.class, event -> {
                                                           int amount = clouds(event.machine()).amount();
                                                           event.addLine(new TextComponentTranslation("novaeng.dyson.gui.clouds", amount, MAX_CLOUDS));
                                                           event.addLine(new TextComponentTranslation("novaeng.dyson.gui.energy", amount * ENERGY_PER_CLOUD));
                                                       }).build();

    private DysonCloudEnergyReceiverMachine() {
    }

    @SubscribeEvent
    public static void machines(MachineTypeRegistrationEvent event) {
        event.registry().register(TYPE);
    }

    public static CloudStorage clouds(MachineInstance machine) {
        return machine.components().get(CLOUDS);
    }

    public static final class CloudStorage {
        private int amount;

        public int amount() {
            return amount;
        }

        public void insert(int count) {
            amount += Math.min(MAX_CLOUDS - amount, count);
        }

        public void clear() {
            amount = 0;
        }
    }
}

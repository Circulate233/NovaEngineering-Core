package github.kasuminova.novaeng.common.integration.prototype;

import com.circulation.prototype_eng.api.energy.EnergyHatchConfiguration;
import com.circulation.prototype_eng.api.machine.MachineRuntimeRegistrationEvent;
import com.circulation.prototype_eng.api.storage.HatchConfigurationUpdates;
import com.circulation.prototype_eng.api.storage.HatchMode;
import com.circulation.prototype_eng.api.storage.HatchTier;
import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class PackEnergyHatchProfiles {
    private PackEnergyHatchProfiles() {
    }

    @SubscribeEvent
    public static void register(MachineRuntimeRegistrationEvent event) {
        var profiles = new ObjectArrayList<HatchConfigurationUpdates.Target>(8 * HatchMode.VALUES.length);
        addTier(profiles, HatchTier.LV1, 100_000L, 5_000L);
        addTier(profiles, HatchTier.LV2, 5_000_000L, 250_000L);
        addTier(profiles, HatchTier.LV3, 50_000_000L, 2_000_000L);
        addTier(profiles, HatchTier.LV4, 500_000_000L, 8_000_000L);
        addTier(profiles, HatchTier.LV5, 1_000_000_000L, 50_000_000L);
        addTier(profiles, HatchTier.LV6, 40_000_000_000L, 2_000_000_000L);
        addTier(profiles, HatchTier.LV7, 6_000_000_000_000L, 200_000_000_000L);
        addTier(profiles, HatchTier.LV8, 20_000_000_000_000L, 2_000_000_000_000L);
        HatchConfigurationUpdates.configureDefaults(profiles);
    }

    private static void addTier(ObjectArrayList<HatchConfigurationUpdates.Target> profiles, HatchTier tier, long capacity, long transfer) {
        for (var mode : HatchMode.VALUES) {
            profiles.add(new HatchConfigurationUpdates.Target(tier, EnergyHatchConfiguration.symmetric(mode, capacity, transfer)));
        }
    }
}

package github.kasuminova.novaeng.common.integration.draconicevolution;

import com.brandon3055.draconicevolution.DEFeatures;
import com.brandon3055.draconicevolution.api.fusioncrafting.FusionRecipeAPI;
import com.brandon3055.draconicevolution.api.fusioncrafting.SimpleFusionRecipe;
import github.kasuminova.novaeng.common.registry.RegistryPackItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import xyz.phanta.tconevo.init.TconEvoItems;

public final class DraconicFusionRecipes {
    private DraconicFusionRecipes() {
    }

    public static void register() {
        var ingot = new ItemStack(DEFeatures.draconiumIngot);
        var wyvernCore = new ItemStack(DEFeatures.wyvernCore);
        var draconicCore = new ItemStack(DEFeatures.draconicCore);
        var chaoticCore = new ItemStack(DEFeatures.chaoticCore);
        var wyvern = RegistryPackItems.WYVERN_UPGRADE_DEVICE.stack();
        var draconicConversion = RegistryPackItems.DRACONIC_CONVERSION_DEVICE.stack();
        register(wyvern, ingot, 256_000L, 0,
            wyvernCore, draconicCore, draconicCore, "blockDraconium",
            "gemDiamond", "gemDiamond", "gemDiamond", "gemDiamond");
        register(RegistryPackItems.DRACONIC_UPGRADE_DEVICE.stack(), ingot, 1_792_000L, 1,
            "gemDiamond", wyvernCore, wyvernCore, "gemDiamond", "gemDiamond", "blockDraconiumAwakened", "gemDiamond");
        register(draconicConversion, wyvern, 1_792_000L, 1,
            "gemDiamond", wyvernCore, wyvernCore, "gemDiamond", "gemDiamond", "blockDraconiumAwakened", "gemDiamond");
        register(RegistryPackItems.CHAOTIC_UPGRADE_DEVICE.stack(), ingot, 48_000_000L, 2,
            "gemDiamond", chaoticCore, "gemDiamond", "gemDiamond", "dragonEgg", "gemDiamond");
        register(RegistryPackItems.CHAOTIC_CONVERSION_DEVICE.stack(), draconicConversion, 48_000_000L, 2,
            "gemDiamond", chaoticCore, "gemDiamond", "gemDiamond", "dragonEgg", "gemDiamond");
        if (Loader.isModLoaded("tconevo")) {
            var sensor = RegistryPackItems.SENSOR_V2.stack();
            var metal = new ItemStack(TconEvoItems.METAL, 1, 5);
            var battery = RegistryPackItems.ENGINEERING_BATTERY_V3.stack();
            var injector = new ItemStack(DEFeatures.craftingInjector, 1, 2);
            var arm = RegistryPackItems.ROBOT_ARM_V3.stack();
            register(RegistryPackItems.AWAKENED_DRACONIUM_PLASMA_NOZZLE.stack(), new ItemStack(DEFeatures.fusionCraftingCore), 1_000_000_000L, 3,
                sensor, sensor, metal, battery, injector, injector, battery, metal, arm, arm);
        }
    }

    private static void register(ItemStack result, ItemStack catalyst, long energyPerIngredient, int tier, Object... inputs) {
        FusionRecipeAPI.addRecipe(new SimpleFusionRecipe(result, catalyst, energyPerIngredient, tier, inputs));
    }
}

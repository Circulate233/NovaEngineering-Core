package github.kasuminova.novaeng.testutil;

import ae2.core.AEConfig;
import ae2.core.definitions.AEItems;
import net.minecraft.init.Bootstrap;
import net.minecraftforge.fml.server.FMLServerHandler;

public final class AETestEnvironment {
    private static boolean initialized;

    private AETestEnvironment() {
    }

    @SuppressWarnings("ResultOfMethodCallIgnored") // Loads definitions in Forge lifecycle order.
    public static synchronized void initialize() {
        if (initialized) return;
        ForgeReflectionEnvironment.initialize();
        Bootstrap.register();
        FMLServerHandler.instance();
        AEConfig.init();
        AEItems.all();
        initialized = true;
    }
}

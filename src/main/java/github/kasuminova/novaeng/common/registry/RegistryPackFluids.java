package github.kasuminova.novaeng.common.registry;

import github.kasuminova.novaeng.novaeng_core.Tags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

/**
 * Native fluid and flowing-block declarations for the pack.
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public final class RegistryPackFluids {
    private static final List<Block> BLOCKS = new ObjectArrayList<>(20);
    private static boolean initialized;

    private RegistryPackFluids() {
    }

    /**
     * Called before script loading; the block event also guarantees initialization.
     */
    public static void initialize() {
        if (initialized) return;
        initialized = true;
        FluidRegistry.enableUniversalBucket();

        liquid("crystalloid", 0xFF9400D3, 300, 5);
        liquid("crystalloidneutron", 0xFF87CEFA, 300, 7);
        liquid("liquid_energy", 0xFF00FA9A, 300, 10);
        liquid("unsteady_plasma", 0xFFFFA500, 10800, 15);
        liquid("steady_ultra_dense_atomic_matter", 0xFF1E90FF, 600, 5);
        register("space_time_fluids", 0xFFFFFFFF, 300, 1, 1000, 3000, false,
            Material.WATER, "space_time_fluids", "space_time_fluids");

        liquid("d_dicarboxybenzene", 0xFF404040, 300, 0);
        liquid("ethylene_glycol", 0xFFD2D2D2, 300, 0);
        liquid("triethyl_aluminum", 0xFFC0C0C0, 300, 0);
        liquid("methane", 0xFFFF54DA, 300, 0);
        liquid("carbon_tetrachloride", 0xFFB100A2, 300, 0);
        liquid("chloroform", 0xFFC80096, 300, 0);
        liquid("tetrafloroethylene", 0xFF424242, 300, 0);
        liquid("magnesium_chloride", 0xFF8BCEFF, 300, 0);
        liquid("ammonium_presulfate", 0xFFC3C3C3, 300, 0);
        // The original integer-color conversion preserves the leading-zero alpha here.
        liquid("oslash_matter", 0x000066FF, 1, 0);
        liquid("phi_matter", 0xFFFF6633, 20000, 0);

        register("trq", 0xFFFFFFFF, 300, 0, -6500, 1000, true,
            Material.WATER, "fluid", "fluid_flow");
        register("wt", 0xFFFFFFFF, 300, 0, 1000, 1000, true,
            Material.WATER, "fluid", "fluid_flow");
        register("jfh", 0xFFFFFF00, 300, 0, 1000, 1000, true,
            Material.LAVA, "fluid", "fluid_flow");
    }

    private static void liquid(String name, int color, int temperature, int luminosity) {
        register(name, color, temperature, luminosity, 1000, 1000, false,
            Material.WATER, "liquid", "liquid_flow");
    }

    private static void register(String name, int color, int temperature, int luminosity,
                                 int density, int viscosity, boolean gaseous, Material material,
                                 String stillTexture, String flowingTexture) {
        Fluid fluid = new PackFluid(name, stillTexture, flowingTexture)
            .setColor(color)
            .setTemperature(temperature)
            .setLuminosity(luminosity)
            .setDensity(density)
            .setViscosity(viscosity)
            .setGaseous(gaseous);
        FluidRegistry.registerFluid(fluid);
        FluidRegistry.addBucketForFluid(fluid);
        Block block = new BlockFluidClassic(fluid, material);
        block.setRegistryName(new ResourceLocation(Tags.MOD_ID, name));
        block.setTranslationKey(name);
        BLOCKS.add(block);
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> event) {
        initialize();
        for (Block block : BLOCKS) event.getRegistry().register(block);
    }

    private static final class PackFluid extends Fluid {
        private PackFluid(String name, String still, String flowing) {
            super(name,
                new ResourceLocation(Tags.MOD_ID, "fluids/" + still),
                new ResourceLocation(Tags.MOD_ID, "fluids/" + flowing));
        }

        @Override
        public boolean doesVaporize(FluidStack stack) {
            return false;
        }
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID, value = Side.CLIENT)
    public static final class Client {
        private Client() {
        }

        @SubscribeEvent
        public static void models(ModelRegistryEvent event) {
            initialize();
            for (Block block : BLOCKS) {
                ModelResourceLocation model = new ModelResourceLocation(
                    Objects.requireNonNull(block.getRegistryName()), "normal");
                ModelLoader.setCustomStateMapper(block, new StateMapperBase() {
                    @Override
                    protected @NotNull ModelResourceLocation getModelResourceLocation(@NotNull IBlockState state) {
                        return model;
                    }
                });
            }
        }
    }
}

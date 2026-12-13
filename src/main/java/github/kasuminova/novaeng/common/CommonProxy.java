package github.kasuminova.novaeng.common;

import ae2.api.util.DimensionalBlockPos;
import ae2.util.Platform;
import com.circulation.prototype_eng.api.gui.MachineGuiRegistry;
import github.kasuminova.novaeng.NovaEngCoreConfig;
import github.kasuminova.novaeng.common.container.ContainerECalculatorController;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorController;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternBus;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.container.ContainerEStorageController;
import github.kasuminova.novaeng.common.enchantment.MagicBreaking;
import github.kasuminova.novaeng.common.handler.ECalculatorEventHandler;
import github.kasuminova.novaeng.common.handler.EStorageEventHandler;
import github.kasuminova.novaeng.common.handler.EnchantmentHandler;
import github.kasuminova.novaeng.common.handler.FTBHandler;
import github.kasuminova.novaeng.common.handler.IEHandler;
import github.kasuminova.novaeng.common.handler.OreHandler;
import github.kasuminova.novaeng.common.handler.PrimerOreEvents;
import github.kasuminova.novaeng.common.handler.RegistryRemapHandler;
import github.kasuminova.novaeng.common.handler.WorldCacheCleanupHandler;
import github.kasuminova.novaeng.common.integration.IntegrationCRT;
import github.kasuminova.novaeng.common.integration.ae2.NonUniversalStorageCells;
import github.kasuminova.novaeng.common.integration.ae2.PackInfinityCells;
import github.kasuminova.novaeng.common.integration.draconicevolution.DraconicFusionRecipes;
import github.kasuminova.novaeng.common.integration.enderio.MagicBreakingEnchanting;
import github.kasuminova.novaeng.common.integration.enderio.ModulariumAlloying;
import github.kasuminova.novaeng.common.integration.immersiveengineering.MiningVeins;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.GeocentricDrillBlockEntity;
import github.kasuminova.novaeng.common.integration.prototype.processing.gui.ContainerGeocentricDrill;
import github.kasuminova.novaeng.common.integration.prototype.processing.gui.ContainerMachineMode;
import github.kasuminova.novaeng.common.integration.prototype.processing.gui.ContainerSpaceGenerator;
import github.kasuminova.novaeng.common.integration.prototype.processing.gui.will.ContainerDemonWillHatch;
import github.kasuminova.novaeng.common.integration.prototype.processing.machine.SpaceGeneratorMachine;
import github.kasuminova.novaeng.common.integration.recipes.AdditionalArtisanRecipes;
import github.kasuminova.novaeng.common.integration.recipes.AdditionalAvaritiaRecipes;
import github.kasuminova.novaeng.common.integration.recipes.AdditionalExtendedCraftingRecipes;
import github.kasuminova.novaeng.common.integration.recipes.ArtisanPackRecipes;
import github.kasuminova.novaeng.common.integration.recipes.AvaritiaPackRecipes;
import github.kasuminova.novaeng.common.integration.recipes.ExtendedCraftingPackRecipes;
import github.kasuminova.novaeng.common.integration.recipes.FluidConversion;
import github.kasuminova.novaeng.common.integration.recipes.ImmersiveMineralDefinitions;
import github.kasuminova.novaeng.common.integration.recipes.PackOreDictionary;
import github.kasuminova.novaeng.common.integration.recipes.PackWorldInteractions;
import github.kasuminova.novaeng.common.integration.recipes.ProcessorPackRecipes;
import github.kasuminova.novaeng.common.integration.theoneprobe.IntegrationTOP;
import github.kasuminova.novaeng.common.registry.RegistryBlocks;
import github.kasuminova.novaeng.common.registry.RegistryItems;
import github.kasuminova.novaeng.common.tile.ecotech.ecalculator.ECalculatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorController;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorPatternBus;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageController;
import github.kasuminova.novaeng.common.trait.Register;
import github.kasuminova.novaeng.common.util.MachineCoolants;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class CommonProxy implements IGuiHandler {

    public CommonProxy() {
        MinecraftForge.EVENT_BUS.register(new RegistryBlocks());
        MinecraftForge.EVENT_BUS.register(new RegistryItems());
        MinecraftForge.EVENT_BUS.register(RegistryRemapHandler.INSTANCE);
    }

    private static boolean hasDeniedAccess(final EFabricatorController controller, final EntityPlayer player) {
        return controller != null && controller.getChannel() != null && !Platform.hasPermissions(new DimensionalBlockPos(controller), player);
    }

    public void setColor(final String ore, final int color) {
    }

    public boolean isClient() {
        return false;
    }

    public void construction() {
        if (Loader.isModLoaded("ecoaeextension")) {
            throw new RuntimeException("Repeatedly added MOD:ECOAEExtension");
        }
    }

    public void preInit() {
        NetworkRegistry.INSTANCE.registerGuiHandler(Tags.MOD_ID, this);
        MachineGuiRegistry.register(SpaceGeneratorMachine.ID, ContainerSpaceGenerator::new);
        for (var setting : ContainerMachineMode.SETTINGS) MachineGuiRegistry.register(setting.id(), setting::open);
        MinecraftForge.EVENT_BUS.register(IntegrationCRT.INSTANCE);
        MinecraftForge.EVENT_BUS.register(EStorageEventHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(ECalculatorEventHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(WorldCacheCleanupHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(EnchantmentHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(OreHandler.INSTANCE);
        MinecraftForge.EVENT_BUS.register(PrimerOreEvents.INSTANCE);
        if (Loader.isModLoaded("ftbquests")) {
            MinecraftForge.EVENT_BUS.register(FTBHandler.INSTANCE);
        }
        if (NovaEngCoreConfig.SERVER.specialMachine && Loader.isModLoaded("immersiveengineering")) {
            MinecraftForge.EVENT_BUS.register(MiningVeins.class);
            MinecraftForge.EVENT_BUS.register(IEHandler.INSTANCE);
        }
        ForgeRegistries.ENCHANTMENTS.register(MagicBreaking.MAGICBREAKING);
    }

    public void init() {
        PackOreDictionary.register();
        FluidConversion.register();
        PackWorldInteractions.register();
        if (Loader.isModLoaded("artisanworktables")) {
            ArtisanPackRecipes.register();
            AdditionalArtisanRecipes.register();
        }
        ProcessorPackRecipes.register();
        IntegrationTOP.registerProvider();
        Register.INSTANCE.registerModifiers();
    }

    public void postInit() {
        MachineCoolants.INSTANCE.init();
        OreHandler.registerDrops();
        ImmersiveMineralDefinitions.register();
        if (Loader.isModLoaded("ae2additions")) PackInfinityCells.register();
        DraconicFusionRecipes.register();
        AvaritiaPackRecipes.register();
        AdditionalAvaritiaRecipes.register();
        ExtendedCraftingPackRecipes.register();
        AdditionalExtendedCraftingRecipes.register();
        ModulariumAlloying.register();
        MagicBreakingEnchanting.register();
        // Remove native recipes before JEI collects crafting recipes during loadComplete.
        NonUniversalStorageCells.removeRecipes();
    }

    public void loadComplete() {
    }

    @Override
    public Object getServerGuiElement(final int id, final EntityPlayer player, final World world, final int x, final int y, final int z) {
        final var types = GuiType.VALUES;
        final var type = types[MathHelper.clamp(id, 0, types.length - 1)];
        TileEntity present = null;
        if (type.requiredTileEntity != null) {
            present = world.getTileEntity(new BlockPos(x, y, z));
            if (!type.requiredTileEntity.isInstance(present)) {
                return null;
            }
        }
        return switch (type) {
            case DEMON_WILL_HATCH -> new ContainerDemonWillHatch((DemonWillHatch) present, player.inventory);
            case ESTORAGE_CONTROLLER -> new ContainerEStorageController((EStorageController) present, player);
            case EFABRICATOR_CONTROLLER -> {
                final var controller = (EFabricatorController) present;
                yield hasDeniedAccess(controller, player) ? null : new ContainerEFabricatorController(controller, player);
            }
            case EFABRICATOR_PATTERN_SEARCH -> {
                final var controller = (EFabricatorController) present;
                yield hasDeniedAccess(controller, player) ? null : new ContainerEFabricatorPatternSearch(controller, player);
            }
            case EFABRICATOR_PATTERN_BUS -> {
                final var bus = (EFabricatorPatternBus) present;
                yield bus == null || hasDeniedAccess(bus.getController(), player) ? null : new ContainerEFabricatorPatternBus(bus, player);
            }
            case GEOCENTRIC_DRILL_CONTROLLER ->
                new ContainerGeocentricDrill((GeocentricDrillBlockEntity) present, player);
            case ECALCULATOR_CONTROLLER -> {
                final var controller = (ECalculatorController) present;
                yield controller != null && controller.getChannel() != null && !Platform.hasPermissions(new DimensionalBlockPos(controller), player)
                    ? null : new ContainerECalculatorController(controller, player);
            }
        };
    }

    @Override
    public Object getClientGuiElement(final int id, final EntityPlayer player, final World world, final int x, final int y, final int z) {
        return null;
    }

    public enum GuiType {
        ESTORAGE_CONTROLLER(EStorageController.class),
        EFABRICATOR_CONTROLLER(EFabricatorController.class), EFABRICATOR_PATTERN_SEARCH(EFabricatorController.class),
        EFABRICATOR_PATTERN_BUS(EFabricatorPatternBus.class), GEOCENTRIC_DRILL_CONTROLLER(GeocentricDrillBlockEntity.class),
        ECALCULATOR_CONTROLLER(ECalculatorController.class),
        DEMON_WILL_HATCH(DemonWillHatch.class);
        public static final GuiType[] VALUES = values();
        public final Class<? extends TileEntity> requiredTileEntity;

        GuiType(final Class<? extends TileEntity> type) {
            this.requiredTileEntity = type;
        }
    }
}

package github.kasuminova.novaeng.common.registry;

import github.kasuminova.novaeng.common.block.content.PackBlock;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;

/**
 * Native declarations for the pack's former ContentTweaker blocks.
 */
public final class RegistryPackBlocks {
    public static final Block EXTREMEMACHINEBLOCK = new PackBlock("extrememachineblock", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block ARKMACHINEBLOCK = new PackBlock("arkmachineblock", true, true, 255, 0.0F, 10.0F, 200.0F, 4, CreativeTabs.MISC);
    public static final Block UNIVERSALFORCEFIELDCONTROLBLOCK = new PackBlock("universalforcefieldcontrolblock", false, true, 255, 1.0F, 200.0F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block CRYSTALMATRIXFORCEFIELDCONTROLBLOCK = new PackBlock("crystalmatrixforcefieldcontrolblock", false, true, 255, 1.0F, 7.5F, 50.0F, 3, CreativeTabs.MISC);
    public static final Block FALLENSTARFORCEFIELDCONTROLBLOCK = new PackBlock("fallenstarforcefieldcontrolblock", false, true, 255, 1.0F, 100.0F, 50.0F, 3, CreativeTabs.MISC);

    public static final Block REINFORCED_VENT = new PackBlock("reinforced_vent", true, true, 255, 0.0F, 7.5F, 100.0F, 5, CreativeTabs.MISC);
    public static final Block DARK_STEEL_WIRE_REEL = new PackBlock("dark_steel_wire_reel", false, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block NEUTRON_COIL_DISCS = new PackBlock("neutron_coil_discs", false, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block COPPER_COIL = new PackBlock("copper_coil", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block IRON_COIL = new PackBlock("iron_coil", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block NICKEL_COIL = new PackBlock("nickel_coil", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block FIXED_STAR_ALLOYS_COIL = new PackBlock("fixed_star_alloys_coil", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block INFINITE_COIL = new PackBlock("infinite_coil", true, true, 255, 0.0F, 7.5F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block NEUTRONFORCEFIELDCONTROLBLOCK = new PackBlock("neutronforcefieldcontrolblock", false, true, 255, 1.0F, 50.0F, 100.0F, 3, CreativeTabs.MISC);
    public static final Block ARKFORCEFIELDCONTROLBLOCK = new PackBlock("arkforcefieldcontrolblock", false, true, 255, 1.0F, 200.0F, 100.0F, 3, CreativeTabs.MISC);

    private RegistryPackBlocks() {
    }

    static void register() {
        register(EXTREMEMACHINEBLOCK);
        register(ARKMACHINEBLOCK);
        register(REINFORCED_VENT);
        register(DARK_STEEL_WIRE_REEL);
        register(NEUTRON_COIL_DISCS);
        register(COPPER_COIL);
        register(IRON_COIL);
        register(NICKEL_COIL);
        register(FIXED_STAR_ALLOYS_COIL);
        register(INFINITE_COIL);
        register(CRYSTALMATRIXFORCEFIELDCONTROLBLOCK);
        register(NEUTRONFORCEFIELDCONTROLBLOCK);
        register(FALLENSTARFORCEFIELDCONTROLBLOCK);
        register(UNIVERSALFORCEFIELDCONTROLBLOCK);
        register(ARKFORCEFIELDCONTROLBLOCK);
    }

    private static void register(Block block) {
        RegistryBlocks.prepareItemBlockRegister(RegistryBlocks.registerBlock(block));
    }
}

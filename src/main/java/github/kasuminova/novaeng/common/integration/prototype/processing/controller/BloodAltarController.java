package github.kasuminova.novaeng.common.integration.prototype.processing.controller;

import WayofTime.bloodmagic.altar.BloodAltar;
import WayofTime.bloodmagic.block.BlockLifeEssence;
import WayofTime.bloodmagic.block.enums.BloodRuneType;
import WayofTime.bloodmagic.ritual.IMasterRitualStone;
import WayofTime.bloodmagic.ritual.types.RitualWellOfSuffering;
import WayofTime.bloodmagic.tile.TileAltar;
import com.circulation.prototype_eng.api.machine.MachineControllerHost;
import com.circulation.prototype_eng.api.machine.MachineType;
import com.circulation.prototype_eng.api.machine.MultithreadController;
import com.circulation.prototype_eng.api.machine.event.MachineGuiInfoEvent;
import com.circulation.prototype_eng.api.machine.event.MachineStructureUpdateEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import org.jetbrains.annotations.Nullable;
import xy177.farmersfuturedelight.core.FFDHeightHooks;

import static github.kasuminova.novaeng.common.integration.prototype.processing.structure.BloodAltarStructures.CRYSTAL_UPGRADE;
import static github.kasuminova.novaeng.common.integration.prototype.processing.structure.BloodAltarStructures.STAR_UPGRADE;
import static github.kasuminova.novaeng.common.integration.prototype.processing.structure.BloodAltarStructures.UNIVERSAL_UPGRADE;

/**
 * This controller owns recipe work.
 */
public final class BloodAltarController extends MultithreadController {
    @Nullable
    private BlockPos sufferingStone;
    private long lastRitualSearch = Long.MIN_VALUE;
    private TileAltar altar;
    private boolean universalUpgrade;
    private int upgrades;

    public BloodAltarController(MachineType type) {
        super(type);
    }

    @Nullable
    public static BloodAltarController find(World world, BlockPos position) {
        if (!world.isBlockLoaded(position)) return null;
        return world.getTileEntity(position) instanceof MachineControllerHost host
            && host.machine() instanceof BloodAltarController altar ? altar : null;
    }

    private static boolean isSuffering(World world, BlockPos position) {
        return world.isBlockLoaded(position) && world.getTileEntity(position) instanceof IMasterRitualStone stone
            && stone.getCurrentRitual() instanceof RitualWellOfSuffering;
    }

    private static BloodAltar tank(TileAltar altar) {
        return (BloodAltar) altar.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
    }

    public static void setBlood(TileAltar tile, int amount) {
        tank(tile).setMainFluid(new FluidStack(BlockLifeEssence.getLifeEssence(), amount));
        tile.markDirty();
    }

    public static void structure(MachineStructureUpdateEvent event) {
        var controller = (BloodAltarController) event.machine();
        controller.altar = null;
        controller.upgrades = 0;
        controller.universalUpgrade = false;
        if (!event.formed()) return;
        for (var child : controller.lifecycle().structureMatch().children()) {
            if (child.repetitions() == 0) continue;
            var id = child.structure().id();
            if (CRYSTAL_UPGRADE.equals(id) || STAR_UPGRADE.equals(id)) controller.upgrades++;
            if (UNIVERSAL_UPGRADE.equals(id)) {
                controller.universalUpgrade = true;
                controller.upgrades += 2;
            }
        }
    }

    public static void gui(MachineGuiInfoEvent event) {
        var altar = (BloodAltarController) event.machine();
        var lifecycle = altar.lifecycle();
        boolean connected = lifecycle != null && lifecycle.formed() && altar.hasWellOfSuffering();
        event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.0", altar.blood(), altar.capacity()));
        event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.1", altar.level(), altar.upgrades));
        event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.2")
            .appendSibling(new TextComponentTranslation("mmaltar.well_of_suffering." + connected)));
        if (!connected) {
            event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.3"));
            event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.4"));
            event.addLine(new TextComponentTranslation("gui.mm_altar.tooltip.5"));
        }
    }

    @Nullable
    public TileAltar altar() {
        if (altar != null && !altar.isInvalid()) return altar;
        var lifecycle = lifecycle();
        if (lifecycle == null) return null;
        var host = lifecycle.host();
        var pos = host.identity().controllerPos().down(4);
        altar = host.world().getTileEntity(pos) instanceof TileAltar tile ? tile : null;
        return altar;
    }

    public int blood() {
        var tile = altar();
        return tile == null ? 0 : tile.getCurrentBlood();
    }

    public int capacity() {
        var tile = altar();
        return tile == null ? 0 : tile.getCapacity();
    }

    public void addBlood(int amount) {
        var tile = altar();
        if (tile != null) setBlood(tile, (int) Math.min(tile.getCapacity(), (long) tile.getCurrentBlood() + amount));
    }

    public int level() {
        var tile = altar();
        return tile == null ? 0 : tile.getTier().toInt() + (universalUpgrade ? 1 : 0);
    }

    public int upgrades() {
        return upgrades;
    }

    public int sacrificeRunes() {
        var tile = altar();
        if (tile == null) return 0;
        var upgrade = tank(tile).getUpgrade();
        return upgrade == null ? 0 : upgrade.getLevel(BloodRuneType.SACRIFICE);
    }

    public boolean hasWellOfSuffering() {
        var lifecycle = lifecycle();
        if (lifecycle == null) return false;
        var world = lifecycle.host().world();
        if (sufferingStone != null && isSuffering(world, sufferingStone)) return true;
        long now = world.getTotalWorldTime();
        if (lastRitualSearch != Long.MIN_VALUE && now >= lastRitualSearch && now - lastRitualSearch < 100) return false;
        lastRitualSearch = now;
        var origin = lifecycle.host().identity().controllerPos();
        int minY = Math.max(FFDHeightHooks.minY(world), origin.getY() - 10);
        int maxY = Math.min(FFDHeightHooks.maxYExclusive(world) - 1, origin.getY() + 10);
        int minX = origin.getX() - 6, maxX = origin.getX() + 7;
        int minZ = origin.getZ() - 6, maxZ = origin.getZ() + 7;
        var provider = world.getChunkProvider();
        for (int x = minX >> 4; x <= (maxX >> 4); x++) {
            for (int z = minZ >> 4; z <= (maxZ >> 4); z++) {
                var chunk = provider.getLoadedChunk(x, z);
                if (chunk == null) continue;
                for (var tile : chunk.getTileEntityMap().values()) {
                    if (!(tile instanceof IMasterRitualStone stone) || tile.isInvalid()) continue;
                    var at = tile.getPos();
                    if (at.getX() < minX || at.getX() > maxX || at.getY() < minY || at.getY() > maxY
                        || at.getZ() < minZ || at.getZ() > maxZ) continue;
                    if (stone.getCurrentRitual() instanceof RitualWellOfSuffering) {
                        sufferingStone = at;
                        return true;
                    }
                }
            }
        }
        sufferingStone = null;
        return false;
    }

}

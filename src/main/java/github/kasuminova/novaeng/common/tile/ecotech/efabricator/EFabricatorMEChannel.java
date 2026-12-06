package github.kasuminova.novaeng.common.tile.ecotech.efabricator;

import ae2.api.AECapabilities;
import ae2.api.crafting.IAssemblerPattern;
import ae2.api.crafting.IPatternDetails;
import ae2.api.implementations.blockentities.PatternContainerGroup;
import ae2.api.inventories.InternalInventory;
import ae2.api.networking.IGrid;
import ae2.api.networking.IManagedGridNode;
import ae2.api.networking.crafting.ICraftingProvider;
import ae2.api.networking.security.IActionSource;
import ae2.api.stacks.AEItemKey;
import ae2.api.stacks.GenericStack;
import ae2.api.stacks.KeyCounter;
import ae2.api.util.AECableType;
import ae2.container.ContainerConstants;
import ae2.helpers.patternprovider.PatternContainer;
import ae2.me.helpers.IGridConnectedTile;
import ae2.me.helpers.MachineSource;
import ae2.util.inv.CombinedInternalInventory;
import github.kasuminova.novaeng.common.block.ecotech.efabricator.BlockEFabricatorMEChannel;
import github.kasuminova.novaeng.common.tile.ecotech.EGridConnection;
import github.kasuminova.novaeng.common.tile.ecotech.efabricator.EFabricatorWorker.CraftWork;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.capabilities.Capability;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class EFabricatorMEChannel extends EFabricatorPart implements IGridConnectedTile, ICraftingProvider, PatternContainer {
    private final EGridConnection<EFabricatorMEChannel> connection = new EGridConnection<>(this, node ->
        node.addService(ICraftingProvider.class, this));
    private final IActionSource source = new MachineSource(this);

    public IActionSource getSource() {
        return source;
    }

    @Override
    public List<? extends IPatternDetails> getAvailablePatterns() {
        if (partController == null) return List.of();
        var patterns = new ObjectArrayList<IPatternDetails>();
        for (var bus : partController.getPatternBuses()) patterns.addAll(bus.getDetails());
        return Collections.unmodifiableList(patterns);
    }

    @Override
    public boolean canMergePatternPush(IPatternDetails pattern) {
        return pattern instanceof IAssemblerPattern;
    }

    @Override
    public int getMaxPatternPushMultiplier(IPatternDetails pattern, int max) {
        return partController == null ? 0 : (int) Math.min(max, partController.queueSpace());
    }

    @Override
    public boolean pushPattern(IPatternDetails pattern, KeyCounter[] inputs, int count) {
        var controller = partController;
        if (!(pattern instanceof IAssemblerPattern assembler) || controller == null || !getMainNode().isActive()
            || count <= 0 || count > controller.queueSpace() || !hasPattern(controller, assembler)) return false;

        var available = new KeyCounter[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            available[i] = new KeyCounter();
            available[i].addAll(inputs[i]);
        }
        var jobs = new ObjectArrayList<CraftWork>(count);
        for (int i = 0; i < count; i++) {
            var grid = new InventoryCrafting(ContainerConstants.EMPTY_CONTAINER, 3, 3);
            assembler.fillCraftingGrid(available, grid::setInventorySlotContents);
            var output = GenericStack.fromItemStack(assembler.assemble(grid, world));
            if (output == null) return false;
            var outputs = new ObjectArrayList<GenericStack>();
            outputs.add(output);
            for (var stack : assembler.getRemainingItems(grid)) {
                if (!stack.isEmpty()) outputs.add(GenericStack.fromItemStack(stack));
            }
            jobs.add(new CraftWork(outputs, 1));
        }
        for (var counter : available) {
            counter.removeZeros();
            if (!counter.isEmpty()) return false;
        }
        if (controller != partController || !getMainNode().isActive() || !controller.offerWork(jobs)) return false;
        for (var counter : inputs) counter.clear();
        return true;
    }

    @Override
    public boolean isBusy() {
        return partController == null || partController.isQueueFull();
    }

    @Override
    public IGrid getGrid() {
        return getMainNode().getGrid();
    }

    @Override
    public boolean isAssemblerPatternContainer() {
        return true;
    }

    @Override
    public InternalInventory getTerminalPatternInventory() {
        if (partController == null) return InternalInventory.empty();
        var buses = partController.getPatternBuses();
        var inventories = new InternalInventory[buses.size()];
        for (int i = 0; i < buses.size(); i++) inventories[i] = buses.get(i).getPatterns();
        return new CombinedInternalInventory(inventories);
    }

    @Override
    public boolean containsPattern(AEItemKey pattern) {
        if (partController == null) return false;
        final var buses = partController.getPatternBuses();
        for (int busIndex = 0; busIndex < buses.size(); busIndex++) {
            final var details = buses.get(busIndex).getDetails();
            for (int patternIndex = 0; patternIndex < details.size(); patternIndex++) {
                if (details.get(patternIndex).getDefinition().equals(pattern)) return true;
            }
        }
        return false;
    }

    private static boolean hasPattern(final EFabricatorController controller, final IAssemblerPattern pattern) {
        final var buses = controller.getPatternBuses();
        for (int index = 0; index < buses.size(); index++) {
            if (buses.get(index).getDetails().contains(pattern)) return true;
        }
        return false;
    }

    @Override
    public PatternContainerGroup getTerminalGroup() {
        var block = BlockEFabricatorMEChannel.INSTANCE;
        return new PatternContainerGroup(AEItemKey.of(new ItemStack(block)),
            new TextComponentTranslation(block.getTranslationKey() + ".name"), List.of());
    }

    @Override
    public void setOwner(EntityPlayer player) {
        connection.setOwner(player);
    }

    @Override
    public IManagedGridNode getMainNode() {
        return connection.node();
    }

    @Override
    public void saveChanges() {
        markChunkDirty();
    }

    @Override
    public AECableType getCableConnectionType(EnumFacing side) {
        return AECableType.DENSE_SMART;
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing side) {
        return capability == AECapabilities.IN_WORLD_GRID_NODE_HOST || super.hasCapability(capability, side);
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing side) {
        if (capability == AECapabilities.IN_WORLD_GRID_NODE_HOST)
            return AECapabilities.IN_WORLD_GRID_NODE_HOST.cast(this);
        return super.getCapability(capability, side);
    }

    @Override
    public void readCustomNBT(NBTTagCompound tag) {
        super.readCustomNBT(tag);
        connection.read(tag);
    }

    @Override
    public void writeCustomNBT(NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        connection.write(tag);
    }

    @Override
    public void onAssembled() {
        super.onAssembled();
        connection.connect(new ItemStack(Objects.requireNonNull(partController.getParentController())));
    }

    @Override
    public void onDisassembled() {
        connection.disconnect();
        super.onDisassembled();
    }
}

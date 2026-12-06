package github.kasuminova.novaeng.common.tile.ecotech.efabricator;

import ae2.api.crafting.IAssemblerPattern;
import ae2.api.crafting.IPatternDetails;
import ae2.api.crafting.PatternDetailsHelper;
import ae2.api.inventories.InternalInventory;
import ae2.api.networking.crafting.ICraftingProvider;
import ae2.util.inv.AppEngInternalInventory;
import ae2.util.inv.InternalInventoryHost;
import ae2.util.inv.filter.IAEItemFilter;
import github.kasuminova.novaeng.common.container.ContainerEFabricatorPatternSearch;
import github.kasuminova.novaeng.common.container.data.EFabricatorPatternData;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktEFabricatorPatternSearchGUIUpdate;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public final class EFabricatorPatternBus extends EFabricatorPart implements InternalInventoryHost {

    public static final int PATTERN_SLOTS = 72;
    private final AppEngInternalInventory patterns = new AppEngInternalInventory(this, PATTERN_SLOTS, 1, new IAEItemFilter() {
        @Override
        public boolean allowInsert(InternalInventory inventory, int slot, ItemStack stack) {
            return PatternDetailsHelper.decodePattern(stack, world) instanceof IAssemblerPattern;
        }
    });
    private final IAssemblerPattern[] slots = new IAssemblerPattern[PATTERN_SLOTS];
    private List<IAssemblerPattern> details = List.of();

    public AppEngInternalInventory getPatterns() {
        return patterns;
    }

    public List<IAssemblerPattern> getDetails() {
        return details;
    }

    public int getValidPatterns() {
        return details.size();
    }

    private void decode(int slot) {
        IPatternDetails pattern = PatternDetailsHelper.decodePattern(patterns.getStackInSlot(slot), world);
        slots[slot] = pattern instanceof IAssemblerPattern assembler ? assembler : null;
    }

    private void publishPatterns() {
        var patterns = new ObjectArrayList<IAssemblerPattern>();
        for (var pattern : slots) {
            if (pattern != null) patterns.add(pattern);
        }
        details = Collections.unmodifiableList(patterns);
        if (partController != null && partController.getChannel() != null) {
            ICraftingProvider.requestUpdate(partController.getChannel().getMainNode());
            partController.recalculateEnergyUsage();
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        for (int slot = 0; slot < PATTERN_SLOTS; slot++) decode(slot);
        publishPatterns();
    }

    @Override
    public boolean isClientSide() {
        return world == null || world.isRemote;
    }

    @Override
    public void saveChangedInventory(AppEngInternalInventory inventory) {
        markChunkDirty();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inventory, int slot) {
        decode(slot);
        publishPatterns();
        sendPatternSearchGUIUpdateToClient(slot);
    }

    private void sendPatternSearchGUIUpdateToClient(final int slot) {
        if (this.partController == null) {
            return;
        }
        PktEFabricatorPatternSearchGUIUpdate packet = null;
        for (final EntityPlayer player : this.world.playerEntities) {
            if (player instanceof EntityPlayerMP serverPlayer
                && player.openContainer instanceof ContainerEFabricatorPatternSearch container
                && container.getOwner() == this.partController) {
                if (packet == null) {
                    packet = new PktEFabricatorPatternSearchGUIUpdate(PktEFabricatorPatternSearchGUIUpdate.UpdateType.SINGLE,
                        EFabricatorPatternData.of(new EFabricatorPatternData.PatternData(this.getPos(), slot, this.patterns.getStackInSlot(slot))));
                }
                NovaNetwork.sendToClient(serverPlayer, packet);
            }
        }
    }

    @Override
    public boolean hasCapability(@Nonnull final Capability<?> capability, @Nullable final EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    @Nullable
    public <T> T getCapability(@Nonnull final Capability<T> capability, @Nullable final EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(patterns.toItemHandler())
            : super.getCapability(capability, facing);
    }

    @Override
    public void readCustomNBT(final NBTTagCompound tag) {
        super.readCustomNBT(tag);
        patterns.clear();
        patterns.readFromNBT(tag, "patterns");
    }

    @Override
    public void writeCustomNBT(final NBTTagCompound tag) {
        super.writeCustomNBT(tag);
        this.patterns.writeToNBT(tag, "patterns");
    }
}

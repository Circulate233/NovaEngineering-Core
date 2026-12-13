package github.kasuminova.novaeng.client.renderer;

import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.EnergyCellStatus;
import github.kasuminova.novaeng.common.item.estorage.ItemBlockEStorageEnergyCell;
import github.kasuminova.novaeng.common.tile.ecotech.estorage.EStorageEnergyCell;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nonnull;

public class EStorageEnergyCellItemRenderer implements ItemMeshDefinition {
    private static final EnergyCellStatus[] STATUSES = EnergyCellStatus.values();

    protected final ResourceLocation modelLocation;
    private final ModelResourceLocation[] models = new ModelResourceLocation[STATUSES.length];

    public EStorageEnergyCellItemRenderer(ItemBlockEStorageEnergyCell item, String level) {
        this.modelLocation = new ResourceLocation("novaeng_core", "estorage_energy_cell_" + level);
        for (var status : STATUSES) {
            models[status.ordinal()] = new ModelResourceLocation(
                modelLocation, "facing=north," + EnergyCellStatus.STATUS.getName() + "=" + status.getName());
        }
        ModelBakery.registerItemVariants(item, models);
    }

    private static double getFillFactor(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            return 0;
        }

        double maxEnergyStore = tag.getDouble("maxEnergyStore");
        if (maxEnergyStore <= 0) {
            return 0;
        }
        double energyStored = tag.getDouble("energyStored");
        if (energyStored <= 0) {
            return 0;
        }
        return energyStored / maxEnergyStore;
    }

    @Nonnull
    @Override
    public ModelResourceLocation getModelLocation(@Nonnull final ItemStack stack) {
        double fillFactor = getFillFactor(stack);
        EnergyCellStatus status = EStorageEnergyCell.getStatusFromFillFactor(fillFactor);
        return models[status.ordinal()];
    }

}

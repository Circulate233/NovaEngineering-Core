package github.kasuminova.novaeng.common.item.estorage;

import ae2.api.config.FuzzyMode;
import ae2.api.stacks.AEKeyTypes;
import ae2.api.storage.cells.ISaveProvider;
import ae2.api.upgrades.IUpgradeInventory;
import ae2.api.upgrades.UpgradeInventories;
import ae2.core.definitions.AEItems;
import ae2.core.localization.GuiText;
import ae2.core.localization.Tooltips;
import ae2.items.contents.CellConfig;
import ae2.items.storage.StorageTier;
import ae2.util.ConfigInventory;
import ae2.util.Platform;
import com.circulation.universa_cell.cells.UniversalCellHandler;
import com.circulation.universa_cell.cells.UniversalCellInventory;
import com.circulation.universa_cell.items.IUniversalStorageCellItem;
import github.kasuminova.novaeng.common.block.ecotech.estorage.prop.DriveStorageLevel;
import github.kasuminova.novaeng.common.core.CreativeTabNovaEng;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public final class EStorageCell extends Item implements IUniversalStorageCellItem {
    public static final EStorageCell LEVEL_A = new EStorageCell(DriveStorageLevel.A, 16, 4);
    public static final EStorageCell LEVEL_B = new EStorageCell(DriveStorageLevel.B, 64, 16);
    public static final EStorageCell LEVEL_C = new EStorageCell(DriveStorageLevel.C, 256, 64);

    private static final int TOTAL_TYPES = 325;
    private final DriveStorageLevel level;
    private final StorageTier tier;
    private final int bytesPerType;
    private final int byteMultiplier;

    private EStorageCell(DriveStorageLevel level, int millionBytes, int byteMultiplier) {
        this.level = level;
        int totalBytes = millionBytes * 1000 * 1024;
        double idleDrain = (double) totalBytes / 1024 / 1024;
        this.tier = new StorageTier(level.ordinal(), millionBytes + "m", totalBytes, idleDrain, () -> this);
        this.bytesPerType = byteMultiplier * 1024;
        this.byteMultiplier = byteMultiplier;
        setRegistryName(Tags.MOD_ID, "estorage_cell_" + millionBytes + "m");
        setTranslationKey(Tags.MOD_ID + ".estorage_cell_" + millionBytes + "m");
        setMaxStackSize(1);
        setCreativeTab(CreativeTabNovaEng.INSTANCE);
    }

    public DriveStorageLevel getLevel() {
        return level;
    }

    @Override
    public StorageTier getTier() {
        return tier;
    }

    @Override
    public int getBytes(ItemStack stack) {
        return tier.bytes();
    }

    @Override
    public int getTotalTypes(ItemStack stack) {
        return TOTAL_TYPES;
    }

    // UniversaCell accounts in native bytes. Scale both its budget and type overhead
    // to preserve ECO's per-byte storage multiplier, then normalize reported usage.
    @Override
    public int getBytesPerType(ItemStack stack) {
        return bytesPerType * byteMultiplier;
    }

    @Override
    public long getEffectiveBytes(ItemStack stack) {
        return (long) tier.bytes() * byteMultiplier;
    }

    public long getUsedBytes(UniversalCellInventory inventory) {
        return (inventory.getUsedBytes() + byteMultiplier - 1) / byteMultiplier;
    }

    @Override
    public double getIdleDrain() {
        return tier.idleDrain();
    }

    public UniversalCellInventory open(ItemStack stack, ISaveProvider owner) {
        return UniversalCellHandler.INSTANCE.getCellInventory(stack, owner);
    }

    @Override
    public ConfigInventory getConfigInventory(ItemStack stack) {
        return CellConfig.create(AEKeyTypes.getAll(), stack);
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack stack) {
        return UpgradeInventories.forItem(stack, 2);
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey("FuzzyMode")) {
            return FuzzyMode.IGNORE_ALL;
        }
        return FuzzyMode.valueOf(tag.getString("FuzzyMode"));
    }

    @Override
    public void setFuzzyMode(ItemStack stack, FuzzyMode mode) {
        Platform.openNbtData(stack).setString("FuzzyMode", mode.name());
    }

    @Override
    public void addCellInformationToTooltip(ItemStack stack, List<String> lines) {
        UniversalCellInventory inventory = open(stack, null);
        lines.add(Tooltips.bytesUsed(getUsedBytes(inventory), tier.bytes()).getFormattedText());
        lines.add(Tooltips.typesUsed(inventory.getStoredTypes(), TOTAL_TYPES).getFormattedText());
        if (!getConfigInventory(stack).isEmpty()) {
            IUpgradeInventory upgrades = getUpgrades(stack);
            GuiText mode = upgrades.isInstalled(AEItems.INVERTER_CARD.item()) ? GuiText.Excluded : GuiText.Included;
            GuiText precision = upgrades.isInstalled(AEItems.FUZZY_CARD.item()) ? GuiText.Fuzzy : GuiText.Precise;
            lines.add(GuiText.Partitioned.getLocal() + " - " + mode.getLocal() + " " + precision.getLocal());
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(@Nonnull ItemStack stack, @Nullable World world, @Nonnull List<String> lines, @Nonnull ITooltipFlag flag) {
        addCellInformationToTooltip(stack, lines);
        lines.add(I18n.format("novaeng.estorage_cell.insert.tip"));
        lines.add(I18n.format("novaeng.estorage_cell.extract.tip"));
        if (level == DriveStorageLevel.B) lines.add(I18n.format("novaeng.estorage_cell.l6.tip"));
        if (level == DriveStorageLevel.C) lines.add(I18n.format("novaeng.estorage_cell.l9.tip"));
    }
}

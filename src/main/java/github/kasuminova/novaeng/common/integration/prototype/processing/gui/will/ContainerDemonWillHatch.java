package github.kasuminova.novaeng.common.integration.prototype.processing.gui.will;

import ae2.api.inventories.PlatformInventoryWrapper;
import ae2.container.AEBaseContainer;
import ae2.container.SlotSemantics;
import ae2.container.guisync.GuiSync;
import ae2.container.slot.AppEngSlot;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public final class ContainerDemonWillHatch extends AEBaseContainer {
    public static final String TITLE = "tile.novaeng_core.demon_will_hatch.name";
    public static final int INPUT_X = 56;
    public static final int CHARGE_X = 104;
    public static final int SLOT_Y = 34;
    private final DemonWillHatch hatch;

    @GuiSync(0)
    public double will;

    public ContainerDemonWillHatch(DemonWillHatch hatch, InventoryPlayer player) {
        super(player, hatch);
        this.hatch = hatch;
        addWillSlot(hatch.input(), INPUT_X, "gui.novaeng_core.demon_will_hatch.input");
        addWillSlot(hatch.charge(), CHARGE_X, "gui.novaeng_core.demon_will_hatch.charge");
        addPlayerInventorySlots(8, 84);
        setGuiTitle(new TextComponentTranslation(TITLE));
        will = hatch.will();
    }

    private void addWillSlot(ItemStackHandler inventory, int x, String tooltip) {
        var slot = new AppEngSlot(new PlatformInventoryWrapper(inventory), 0, x, SLOT_Y);
        slot.setEmptyTooltip(() -> ObjectLists.singleton(new TextComponentTranslation(tooltip)));
        addSlotToContainer(slot, SlotSemantics.MACHINE_INPUT);
    }

    @Override
    public boolean canInteractWith(@NotNull EntityPlayer player) {
        return hatch.available() && super.canInteractWith(player) && player.world.isBlockModifiable(player, hatch.getPos());
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) will = hatch.will();
        super.broadcastChanges();
    }
}

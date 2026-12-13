package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.client.Point;
import ae2.client.gui.widgets.TooltipButton;
import com.circulation.prototype_eng.client.gui.GuiLabel;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

public final class GuiMachineMode extends GuiConfiguredMachine<ContainerMachineMode> {
    private final TooltipButton previous;
    private final TooltipButton next;
    private final TooltipButton apply;
    private int observed = -1;
    private int selected = -1;
    private ITextComponent selectedLabel = new TextComponentString("");

    public GuiMachineMode(ContainerMachineMode container, InventoryPlayer player) {
        super(container, player);
        previous = button("previousMode", "<", "novaeng.machine.gui.previous_option", 4, () -> moveSelection(-1));
        next = button("nextMode", ">", "novaeng.machine.gui.next_option", 57, () -> moveSelection(1));
        apply = button("applyMode", "✓", "novaeng.machine.gui.apply_option", 72, () -> container.select(selected));
    }

    private TooltipButton button(String id, String symbol, String tooltip, int offset, Runnable action) {
        var button = new TooltipButton(0, 0, 13, 14, new TextComponentString(symbol),
            new TextComponentTranslation(tooltip), action);
        button.enabled = false;
        widgets.add(id, button, new Point(LIST_X + offset, settingY(0) + 15));
        return button;
    }

    private void moveSelection(int delta) {
        setSelection(Math.floorMod(selected + delta, container.setting().choices()));
    }

    private void setSelection(int value) {
        selected = value;
        selectedLabel = value < 0 ? new TextComponentString("") : container.setting().choice().apply(value);
        apply.enabled = value >= 0 && value != observed;
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        if (observed == container.activeSelection) return;
        observed = container.activeSelection;
        setSelection(observed);
        previous.enabled = next.enabled = observed >= 0;
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        super.drawFG(x, y, mouseX, mouseY);
        GuiLabel.draw(fontRenderer, I18n.format(container.setting().label()), LIST_X + 4, settingY(0) + 4, 81, 9,
            0xffffff, false);
        GuiLabel.drawCentered(fontRenderer, selectedLabel.getFormattedText(), LIST_X + 18, settingY(0) + 16, 38, 11,
            selected == observed ? 0xffffff : 0xffde73, false);
    }
}

package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.client.Point;
import ae2.client.gui.style.GuiStyle;
import ae2.client.gui.style.GuiStyleManager;
import ae2.client.gui.widgets.ConfirmableTextField;
import ae2.client.gui.widgets.ITextFieldGui;
import com.circulation.prototype_eng.client.gui.GuiLabel;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.text.TextComponentTranslation;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;

public final class GuiSpaceGenerator extends GuiConfiguredMachine<ContainerSpaceGenerator> implements ITextFieldGui {
    private final ConfirmableTextField energy;
    private final ConfirmableTextField fluid;
    private double shownEnergy;
    private int shownFluid;
    private String energyText = "";
    private String fluidText = "";

    public GuiSpaceGenerator(ContainerSpaceGenerator container, InventoryPlayer player) {
        super(container, player);
        var style = GuiStyleManager.loadStyleDoc("/screens/priority.json");
        energy = addSetting(style, "energy", 0, "novaeng.space_generator.gui.energy.input.info");
        energy.setMaxStringLength(18);
        energy.setValidator(value -> value.indexOf('.') == value.lastIndexOf('.')
            && value.chars().allMatch(c -> c == '.' || (c >= '0' && c <= '9')));
        energy.setOnConfirm(() -> {
            var text = energy.getText();
            if (!text.isEmpty() && !text.equals(".")) container.selectEnergySpeed(Double.parseDouble(text));
            energy.setFocused(false);
        });
        fluid = addSetting(style, "fluid", 1, "novaeng.space_generator.gui.fluid.input.info");
        fluid.setMaxStringLength(9);
        fluid.setValidator(value -> value.chars().allMatch(c -> c >= '0' && c <= '9'));
        fluid.setOnConfirm(() -> {
            if (!fluid.getText().isEmpty()) container.selectFluidSpeed(Integer.parseInt(fluid.getText()));
            fluid.setFocused(false);
        });
    }

    private ConfirmableTextField addSetting(GuiStyle style, String name, int row, String tooltip) {
        var field = new ConfirmableTextField(style, Minecraft.getMinecraft().fontRenderer, 0, 0, ROW_WIDTH - 8, 14) {
            @Override
            public boolean textboxKeyTyped(char character, int key) {
                return isFocused() && super.textboxKeyTyped(character, key);
            }
        };
        field.setTextColor(0xffffff);
        field.setEnabled(false);
        field.setTooltipMessage(ObjectList.of(new TextComponentTranslation(tooltip),
            new TextComponentTranslation("novaeng.space_generator.gui.input.confirm")));
        widgets.add(name, field, new Point(LIST_X + 4, settingY(row) + 14));
        return field;
    }

    @Override
    public Collection<? extends GuiTextField> getTextFields() {
        return widgets.getTextFields();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (!energy.isMouseOver(mouseX, mouseY)) energy.setFocused(false);
        if (!fluid.isMouseOver(mouseX, mouseY)) fluid.setFocused(false);
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        if (shownEnergy != container.energySpeed) {
            shownEnergy = container.energySpeed;
            energyText = shownEnergy == 0 ? "" : BigDecimal.valueOf(shownEnergy).stripTrailingZeros().toPlainString();
            energy.setEnabled(shownEnergy != 0);
        }
        if (shownFluid != container.fluidSpeed) {
            shownFluid = container.fluidSpeed;
            fluidText = shownFluid == 0 ? "" : Integer.toString(shownFluid);
            fluid.setEnabled(shownFluid != 0);
        }
        if (!energy.isFocused() && !energyText.equals(energy.getText())) energy.setText(energyText);
        if (!fluid.isFocused() && !fluidText.equals(fluid.getText())) fluid.setText(fluidText);
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        super.drawFG(x, y, mouseX, mouseY);
        GuiLabel.draw(fontRenderer, I18n.format("novaeng.space_generator.gui.energy.input.speed"),
            LIST_X + 4, settingY(0) + 4, 81, 9, 0xffffff, false);
        GuiLabel.draw(fontRenderer, I18n.format("novaeng.space_generator.gui.fluid.input.speed"),
            LIST_X + 4, settingY(1) + 4, 81, 9, 0xffffff, false);
    }
}

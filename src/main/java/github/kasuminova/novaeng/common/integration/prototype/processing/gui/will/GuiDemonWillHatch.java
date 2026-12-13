package github.kasuminova.novaeng.common.integration.prototype.processing.gui.will;

import ae2.client.gui.AEBaseGui;
import com.circulation.prototype_eng.client.gui.GuiAtlas;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.DemonWillHatch;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.text.NumberFormat;

@SideOnly(Side.CLIENT)
public final class GuiDemonWillHatch extends AEBaseGui<ContainerDemonWillHatch> {
    private static final ResourceLocation BACKGROUND = GuiAtlas.texture("gui_life_essence_hatch");
    private final NumberFormat numbers = NumberFormat.getNumberInstance();
    private double lastWill = -1;
    private String amount;

    public GuiDemonWillHatch(DemonWillHatch hatch, InventoryPlayer player) {
        super(new ContainerDemonWillHatch(hatch, player), player);
        xSize = 176;
        ySize = 168;
        numbers.setMaximumFractionDigits(2);
    }

    private static void drawSlot(int x, int y, int color) {
        drawRect(x - 1, y - 1, x + 17, y + 17, color);
        drawRect(x, y, x + 16, y + 16, 0xff8b8b8b);
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        GuiAtlas.draw(BACKGROUND, x, y, 0, 0, xSize, ySize, 256, 256);
        GuiAtlas.draw(BACKGROUND, x + 78, y + 32, 24, 32, 21, 20, 256, 256);
        drawSlot(x + ContainerDemonWillHatch.INPUT_X, y + ContainerDemonWillHatch.SLOT_Y, 0xff328de5);
        drawSlot(x + ContainerDemonWillHatch.CHARGE_X, y + ContainerDemonWillHatch.SLOT_Y, 0xffdc862f);
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        centered(I18n.format(ContainerDemonWillHatch.TITLE), 9);
        if (lastWill != container.will) {
            lastWill = container.will;
            amount = Double.isInfinite(lastWill) ? "∞" : numbers.format(lastWill) + " / " + numbers.format(DemonWillHatch.CAPACITY);
        }
        centered(amount, 61);
    }

    private void centered(String text, int y) {
        fontRenderer.drawString(text, (xSize - fontRenderer.getStringWidth(text)) / 2, y, 0x404040);
    }
}

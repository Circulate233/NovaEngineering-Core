package github.kasuminova.novaeng.client.gui;

import ae2.client.Point;
import ae2.client.gui.widgets.AE2Button;
import ae2.client.gui.widgets.TooltipButton;
import ae2.container.AEBaseContainer;
import github.kasuminova.novaeng.common.network.NovaNetwork;
import github.kasuminova.novaeng.common.network.PktEFabricatorGUIAction;
import github.kasuminova.novaeng.novaeng_core.Tags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;

abstract class GuiEFabricator<T extends AEBaseContainer> extends GuiEco<T> {
    private static final ResourceLocation INVENTORY = new ResourceLocation(Tags.MOD_ID, "textures/gui/efabricator_inventory.png");
    private final int inventoryTop;

    protected GuiEFabricator(T container, String background, boolean patternSearch) {
        super(container, new ResourceLocation(Tags.MOD_ID, "textures/gui/" + background + ".png"), 243, patternSearch ? 212 : 202);
        inventoryTop = patternSearch ? 129 : 118;
        String target = patternSearch ? "monitor" : "patterns";
        String tip = patternSearch ? "default" : "pattern_search";
        widgets.add("switch", new TooltipButton(0, 0, 62, 13,
                new TextComponentTranslation("gui.novaeng_core.efabricator." + target),
                new TextComponentTranslation("gui.efabricator.switch." + tip),
                () -> NovaNetwork.sendToServer(new PktEFabricatorGUIAction(PktEFabricatorGUIAction.Action.SWITCH_GUI))),
            new Point(159, 1));
        widgets.add("close", new AE2Button(0, 0, 13, 13,
            new TextComponentString("×"), () -> mc.player.closeScreen()), new Point(226, 1));
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        super.drawBG(x, y, mouseX, mouseY, partialTicks);
        texture(INVENTORY, x + 17, y + inventoryTop, 1, 120, 162, 76);
    }
}

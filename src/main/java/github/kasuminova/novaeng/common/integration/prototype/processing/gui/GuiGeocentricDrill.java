package github.kasuminova.novaeng.common.integration.prototype.processing.gui;

import ae2.client.gui.AEBaseGui;
import com.circulation.prototype_eng.localization.MachineGuiText;
import github.kasuminova.novaeng.common.integration.prototype.processing.component.GeocentricDrillState;
import github.kasuminova.novaeng.common.integration.prototype.processing.controller.GeocentricDrillBlockEntity;
import github.kasuminova.novaeng.common.integration.prototype.processing.recipe.GeocentricDrillRecipes;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Panels use the PE controller palette.
 */
@SideOnly(Side.CLIENT)
public final class GuiGeocentricDrill extends AEBaseGui<ContainerGeocentricDrill> {
    private static final int ACCENT = 0xff54c9e0, PANEL = 0xff18232d, BORDER = 0xff344b5b;
    private final List<Map.Entry<String, GeocentricDrillRecipes.Ore>> ores = new ObjectArrayList<>();
    private final Set<String> acceleratedOres = new ObjectOpenHashSet<>();
    private String lastAcceleratedOres = "";
    private int rowOffset;

    public GuiGeocentricDrill(GeocentricDrillBlockEntity tile, EntityPlayer player) {
        super(new ContainerGeocentricDrill(tile, player), player.inventory);
        xSize = 384;
        ySize = 256;
        ores.addAll(GeocentricDrillRecipes.ores().entrySet());
    }

    @Override
    public void initGui() {
        super.initGui();
        buttonList.add(new PanelButton(0, guiLeft + 18, guiTop + 113, 50, 18, "-100"));
        buttonList.add(new PanelButton(1, guiLeft + 77, guiTop + 113, 50, 18, "+100"));
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        drawRect(x, y, x + xSize, y + ySize, 0xff0e161e);
        panel(x + 7, y + 7, 130, 242);
        panel(x + 143, y + 7, 234, 151);
        panel(x + 143, y + 164, 60, 64);
        panel(x + 210, y + 164, 167, 85);
        drawRect(x + 7, y + 7, x + 137, y + 9, ACCENT);
        drawRect(x + 143, y + 7, x + 377, y + 9, ACCENT);
        int bar = Math.clamp(Math.round(container.depth * 106 / GeocentricDrillState.MAX_DEPTH), 0, 106);
        drawRect(x + 18, y + 82, x + 124, y + 89, 0xff0c141a);
        drawRect(x + 18, y + 82, x + 18 + bar, y + 89, ACCENT);
        var selected = selected();
        for (int index = 0; index < 36; index++) {
            int ore = rowOffset * 9 + index;
            int left = x + 151 + index % 9 * 24;
            int top = y + 40 + index / 9 * 25;
            drawRect(left - 1, top - 1, left + 19, top + 19, ore < ores.size() && selected.contains(ores.get(ore).getKey()) ? ACCENT : BORDER);
            drawRect(left, top, left + 18, top + 18, 0xff0c141a);
            if (ore < ores.size()) {
                GlStateManager.color(1, 1, 1, 1);
                itemRender.renderItemAndEffectIntoGUI(ores.get(ore).getValue().display(), left + 1, top + 1);
            }
        }
        for (int slot = 0; slot < 6; slot++) slot(x + 144 + slot % 3 * 18, y + 179 + slot / 3 * 18);
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++) slot(x + 215 + column * 18, y + 171 + row * 18);
        for (int column = 0; column < 9; column++) slot(x + 215 + column * 18, y + 229);
    }

    private void panel(int x, int y, int width, int height) {
        drawRect(x, y, x + width, y + height, BORDER);
        drawRect(x + 1, y + 1, x + width - 1, y + height - 1, PANEL);
    }

    private void slot(int x, int y) {
        drawRect(x, y, x + 18, y + 18, BORDER);
        drawRect(x + 1, y + 1, x + 17, y + 17, 0xff0d1720);
    }

    private Set<String> selected() {
        var names = container.acceleratedOres;
        if (!lastAcceleratedOres.equals(names)) {
            lastAcceleratedOres = names;
            acceleratedOres.clear();
            if (!names.isEmpty()) Collections.addAll(acceleratedOres, names.split("\n"));
        }
        return acceleratedOres;
    }

    @Override
    public void drawFG(int x, int y, int mouseX, int mouseY) {
        fontRenderer.drawSplitString(I18n.format("tile.novaeng_core.geocentric_drill_controller.name"), 17, 18, 110, 0xf0f6fa);
        fontRenderer.drawSplitString(I18n.format("gui.geocentric_drill.monitor.depth",
            String.format(Locale.ROOT, "%.1f", container.depth), container.targetDepth), 18, 45, 108, 0xc7d8e3);
        fontRenderer.drawSplitString(I18n.format("gui.geocentric_drill.monitor.output_multiplier",
            (int) container.depth / 20), 18, 94, 108, 0xc7d8e3);
        fontRenderer.drawString(I18n.format("gui.geocentric_drill.ore_control"), 151, 19, 0xf0f6fa);
        var snapshot = container.snapshot;
        fontRenderer.drawSplitString(MachineGuiText.Structure.getLocal((snapshot.formed()
            ? MachineGuiText.Formed : MachineGuiText.NotFormed).getLocal()), 18, 141, 108, 0xc7d8e3);
        fontRenderer.drawSplitString(MachineGuiText.Status.getLocal(MachineGuiText.status(snapshot.overallStatus()).getLocal()),
            18, 168, 108, 0xc7d8e3);
        fontRenderer.drawSplitString(I18n.format(container.networkConnected
            ? "novaeng.network.gui.connected" : "novaeng.network.gui.disconnected"), 18, 198, 108, 0xc7d8e3);
        if (container.networkConnected) {
            fontRenderer.drawSplitString(I18n.format("novaeng.network.gui.demand",
                String.format(Locale.ROOT, "%.2f", container.computeDemand)), 18, 223, 108, 0x8da8b9);
        }
        if (!snapshot.entries().isEmpty() && isPointInRegion(18, 165, 108, 28, mouseX, mouseY)) {
            drawHoveringText(List.of(MachineGuiText.reason(snapshot.entries().getFirst())), mouseX - guiLeft, mouseY - guiTop);
        }
        fontRenderer.drawString((rowOffset + 1) + " / " + Math.max(1, (ores.size() + 8) / 9 - 3), 318, 141, 0x8da8b9);
        int index = hovered(mouseX, mouseY);
        if (index >= 0) {
            var ore = ores.get(index);
            var names = selected();
            boolean accelerated = names.contains(ore.getKey());
            double chance = 100D * (accelerated ? 15 : 1) / (ores.size() + names.size() * 14);
            var lines = new ObjectArrayList<String>(3);
            lines.add(ore.getValue().display().getDisplayName());
            lines.add(I18n.format("gui.geocentric_drill.ore_control.tooltip.chance", String.format(Locale.ROOT, "%.2f", chance)));
            lines.add(I18n.format("gui.geocentric_drill.ore_control.tooltip." + (accelerated ? "unmark" : "mark")));
            drawHoveringText(lines, mouseX - guiLeft, mouseY - guiTop);
        }
    }

    private int hovered(int mouseX, int mouseY) {
        int x = mouseX - guiLeft - 151, y = mouseY - guiTop - 40;
        if (x < 0 || x >= 216 || y < 0 || y >= 100 || x % 24 >= 19 || y % 25 >= 19) return -1;
        int index = rowOffset * 9 + y / 25 * 9 + x / 24;
        return index < ores.size() ? index : -1;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        int ore = hovered(mouseX, mouseY);
        if (button == 0 && ore >= 0) container.toggleOre(ores.get(ore).getKey());
        else super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0)
            rowOffset = Math.clamp(rowOffset + (wheel < 0 ? 1 : -1), 0, Math.max(0, (ores.size() + 8) / 9 - 4));
    }

    @Override
    protected void actionPerformed(@NotNull GuiButton button) {
        boolean ctrl = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
        int delta = (ctrl ? 1_000 : 100) * (button.id == 0 ? -1 : 1);
        container.targetDepth(Math.clamp(container.targetDepth + delta, GeocentricDrillState.MIN_DEPTH, GeocentricDrillState.MAX_DEPTH));
    }

    private static final class PanelButton extends GuiButton {
        private PanelButton(int id, int x, int y, int width, int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(@NotNull Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (!visible) return;
            hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
            drawRect(x, y, x + width, y + height, hovered ? ACCENT : BORDER);
            drawRect(x + 1, y + 1, x + width - 1, y + height - 1, PANEL);
            drawCenteredString(mc.fontRenderer, displayString, x + width / 2, y + 5, enabled ? 0xd8eff7 : 0x667581);
        }
    }
}

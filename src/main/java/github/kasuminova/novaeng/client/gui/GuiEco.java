package github.kasuminova.novaeng.client.gui;

import ae2.client.Point;
import ae2.client.gui.AEBaseGui;
import ae2.client.gui.widgets.Scrollbar;
import ae2.container.AEBaseContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

import java.awt.Rectangle;

abstract class GuiEco<T extends AEBaseContainer> extends AEBaseGui<T> {
    private final ResourceLocation background;

    protected GuiEco(T container, ResourceLocation background, int width, int height) {
        super(container, container.getPlayerInventory());
        this.background = background;
        this.xSize = width;
        this.ySize = height;
    }

    protected static void bar(int x, int y, int width, int height, double amount, double capacity, int color) {
        drawRect(x, y, x + width, y + height, 0xFF171D25);
        int fill = fractionPixels(width, amount, capacity);
        if (fill > 0) drawRect(x, y, x + fill, y + height, color);
    }

    protected static int fractionPixels(int pixels, double amount, double capacity) {
        return capacity > 0 ? (int) Math.round(pixels * MathHelper.clamp(amount / capacity, 0, 1)) : 0;
    }

    @Override
    public void drawBG(int x, int y, int mouseX, int mouseY, float partialTicks) {
        texture(background, x, y, 0, 0, xSize, ySize);
    }

    protected void texture(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        GlStateManager.color(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(texture);
        drawTexturedModalRect(x, y, u, v, width, height);
    }

    protected Scrollbar scroll(String id, Rectangle viewport, int x, int y, int height) {
        Scrollbar scrollbar = new Scrollbar(Scrollbar.SMALL) {
            @Override
            public boolean onMouseWheel(Point mouse, double delta) {
                return (mouse.isIn(viewport) || mouse.isIn(getBounds())) && super.onMouseWheel(mouse, delta);
            }
        };
        scrollbar.setPosition(new Point(x, y));
        scrollbar.setHeight(height);
        widgets.add(id, scrollbar);
        return scrollbar;
    }

    protected void label(String text, int x, int y, int maxWidth) {
        float scale = Math.min(1, (float) maxWidth / Math.max(1, fontRenderer.getStringWidth(text)));
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        fontRenderer.drawStringWithShadow(text, 0, 0, 0xFFFFFF);
        GlStateManager.popMatrix();
    }

    protected void stack(ItemStack item, int x, int y) {
        if (item.isEmpty()) return;
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(item, x, y);
        itemRender.renderItemOverlayIntoGUI(fontRenderer, item, x, y, null);
        RenderHelper.disableStandardItemLighting();
    }

    protected boolean over(int mouseX, int mouseY, int x, int y, int width, int height) {
        int localX = mouseX - guiLeft - x;
        int localY = mouseY - guiTop - y;
        return localX >= 0 && localY >= 0 && localX < width && localY < height;
    }
}
